package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.enums.AlgorithmArtifactStoreStatus;
import com.hk.algorithm.domain.enums.AlgorithmArtifactType;
import com.hk.algorithm.domain.enums.AlgorithmFileReadMode;
import com.hk.algorithm.mapper.AlgorithmExecutionArtifactMapper;
import com.hk.algorithm.support.PathMultipartFile;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.core.FileStorageRegistry;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

/**
 * 算法文件制品服务。
 *
 * @author hk
 * @date 2026-07-27 18:00:00
 */
@Service
public class AlgorithmArtifactService {
    /**
     * 文件存储策略注册器。
     */
    private final FileStorageRegistry storageRegistry;
    /**
     * 算法文件制品数据访问接口。
     */
    private final AlgorithmExecutionArtifactMapper artifactMapper;

    /**
     * 创建算法文件制品服务。
     *
     * @param storageRegistry 文件存储策略注册器
     * @param artifactMapper 算法文件制品数据访问接口
     */
    public AlgorithmArtifactService(FileStorageRegistry storageRegistry,
                                    AlgorithmExecutionArtifactMapper artifactMapper) {
        this.storageRegistry = storageRegistry;
        this.artifactMapper = artifactMapper;
    }

    /**
     * 保存算法磁盘文件并记录制品元数据。
     *
     * @param executionId 执行日志主键
     * @param artifactType 文件制品类型
     * @param path 源文件路径
     * @param storageType 文件存储策略类型
     * @param readMode 文件读取方式
     * @param expectedChecksum 期望的文件校验值
     * @return 文件制品记录
     */
    public AlgorithmExecutionArtifact storePath(Long executionId,
                                                AlgorithmArtifactType artifactType,
                                                Path path,
                                                String storageType,
                                                AlgorithmFileReadMode readMode,
                                                String expectedChecksum) {
        AlgorithmExecutionArtifact artifact = createArtifact(executionId, artifactType, path, storageType, readMode);
        if (path == null || !Files.isRegularFile(path)) {
            artifact.setStoreStatus(AlgorithmArtifactStoreStatus.MISSING.name());
            artifact.setErrorMessage("文件不存在: " + path);
            artifactMapper.insert(artifact);
            return artifact;
        }
        try {
            String contentType = Files.probeContentType(path);
            PathMultipartFile multipartFile = new PathMultipartFile(path, contentType);
            FileUploadRequest uploadRequest = new FileUploadRequest();
            uploadRequest.setMultipartFile(multipartFile);
            uploadRequest.setOriginalName(multipartFile.getOriginalFilename());
            uploadRequest.setContentType(contentType);
            uploadRequest.setFileSize(multipartFile.getSize());
            uploadRequest.setBusinessType("ALGORITHM_" + artifactType.name());
            uploadRequest.setFileStorage(FileStorageEnum.COMMON);
            AbstractFileStorageStrategy strategy = storageRegistry.getStrategy(storageType);
            FileInfo fileInfo = strategy.upload(uploadRequest);
            artifact.setStorageType(fileInfo.getStorageType() == null ? storageType : fileInfo.getStorageType());
            artifact.setFileKey(fileInfo.getFileKey());
            artifact.setFileUrl(fileInfo.getUrl());
            artifact.setFileName(fileInfo.getOriginalName());
            artifact.setContentType(fileInfo.getContentType());
            artifact.setFileSize(fileInfo.getFileSize());
            String actualChecksum = sha256(path);
            if (expectedChecksum != null && !expectedChecksum.isBlank()
                    && !actualChecksum.equalsIgnoreCase(normalizeChecksum(expectedChecksum))) {
                throw new ServiceException("文件校验值不匹配，expected=" + expectedChecksum
                        + ", actual=" + actualChecksum);
            }
            artifact.setChecksum(actualChecksum);
            artifact.setStoreStatus(AlgorithmArtifactStoreStatus.STORED.name());
        } catch (Exception exception) {
            artifact.setStoreStatus(AlgorithmArtifactStoreStatus.FAILED.name());
            artifact.setErrorMessage(trimError(exception.getMessage()));
        }
        artifactMapper.insert(artifact);
        return artifact;
    }

