package com.hk.algorithm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;
import com.hk.algorithm.extension.AlgorithmBusinessExtensionRegistry;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.PathMultipartFile;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileArchiveUtils;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 算法执行运行时，统一管理工作目录、归档传输和本地进程规格。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Service
public class AlgorithmRuntime {

    private static final String STATUS_FILE = "status.json";
    private static final String LOG_FILE = "run.log";
    private static final String INPUT_ARCHIVE = "input.zip";
    private static final String HANDOFF_ARCHIVE = "handoff.zip";
    private static final String FINAL_ARCHIVE = "execution.zip";
    private static final String ZIP_CONTENT_TYPE = "application/zip";
    private static final String STAGING_PREFIX = "algorithm/staging/";
    private final IAlgorithmExecutionConfigService executionConfigService;
    private final AlgorithmBusinessExtensionRegistry extensionRegistry;
    /**
     * 已解析的执行根目录，键为执行标识。
     */
    private final ConcurrentMap<Long, Path> algorithmRootCache = new ConcurrentHashMap<>();

    /**
     * 创建算法运行时。
     *
     * @param executionConfigService 算法执行配置服务
     * @param extensionRegistry 业务扩展注册中心
     */
    public AlgorithmRuntime(IAlgorithmExecutionConfigService executionConfigService,
                            AlgorithmBusinessExtensionRegistry extensionRegistry) {
        this.executionConfigService = executionConfigService;
        this.extensionRegistry = extensionRegistry;
    }

    /**
     * 准备算法输入目录并上传输入归档。
     *
     * @param execution    执行日志
     * @param config       执行配置
     * @param inputType    输入类型
     * @param businessData 规范化业务数据
     * @param extension    业务扩展
     * @throws Exception 输入物化或归档上传失败时抛出
     */
    public void assembleInput(AlgorithmExecutionLog execution,
                              AlgorithmExecutionConfig config,
                              AlgorithmInputType inputType,
                              JsonNode businessData,
                              AlgorithmBusinessExtension extension) throws Exception {
        Path workDirectory = resolveWorkDirectory(execution);
        FileArchiveUtils.deleteDirectory(workDirectory);
        Files.createDirectories(extension.resolveInputDirectory(execution, config));
        Path stagedInputFile = null;
        if (inputType == AlgorithmInputType.FILE) {
            stagedInputFile = downloadStagedFile(execution, businessData);
        }
        AlgorithmExecutionContext context = context(execution, config, inputType,
                businessData, stagedInputFile);
        extension.prepareInput(context);
        upload(execution, ArchiveScene.INPUT);
    }

    /**
     * 下载输入归档并展开到算法工作目录。
     *
     * @param execution 执行日志
     * @throws Exception 归档下载或解压失败时抛出
     */
    public void downloadInput(AlgorithmExecutionLog execution) throws Exception {
        downloadArchive(execution, INPUT_ARCHIVE, resolveInputDirectory(execution));
    }

    /**
     * 根据算法编码和业务目录构建进程启动规格。
     *
     * @param execution 执行日志
     * @param config    执行配置
     * @return 进程启动规格
     */
    public AlgorithmProcessSpec buildProcess(AlgorithmExecutionLog execution,
                                             AlgorithmExecutionConfig config) {
        if (config.getAlgorithmCode() == null || config.getAlgorithmCode().isBlank()) {
            throw new ServiceException("算法编码不能为空");
        }
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        Path inputDirectory = extension.resolveInputDirectory(execution, config);
        Path outputDirectory = extension.resolveOutputDirectory(execution, config);
        List<String> command = List.of(config.getAlgorithmCode(),
                inputDirectory.toString(), outputDirectory.toString());
        return new AlgorithmProcessSpec(command, Map.of());
    }

    /**
     * 上传算法执行交接归档。
     *
     * @param execution 执行日志
     * @throws Exception 归档生成或上传失败时抛出
     */
    public void uploadHandoff(AlgorithmExecutionLog execution) throws Exception {
        upload(execution, ArchiveScene.HANDOFF);
    }

    /**
     * 下载算法交接归档。
     *
     * @param execution 执行日志
     * @throws Exception 归档下载或解压失败时抛出
     */
    public void downloadHandoff(AlgorithmExecutionLog execution) throws Exception {
        downloadArchive(execution, HANDOFF_ARCHIVE, resolveWorkDirectory(execution));
    }

