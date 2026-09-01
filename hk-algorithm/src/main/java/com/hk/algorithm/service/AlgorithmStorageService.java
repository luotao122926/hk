package com.hk.algorithm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmWorkspace;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.PathMultipartFile;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.utils.FileArchiveUtils;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 算法文件存储服务，统一处理原始输入、执行输入、结果交接和最终结果归档。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmStorageService {

    /**
     * 输入归档文件名称。
     */
    private static final String INPUT_ARCHIVE = "input.zip";

    /**
     * 结果交接归档文件名称。
     */
    private static final String HANDOFF_ARCHIVE = "handoff.zip";

    /**
     * 最终结果归档文件名称。
     */
    private static final String RESULT_ARCHIVE = "result.zip";

    /**
     * ZIP文件内容类型。
     */
    private static final String ZIP_CONTENT_TYPE = "application/zip";

    /**
     * 上传接口接收的原始算法文件。
     *
     * @param businessType 算法业务类型
     * @param executionId 执行日志主键
     * @param file 上传文件
     * @param storageType 文件存储类型
     * @return 文件存储标识
     */
    public String uploadSubmittedFile(AlgorithmBusinessType businessType,
                                      long executionId,
                                      MultipartFile file,
                                      FileStorageType storageType) {
        String originalName = sanitizeFileName(file.getOriginalFilename());
        FileUploadRequest request = FileUploadUtils.buildUploadRequest(
                file, FileStorageEnum.ALGORITHM, storageType);
        request.setBusinessType(businessType.getCode());
        request.setTargetFileKey("staging/" + businessType.getCode()
                + "/" + executionId + "/" + originalName);
        FileInfo fileInfo = FileUploadUtils.upload(request);
        return requiredFileKey(fileInfo, "算法原始输入文件");
    }

    /**
     * 下载提交阶段保存的原始输入文件。
     *
     * @param context 算法执行上下文
     * @return 本地输入文件路径
     * @throws Exception 文件下载或写入失败时抛出
     */
    public Path downloadSubmittedFile(AlgorithmExecutionContext context) throws Exception {
        JsonNode businessData = context.getBusinessData();
        if (businessData == null || !businessData.isTextual()) {
            throw new ServiceException("算法输入文件标识不能为空");
        }
        String fileKey = normalizeSubmittedFileKey(businessData.asText());
        AlgorithmWorkspace workspace = context.getWorkspace();
        Files.createDirectories(workspace.inputDirectory());
        Path localFile = workspace.inputDirectory()
                .resolve(fileKey.substring(fileKey.lastIndexOf('/') + 1)).normalize();
        if (!localFile.startsWith(workspace.inputDirectory())) {
            throw new ServiceException("算法输入文件路径超出受控目录");
        }
        FileDownloadResult result = FileUploadUtils.download(fileKey, FileStorageEnum.ALGORITHM,
                context.getExecution().getFileStorageType());
        copyDownloadResult(result, localFile, "算法原始输入文件");
        return localFile;
    }

    /**
     * 上传算法执行输入目录。
     *
     * @param context 算法执行上下文
     * @throws Exception 归档或上传失败时抛出
     */
    public void uploadInput(AlgorithmExecutionContext context) throws Exception {
        uploadDirectory(context.getExecution(), context.getWorkspace().inputDirectory(), INPUT_ARCHIVE);
    }

    /**
     * 下载算法执行输入目录。
     *
     * @param execution 执行日志
     * @param workspace 算法工作空间
     * @throws Exception 下载或解压失败时抛出
     */
    public void downloadInput(AlgorithmExecutionLog execution,
                              AlgorithmWorkspace workspace) throws Exception {
        downloadArchive(execution, INPUT_ARCHIVE, workspace.inputDirectory());
    }

    /**
     * 上传算法进程输出交接归档。
     *
     * @param execution 执行日志
     * @param workspace 算法工作空间
     * @return 交接归档文件标识
     * @throws Exception 归档或上传失败时抛出
     */
    public String uploadHandoff(AlgorithmExecutionLog execution,
                                AlgorithmWorkspace workspace) throws Exception {
        return uploadDirectory(execution, workspace.workDirectory(), HANDOFF_ARCHIVE);
    }

    /**
     * 下载算法进程输出交接归档。
     *
     * @param execution 执行日志
     * @param workspace 算法工作空间
     * @throws Exception 下载或解压失败时抛出
     */
    public void downloadHandoff(AlgorithmExecutionLog execution,
                                AlgorithmWorkspace workspace) throws Exception {
        downloadArchive(execution, HANDOFF_ARCHIVE, workspace.workDirectory());
    }

    /**
     * 上传算法最终结果文件。
     *
     * @param context 算法执行上下文
     * @return 最终结果归档文件标识
     * @throws Exception 归档或上传失败时抛出
     */
    public String uploadResult(AlgorithmExecutionContext context) throws Exception {
        return uploadDirectory(context.getExecution(),
                context.getWorkspace().outputDirectory(), RESULT_ARCHIVE);
    }

    /**
     * 删除执行完成后不再需要的远程中间文件。
     *
     * @param execution 执行日志
     */
    public void deleteIntermediateFiles(AlgorithmExecutionLog execution) {
        try {
            FileUploadUtils.delete(fullKey(execution, INPUT_ARCHIVE), execution.getFileStorageType());
            FileUploadUtils.delete(fullKey(execution, HANDOFF_ARCHIVE), execution.getFileStorageType());
        } catch (Exception ignored) {
        }
    }

    /**
     * 删除提交阶段保存的原始文件。
     *
     * @param fileKey 文件存储标识
     * @param storageType 文件存储类型
     */
    public void deleteSubmittedFile(String fileKey, FileStorageType storageType) {
        FileUploadUtils.delete(fileKey, storageType);
    }

    /**
     * 将本地目录归档并上传。
     *
     * @param execution 执行日志
     * @param sourceDirectory 待归档目录
     * @param archiveName 归档文件名称
     * @return 文件存储标识
     * @throws Exception 归档或上传失败时抛出
     */
    private String uploadDirectory(AlgorithmExecutionLog execution,
                                   Path sourceDirectory,
                                   String archiveName) throws Exception {
        Path archive = Files.createTempFile("algorithm-" + execution.getExecutionId() + "-", ".zip");
        try {
            FileArchiveUtils.createZip(sourceDirectory, archive);
            FileUploadRequest request = new FileUploadRequest();
            request.setMultipartFile(new PathMultipartFile(archive, ZIP_CONTENT_TYPE));
            request.setOriginalName(archiveName);
            request.setContentType(ZIP_CONTENT_TYPE);
            request.setFileSize(Files.size(archive));
            request.setBusinessType(execution.getBusinessType());
            request.setFileStorage(FileStorageEnum.ALGORITHM);
            request.setStorageType(execution.getFileStorageType());
            request.setTargetFileKey(relativeKey(execution, archiveName));
            return requiredFileKey(FileUploadUtils.upload(request), archiveName);
        } finally {
            Files.deleteIfExists(archive);
        }
    }

    /**
     * 下载并解压指定算法归档。
     *
     * @param execution 执行日志
     * @param archiveName 归档文件名称
     * @param targetDirectory 解压目标目录
     * @throws Exception 下载或解压失败时抛出
     */
    private void downloadArchive(AlgorithmExecutionLog execution,
                                 String archiveName,
                                 Path targetDirectory) throws Exception {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(relativeKey(execution, archiveName));
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(FileStorageEnum.ALGORITHM);
        request.setStorageType(execution.getFileStorageType());
        FileDownloadResult result = FileUploadUtils.download(request);
        Path archive = Files.createTempFile("algorithm-" + execution.getExecutionId() + "-", ".zip");
        try {
            copyDownloadResult(result, archive, archiveName);
            FileArchiveUtils.extractZip(archive, targetDirectory);
        } finally {
            Files.deleteIfExists(archive);
        }
    }

    /**
     * 将文件下载结果写入本地路径。
     *
     * @param result 文件下载结果
     * @param targetPath 本地目标路径
     * @param fileDescription 文件说明
     * @throws Exception 下载结果无效或写入失败时抛出
     */
    private void copyDownloadResult(FileDownloadResult result,
                                    Path targetPath,
                                    String fileDescription) throws Exception {
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的" + fileDescription);
        }
        Files.createDirectories(targetPath.getParent());
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 校验并返回文件服务生成的存储标识。
     *
     * @param fileInfo 文件信息
     * @param fileDescription 文件说明
     * @return 文件存储标识
     */
    private String requiredFileKey(FileInfo fileInfo, String fileDescription) {
        if (fileInfo == null || fileInfo.getFileKey() == null || fileInfo.getFileKey().isBlank()) {
            throw new ServiceException("文件服务未返回" + fileDescription + "标识");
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
     * 规范化并校验提交阶段的文件标识。
     *
     * @param fileKey 原始文件标识
     * @return 规范化文件标识
     */
    private String normalizeSubmittedFileKey(String fileKey) {
        String normalized = fileKey == null ? "" : fileKey.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.startsWith("algorithm/staging/")
                || normalized.contains("../") || normalized.contains(":")) {
            throw new ServiceException("算法输入文件标识不合法: " + fileKey);
        }
        return normalized;
    }

    /**
     * 获取算法归档相对存储路径。
     *
     * @param execution 执行日志
     * @param archiveName 归档名称
     * @return 相对存储路径
     */
    private String relativeKey(AlgorithmExecutionLog execution, String archiveName) {
        return execution.getBusinessType() + "/" + execution.getExecutionId() + "/" + archiveName;
    }

    /**
     * 获取算法归档完整存储路径。
     *
     * @param execution 执行日志
     * @param archiveName 归档名称
     * @return 完整存储路径
     */
    private String fullKey(AlgorithmExecutionLog execution, String archiveName) {
        return "algorithm/" + relativeKey(execution, archiveName);
    }
}