    /**
     * 打开指定文件制品的输入流。
     *
     * @param artifact 文件制品记录
     * @return 文件输入流
     * @throws ServiceException 文件制品不可读取时抛出
     */
    public InputStream openStream(AlgorithmExecutionArtifact artifact) {
        if (artifact == null || !AlgorithmArtifactStoreStatus.STORED.name().equals(artifact.getStoreStatus())) {
            throw new ServiceException("算法文件制品不存在或未保存成功");
        }
        try {
            FileDownloadResult result = download(artifact);
            if (result.getInputStream() != null) {
                return result.getInputStream();
            }
            if (AlgorithmFileReadMode.PRESIGNED_URL.name().equals(artifact.getReadMode())
                    && result.getDownloadUrl() != null) {
                return openRemoteUrl(result.getDownloadUrl());
            }
            throw new ServiceException("当前文件读取方式未返回文件流: " + artifact.getReadMode());
        } catch (ServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ServiceException("读取算法文件失败: " + exception.getMessage());
        }
    }

    /**
     * 将远程文件制品物化到本地工作目录。
     *
     * @param artifact 文件制品记录
     * @param targetPath 目标文件路径
     * @return 目标文件路径
     */
    public Path materializeToLocal(AlgorithmExecutionArtifact artifact, Path targetPath) {
        try (InputStream inputStream = openStream(artifact)) {
            Files.createDirectories(targetPath.getParent());
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath;
        } catch (Exception exception) {
            throw new ServiceException("物化算法文件失败: " + exception.getMessage());
        }
    }

    /**
     * 下载指定文件制品。
     *
     * @param artifact 文件制品记录
     * @return 文件下载结果
     * @throws Exception 文件下载失败时抛出
     */
    public FileDownloadResult download(AlgorithmExecutionArtifact artifact) throws Exception {
        AlgorithmFileReadMode readMode = AlgorithmFileReadMode.valueOf(artifact.getReadMode());
        if (readMode == AlgorithmFileReadMode.LOCAL_PATH
                && artifact.getSourcePath() != null
                && Files.isRegularFile(Path.of(artifact.getSourcePath()))) {
            Path sourcePath = Path.of(artifact.getSourcePath());
            FileDownloadResult result = new FileDownloadResult();
            result.setInputStream(Files.newInputStream(sourcePath));
            result.setFileName(artifact.getFileName());
            result.setContentType(artifact.getContentType());
            result.setFileSize(Files.size(sourcePath));
            return result;
        }
        if (readMode == AlgorithmFileReadMode.PRESIGNED_URL
                && artifact.getFileUrl() != null && !artifact.getFileUrl().isBlank()) {
            FileDownloadResult result = new FileDownloadResult();
            result.setDownloadUrl(artifact.getFileUrl());
            result.setFileName(artifact.getFileName());
            result.setContentType(artifact.getContentType());
            result.setFileSize(artifact.getFileSize());
            return result;
        }
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(artifact.getFileKey());
        request.setFileUrl(artifact.getFileUrl());
        request.setBusinessType("ALGORITHM_" + artifact.getArtifactType());
        request.setFileStorage(FileStorageEnum.COMMON);
        return storageRegistry.getStrategy(artifact.getStorageType()).download(request);
    }