    /**
     * 上传最终执行归档。
     *
     * @param execution 执行日志
     * @return 最终归档文件标识
     * @throws Exception 归档生成或上传失败时抛出
     */
    public String uploadFinalArchive(AlgorithmExecutionLog execution) throws Exception {
        return upload(execution, ArchiveScene.FINAL_ARCHIVE);
    }

    /**
     * 清理算法执行产生的本地目录。
     *
     * @param execution 执行日志
     */
    public void cleanupLocal(AlgorithmExecutionLog execution) {
        cleanupLocal(execution, true);
    }

    /**
     * 按结果保留配置清理算法本地目录。
     *
     * @param execution       执行日志
     * @param deleteResultFiles 是否删除结果文件及执行目录
     */
    public void cleanupLocal(AlgorithmExecutionLog execution, boolean deleteResultFiles) {
        try {
            if (deleteResultFiles) {
                FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
            }
        } catch (Exception ignored) {
        } finally {
            algorithmRootCache.remove(execution.getExecutionId());
        }
    }

    /**
     * 清理执行完成后不再需要的远程中间归档。
     *
     * @param execution 执行日志
     */
    public void cleanupArtifacts(AlgorithmExecutionLog execution) {
        try {
            FileUploadUtils.delete(fullKey(execution, INPUT_ARCHIVE), execution.getFileStorageType());
            FileUploadUtils.delete(fullKey(execution, HANDOFF_ARCHIVE), execution.getFileStorageType());
        } catch (Exception ignored) {
        }
    }

    /**
     * 创建业务扩展使用的统一执行上下文。
     *
     * @param execution       执行日志
     * @param config          执行配置
     * @param inputType       输入类型
     * @param businessData    业务数据
     * @param stagedInputFile 文件输入暂存路径
     * @return 执行上下文
     */
    public AlgorithmExecutionContext context(AlgorithmExecutionLog execution,
                                             AlgorithmExecutionConfig config,
                                             AlgorithmInputType inputType,
                                             JsonNode businessData,
                                             Path stagedInputFile) {
        return AlgorithmExecutionContext.builder()
                .execution(execution)
                .config(config)
                .inputType(inputType)
                .businessData(businessData)
                .workDirectory(resolveWorkDirectory(execution))
                .inputDirectory(extensionRegistry.getRequired(execution)
                        .resolveInputDirectory(execution, config))
                .outputDirectory(extensionRegistry.getRequired(execution)
                        .resolveOutputDirectory(execution, config))
                .statusPath(resolveStatusPath(execution))
                .logPath(resolveLogPath(execution))
                .stagedInputFile(stagedInputFile)
                .build();
    }

