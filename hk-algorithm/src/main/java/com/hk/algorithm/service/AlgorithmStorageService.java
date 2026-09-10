package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.PathMultipartFile;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 算法文件存储服务，统一处理原始输入、执行输入和最终结果归档。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmStorageService {

    private static final String INPUT = "input";

    private static final String OUTPUT = "output";

    private final IAlgorithmExecutionConfigService executionConfigService;

    /**
     * 创建算法文件存储服务。
     *
     * @param executionConfigService 算法执行配置服务
     */
    public AlgorithmStorageService(IAlgorithmExecutionConfigService executionConfigService) {
        this.executionConfigService = executionConfigService;
    }

    /**
     * 将提交的算法输入文件保存到本地执行目录。
     *
     * @param executionId 执行日志主键
     * @param file        上传文件
     * @param config      算法执行配置
     * @return 本地文件路径
     */
    public String saveSubmittedFileLocally(long executionId,
                                           MultipartFile file,
                                           AlgorithmExecutionConfig config) {
        return saveSubmittedFilesLocally(executionId, List.of(file), config).get(0);
    }

    /**
     * 将多个提交的算法输入文件保存到本地执行目录。
     *
     * @param executionId 执行日志主键
     * @param files       上传文件列表
     * @param config      算法执行配置
     * @return 本地文件路径列表
     */
    public List<String> saveSubmittedFilesLocally(long executionId,
                                                  List<MultipartFile> files,
                                                  AlgorithmExecutionConfig config) {
        if (files == null || files.isEmpty()) {
            throw new ServiceException("算法输入文件不能为空");
        }
        List<String> localFiles = new ArrayList<>(files.size());
        Path inputDirectory = Path.of(config.getAlgorithmRoot()).toAbsolutePath().resolve(INPUT)
                .resolve(String.valueOf(executionId)).normalize();
        try {
            Files.createDirectories(inputDirectory);
            for (MultipartFile file : files) {
                String originalName = sanitizeFileName(file.getOriginalFilename());
                Path target = inputDirectory.resolve(originalName).normalize();
                if (!target.startsWith(inputDirectory)) {
                    throw new ServiceException("算法输入文件路径超出受控目录");
                }
                file.transferTo(target);
                localFiles.add(target.toString());
            }
            return localFiles;
        } catch (ServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ServiceException("算法输入文件保存失败: " + exception.getMessage());
        }
    }

    /**
     * 上传算法执行输入目录。
     *
     * @param context 算法执行上下文
     * @throws Exception 归档或上传失败时抛出
     */
    public void uploadInput(AlgorithmExecutionContext<?> context, List<Path> inputFiles) throws Exception {
        if (inputFiles == null || inputFiles.isEmpty()) {
            throw new ServiceException("算法扩展未生成输入文件");
        }
        uploadFiles(context.getExecution(), context.getWorkspace().inputDirectory(), inputFiles, INPUT);
    }

    /**
     * 上传算法最终结果文件。
     *
     * @param context 算法执行上下文
     * @return 首个结果文件的存储标识
     * @throws Exception 归档或上传失败时抛出
     */
    public String uploadResult(AlgorithmExecutionContext<?> context) throws Exception {
        List<Path> outputFiles = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(context.getWorkspace().outputDirectory())) {
            paths.filter(Files::isRegularFile).forEach(outputFiles::add);
        }
        if (outputFiles.isEmpty()) {
            return null;
        }
        return uploadFiles(context.getExecution(), context.getWorkspace().outputDirectory(), outputFiles, OUTPUT);
    }

    /**
     * 上传指定目录下的文件并保留目录层级。
     *
     * @param execution       执行日志
     * @param sourceDirectory 文件所属源目录
     * @param files           待上传文件列表
     * @param remoteDirectory 远程存储目录名称
     * @return 首个上传文件的存储标识
     * @throws Exception 文件上传失败时抛出
     */
    private String uploadFiles(AlgorithmExecutionLog execution,
                               Path sourceDirectory,
                               List<Path> files,
                               String remoteDirectory) throws Exception {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        List<MultipartFile> multipartFiles = new ArrayList<>(files.size());
        for (Path file : files) {
            Path normalized = file.toAbsolutePath().normalize();
            if (!normalized.startsWith(source) || !Files.isRegularFile(normalized)) {
                throw new ServiceException("算法上传文件不在指定目录中: " + file);
            }
            String relativePath = source.relativize(normalized).toString().replace('\\', '/');
            String contentType = Files.probeContentType(normalized);
            multipartFiles.add(new PathMultipartFile(normalized, contentType, relativePath));
        }
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFiles(multipartFiles);
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(FileStorageEnum.ALGORITHM);
        request.setStorageType(execution.getFileStorageType());
        request.setTargetFileKey(relativeKey(execution, remoteDirectory));
        List<FileInfo> results = FileUploadUtils.uploadBatch(request);
        if (results == null || results.size() != multipartFiles.size()) {
            throw new ServiceException("文件服务返回的算法上传结果数量不完整");
        }
        return requiredFileKey(results.get(0));
    }

    /**
     * 校验并返回文件服务生成的存储标识。
     *
     * @param fileInfo 文件信息
     * @return 文件存储标识
     */
    private String requiredFileKey(FileInfo fileInfo) {
        if (fileInfo == null || fileInfo.getFileKey() == null || fileInfo.getFileKey().isBlank()) {
            throw new ServiceException("文件服务未返回算法文件标识");
        }
        return fileInfo.getFileKey();
    }

    /**
     * 将上传文件名称转换为安全的单层文件名。
     *
     * @param originalName 上传文件原始名称
     * @return 安全文件名
     */
    private String sanitizeFileName(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            throw new ServiceException("算法输入文件名称不能为空");
        }
        String fileName = originalName.replace('\\', '/');
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._-]", "_");
        if (fileName.isBlank() || ".".equals(fileName) || "..".equals(fileName)) {
            throw new ServiceException("算法输入文件名称不合法");
        }
        return fileName;
    }


    /**
     * 获取算法文件相对存储路径。
     *
     * @param execution   执行日志
     * @param archiveName 文件相对路径
     * @return 相对存储路径
     */
    private String relativeKey(AlgorithmExecutionLog execution, String archiveName) {
        return joinKey(resolveUploadRoot(execution), execution.getBusinessType()
                + "/" + execution.getExecutionId() + "/" + archiveName);
    }

    /**
     * 查询执行记录对应的文件上传根目录。
     *
     * @param execution 算法执行日志
     * @return 文件上传根目录
     */
    private String resolveUploadRoot(AlgorithmExecutionLog execution) {
        return executionConfigService.getRequired(execution).getUploadRoot();
    }

    /**
     * 拼接文件服务器相对路径并清理多余分隔符。
     *
     * @param root 根目录
     * @param path 子路径
     * @return 规范化相对路径
     */
    private String joinKey(String root, String path) {
        String normalizedRoot = root == null ? "" : root.trim().replace('\\', '/');
        while (normalizedRoot.startsWith("/")) {
            normalizedRoot = normalizedRoot.substring(1);
        }
        while (normalizedRoot.endsWith("/")) {
            normalizedRoot = normalizedRoot.substring(0, normalizedRoot.length() - 1);
        }
        return normalizedRoot.isBlank() ? path : normalizedRoot + "/" + path;
    }
}