    /**
     * 打开存储组件返回的临时授权地址。
     *
     * @param url 临时授权地址
     * @return 远程文件输入流
     * @throws Exception 地址非法或远程连接失败时抛出
     */
    private InputStream openRemoteUrl(String url) throws Exception {
        URI uri = URI.create(url);
        if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            throw new ServiceException("临时授权地址仅支持 HTTP 或 HTTPS 协议");
        }
        URLConnection connection = uri.toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(30000);
        return connection.getInputStream();
    }

    /**
     * 根据主键查询文件制品。
     *
     * @param artifactId 文件制品主键
     * @return 文件制品记录
     */
    public AlgorithmExecutionArtifact getRequired(Long artifactId) {
        AlgorithmExecutionArtifact artifact = artifactMapper.selectById(artifactId);
        if (artifact == null) {
            throw new ServiceException("算法文件制品不存在: " + artifactId);
        }
        return artifact;
    }

    /**
     * 查询指定执行日志的全部文件制品。
     *
     * @param executionId 执行日志主键
     * @return 文件制品列表
     */
    public List<AlgorithmExecutionArtifact> listByExecutionId(Long executionId) {
        return artifactMapper.selectList(new LambdaQueryWrapper<AlgorithmExecutionArtifact>()
                .eq(AlgorithmExecutionArtifact::getExecutionId, executionId)
                .orderByAsc(AlgorithmExecutionArtifact::getArtifactId));
    }

    /**
     * 查询指定执行任务和制品类型的文件记录。
     *
     * @param executionId 执行日志主键
     * @param artifactType 文件制品类型
     * @return 文件制品记录
     */
    public AlgorithmExecutionArtifact getRequired(Long executionId, AlgorithmArtifactType artifactType) {
        AlgorithmExecutionArtifact artifact = artifactMapper.selectOne(
                new LambdaQueryWrapper<AlgorithmExecutionArtifact>()
                        .eq(AlgorithmExecutionArtifact::getExecutionId, executionId)
                        .eq(AlgorithmExecutionArtifact::getArtifactType, artifactType.name())
                        .orderByDesc(AlgorithmExecutionArtifact::getArtifactId)
                        .last("limit 1"));
        if (artifact == null) {
            throw new ServiceException("算法文件制品不存在: " + executionId + ", " + artifactType);
        }
        return artifact;
    }

    /**
     * 创建文件制品基础记录。
     *
     * @param executionId 执行日志主键
     * @param artifactType 文件制品类型
     * @param path 源文件路径
     * @param storageType 文件存储策略类型
     * @param readMode 文件读取方式
     * @return 文件制品基础记录
     */
    private AlgorithmExecutionArtifact createArtifact(Long executionId,
                                                       AlgorithmArtifactType artifactType,
                                                       Path path,
                                                       String storageType,
                                                       AlgorithmFileReadMode readMode) {
        AlgorithmExecutionArtifact artifact = new AlgorithmExecutionArtifact();
        artifact.setExecutionId(executionId);
        artifact.setArtifactType(artifactType.name());
        artifact.setStorageType(storageType);
        artifact.setReadMode(readMode.name());
        artifact.setStorageConfigCode("default");
        artifact.setSourcePath(path == null ? null : path.toString());
        artifact.setFileName(path == null ? null : path.getFileName().toString());
        return artifact;
    }

    /**
     * 计算文件 SHA-256 校验值。
     *
     * @param path 文件路径
     * @return SHA-256 校验值
     * @throws Exception 文件读取或摘要计算失败时抛出
     */
    private String sha256(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream inputStream = Files.newInputStream(path)) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) >= 0) {
                if (length > 0) {
                    digest.update(buffer, 0, length);
                }
            }
        }
        return "sha256:" + HexFormat.of().formatHex(digest.digest());
    }

    /**
     * 将外部校验值统一为带算法前缀的格式。
     *
     * @param checksum 外部校验值
     * @return 规范化校验值
     */
    private String normalizeChecksum(String checksum) {
        return checksum.regionMatches(true, 0, "sha256:", 0, "sha256:".length())
                ? "sha256:" + checksum.substring("sha256:".length()).toLowerCase()
                : "sha256:" + checksum.toLowerCase();
    }

    /**
     * 截断过长的异常说明。
     *
     * @param message 原始异常说明
     * @return 截断后的异常说明
     */
    private String trimError(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 2000 ? message.substring(0, 2000) : message;
    }
}