    /**
     * 获取算法工作目录。
     *
     * @param execution 执行日志
     * @return 工作目录
     */
    public Path resolveWorkDirectory(AlgorithmExecutionLog execution) {
        Path root = rootPath(execution);
        Path result = root.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!result.startsWith(root)) {
            throw new ServiceException("算法执行目录超出受控根目录");
        }
        return result;
    }

    /**
     * 获取算法输入目录。
     *
     * @param execution 执行日志
     * @return 输入目录
     */
    public Path resolveInputDirectory(AlgorithmExecutionLog execution) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        return extensionRegistry.getRequired(execution).resolveInputDirectory(execution, config);
    }

    /**
     * 获取算法输出目录。
     *
     * @param execution 执行日志
     * @return 输出目录
     */
    public Path resolveOutputDirectory(AlgorithmExecutionLog execution) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        return extensionRegistry.getRequired(execution).resolveOutputDirectory(execution, config);
    }

    /**
     * 获取算法状态文件路径。
     *
     * @param execution 执行日志
     * @return 状态文件路径
     */
    public Path resolveStatusPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(STATUS_FILE);
    }

    /**
     * 获取算法运行日志路径。
     *
     * @param execution 执行日志
     * @return 运行日志路径
     */
    public Path resolveLogPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(LOG_FILE);
    }

    private Path downloadStagedFile(AlgorithmExecutionLog execution,
                                    JsonNode businessData) throws Exception {
        if (businessData == null || !businessData.isTextual()) {
            throw new ServiceException("算法输入文件标识不能为空");
        }
        String fileKey = normalizeFileKey(businessData.asText());
        Path inputDirectory = resolveInputDirectory(execution);
        Files.createDirectories(inputDirectory);
        Path local = inputDirectory.resolve(fileKey.substring(fileKey.lastIndexOf('/') + 1)).normalize();
        if (!local.startsWith(inputDirectory)) {
            throw new ServiceException("算法输入文件路径超出受控目录");
        }
        FileDownloadResult result = FileUploadUtils.download(fileKey, FileStorageEnum.ALGORITHM,
                execution.getFileStorageType());
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法输入文件: " + fileKey);
        }
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, local, StandardCopyOption.REPLACE_EXISTING);
        }
        return local;
    }

    private String upload(AlgorithmExecutionLog execution, ArchiveScene scene) throws Exception {
        String archiveName = switch (scene) {
            case INPUT -> INPUT_ARCHIVE;
            case HANDOFF -> HANDOFF_ARCHIVE;
            case FINAL_ARCHIVE -> FINAL_ARCHIVE;
        };
        Path source = scene == ArchiveScene.INPUT
                ? resolveInputDirectory(execution) : resolveWorkDirectory(execution);
        Path archive = Files.createTempFile("algorithm-" + execution.getExecutionId() + "-", ".zip");
        FileArchiveUtils.createZip(source, archive);
        try {
            FileUploadRequest request = new FileUploadRequest();
            request.setMultipartFile(new PathMultipartFile(archive, ZIP_CONTENT_TYPE));
            request.setOriginalName(archiveName);
            request.setContentType(ZIP_CONTENT_TYPE);
            request.setFileSize(Files.size(archive));
            request.setBusinessType(execution.getBusinessType());
            request.setFileStorage(FileStorageEnum.ALGORITHM);
            request.setStorageType(execution.getFileStorageType());
            request.setTargetFileKey(relativeKey(execution, archiveName));
            FileInfo fileInfo = FileUploadUtils.upload(request);
            if (fileInfo == null || fileInfo.getFileKey() == null || fileInfo.getFileKey().isBlank()) {
                throw new ServiceException("文件服务未返回算法归档文件标识: " + archiveName);
            }
            return fileInfo.getFileKey();
        } finally {
            Files.deleteIfExists(archive);
        }
    }

    private void downloadArchive(AlgorithmExecutionLog execution,
                                 String archiveName,
                                 Path target) throws Exception {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(relativeKey(execution, archiveName));
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(FileStorageEnum.ALGORITHM);
        request.setStorageType(execution.getFileStorageType());
        FileDownloadResult result = FileUploadUtils.download(request);
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法归档流: " + archiveName);
        }
        Path archive = Files.createTempFile("algorithm-" + execution.getExecutionId() + "-", ".zip");
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, archive, StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
            FileArchiveUtils.extractZip(archive, target);
        } finally {
            Files.deleteIfExists(archive);
        }
    }

    private String normalizeFileKey(String fileKey) {
        String normalized = fileKey == null ? "" : fileKey.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.startsWith(STAGING_PREFIX)
                || normalized.contains("../") || normalized.contains(":")) {
            throw new ServiceException("算法输入文件标识不合法: " + fileKey);
        }
        return normalized;
    }

    /**
     * 获取配置指定的算法根目录。
     *
     * @param execution 执行日志
     * @return 算法根目录
     */
    private Path rootPath(AlgorithmExecutionLog execution) {
        Long executionId = execution.getExecutionId();
        return algorithmRootCache.computeIfAbsent(executionId, ignored -> loadAlgorithmRoot(execution));
    }

    /**
     * 从执行配置读取并规范化算法根目录。
     *
     * @param execution 执行日志
     * @return 规范化后的算法根目录
     */
    private Path loadAlgorithmRoot(AlgorithmExecutionLog execution) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        if (config.getAlgorithmRoot() == null || config.getAlgorithmRoot().isBlank()) {
            throw new ServiceException("算法执行配置缺少算法根目录: " + config.getConfigId());
        }
        return Path.of(config.getAlgorithmRoot()).toAbsolutePath().normalize();
    }

    private String relativeKey(AlgorithmExecutionLog execution, String archiveName) {
        return execution.getBusinessType() + "/" + execution.getExecutionId() + "/" + archiveName;
    }

    private String fullKey(AlgorithmExecutionLog execution, String archiveName) {
        return "algorithm/" + relativeKey(execution, archiveName);
    }

    /**
     * 归档生命周期场景。
     */
    private enum ArchiveScene {
        INPUT, HANDOFF, FINAL_ARCHIVE
    }
}
