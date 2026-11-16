package com.hk.common.file.client.remote;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.file.MimeTypeUtils;
import com.hk.common.file.client.AbstractFileStorageClient;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.jcraft.jsch.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static com.hk.common.file.constant.FileConstants.*;

/**
 * 远程服务器SFTP文件存储客户端。
 *
 * @author hk
 * @date 2026-08-28 11:00:00
 */
@Component
public class RemoteServerFileStorageClient extends AbstractFileStorageClient {

    private final FileProperties properties;

    /**
     * 创建远程服务器文件存储客户端。
     *
     * @param properties 公共文件组件配置属性
     */
    public RemoteServerFileStorageClient(FileProperties properties) {
        this.properties = properties;
    }

    /**
     * 获取远程服务器存储类型。
     *
     * @return 远程服务器存储类型
     */
    @Override
    public FileStorageType getStorageType() {
        return FileStorageType.REMOTE_SERVER;
    }

    /**
     * 通过SFTP将文件上传到远程服务器。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     * @throws Exception 文件校验、连接或上传失败时抛出
     */
    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        MultipartFile file = validateUploadRequest(request);
        assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        String fileKey = buildFileKey(request, file);
        ChannelSftp channel = openChannel();
        try (InputStream inputStream = file.getInputStream()) {
            String remotePath = resolveRemotePath(fileKey);
            createDirectories(channel, parentPath(remotePath));
            channel.put(inputStream, remotePath);
            return buildFileInfo(fileKey, file,
                    joinUrl(properties.getRemoteServer().getDomain(), EMPTY_PATH, fileKey));
        } finally {
            close(channel);
        }
    }

    /**
     * 通过同一个SFTP通道批量上传文件，避免重复创建会话和通道。
     *
     * @param request 批量文件上传请求
     * @return 文件存储结果集合
     * @throws Exception 批量上传失败时抛出
     */
    @Override
    public List<FileInfo> uploadBatch(FileUploadRequest request) throws Exception {
        if (request == null || request.getMultipartFiles() == null) {
            throw new ServiceException("批量文件上传请求不能为空");
        }
        ChannelSftp channel = openChannel();
        try {
            List<FileInfo> results = new ArrayList<>(request.getMultipartFiles().size());
            for (MultipartFile file : request.getMultipartFiles()) {
                FileUploadRequest item = new FileUploadRequest();
                item.setMultipartFile(file);
                item.setOriginalName(file.getOriginalFilename());
                item.setContentType(file.getContentType());
                item.setFileSize(file.getSize());
                item.setBusinessType(request.getBusinessType());
                item.setFileStorage(request.getFileStorage());
                item.setStorageType(request.getStorageType());
                String target = request.getTargetFileKey();
                item.setTargetFileKey(hasText(target)
                        ? target.replaceAll("[/\\\\]+$", "") + "/" + file.getOriginalFilename()
                        : null);
                MultipartFile validated = validateUploadRequest(item);
                assertAllowed(validated, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
                String fileKey = buildFileKey(item, validated);
                String remotePath = resolveRemotePath(fileKey);
                createDirectories(channel, parentPath(remotePath));
                try (InputStream inputStream = validated.getInputStream()) {
                    channel.put(inputStream, remotePath);
                }
                results.add(buildFileInfo(fileKey, validated,
                        joinUrl(properties.getRemoteServer().getDomain(), EMPTY_PATH, fileKey)));
            }
            return results;
        } finally {
            close(channel);
        }
    }

    /**
     * 通过SFTP从远程服务器下载文件。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     * @throws Exception 连接或下载失败时抛出
     */
    @Override
    public FileDownloadResult download(FileDownloadRequest request) throws Exception {
        String fileKey = resolveFileKey(request);
        ChannelSftp channel = openChannel();
        try {
            String remotePath = resolveRemotePath(fileKey);
            long fileSize = channel.stat(remotePath).getSize();
            InputStream remoteInputStream = channel.get(remotePath);
            FileDownloadResult result = new FileDownloadResult();
            result.setInputStream(closeConnectionWith(remoteInputStream, channel));
            result.setFileName(fileKey.substring(fileKey.lastIndexOf(PATH_SEPARATOR_CHAR) + 1));
            result.setFileSize(fileSize);
            result.setDownloadUrl(joinUrl(
                    properties.getRemoteServer().getDomain(), EMPTY_PATH, fileKey));
            return result;
        } catch (Exception exception) {
            close(channel);
            throw exception;
        }
    }

    /**
     * 通过SFTP删除远程服务器文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     * @throws Exception 连接或删除失败时抛出
     */
    @Override
    public void delete(String fileKey) throws Exception {
        ChannelSftp channel = openChannel();
        try {
            channel.rm(resolveRemotePath(resolveFileKey(fileKey)));
        } finally {
            close(channel);
        }
    }

    /**
     * 创建并连接SFTP通道，仅在实际文件操作时校验远程服务器配置。
     *
     * @return 已连接的SFTP通道
     * @throws Exception SSH或SFTP连接失败时抛出
     */
    private ChannelSftp openChannel() throws Exception {
        FileProperties.RemoteServer remote = requiredProperties();
        JSch jsch = new JSch();
        if (remote.isStrictHostKeyChecking()) {
            if (!hasText(remote.getKnownHostsPath())) {
                throw new ServiceException("远程服务器启用主机密钥校验时必须配置knownHostsPath");
            }
            jsch.setKnownHosts(remote.getKnownHostsPath());
        }
        Session session = jsch.getSession(remote.getUsername(), remote.getHost(), remote.getPort());
        session.setPassword(remote.getPassword());
        Properties sessionConfig = new Properties();
        sessionConfig.put(STRICT_HOST_KEY_CHECKING,
                remote.isStrictHostKeyChecking() ? SSH_OPTION_ENABLED : SSH_OPTION_DISABLED);
        session.setConfig(sessionConfig);
        session.connect(remote.getConnectTimeoutMillis());
        ChannelSftp channel = (ChannelSftp) session.openChannel(SFTP_CHANNEL_TYPE);
        try {
            channel.connect(remote.getConnectTimeoutMillis());
            return channel;
        } catch (Exception exception) {
            session.disconnect();
            throw exception;
        }
    }

    /**
     * 校验并获取远程服务器配置。
     *
     * @return 远程服务器配置
     */
    private FileProperties.RemoteServer requiredProperties() {
        FileProperties.RemoteServer remote = properties.getRemoteServer();
        if (remote == null || !hasText(remote.getHost()) || !hasText(remote.getUsername())
                || !hasText(remote.getPassword()) || !hasText(remote.getBasePath())) {
            throw new ServiceException("远程服务器文件存储缺少host、username、password或basePath配置");
        }
        if (remote.getPort() <= 0 || remote.getConnectTimeoutMillis() <= 0) {
            throw new ServiceException("远程服务器端口和连接超时时间必须大于0");
        }
        return remote;
    }

    /**
     * 从下载请求中解析业务目录内的文件标识。
     *
     * @param request 文件下载请求
     * @return 规范化文件标识
     */
    private String resolveFileKey(FileDownloadRequest request) {
        String fileKey = validateDownloadRequest(request);
        String resolved = resolveFileKey(fileKey);
        return normalizeFileKey(resolved, request.getFileStorage());
    }

    /**
     * 从文件访问地址中提取远程文件标识。
     *
     * @param fileKey 文件存储标识或访问地址
     * @return 去除域名前缀的文件标识
     */
    private String resolveFileKey(String fileKey) {
        String domain = properties.getRemoteServer().getDomain();
        String resolved = hasText(domain)
                ? substringAfter(fileKey, trimTrailingSlash(domain) + PATH_SEPARATOR)
                : EMPTY_PATH;
        return trimLeadingSlash(hasText(resolved) ? resolved : fileKey);
    }

    /**
     * 将文件标识转换为远程服务器绝对路径。
     *
     * @param fileKey 文件存储标识
     * @return 远程服务器绝对路径
     */
    private String resolveRemotePath(String fileKey) {
        String normalizedFileKey = trimLeadingSlash(
                fileKey.replace(WINDOWS_PATH_SEPARATOR_CHAR, PATH_SEPARATOR_CHAR));
        if (normalizedFileKey.isBlank() || normalizedFileKey.contains(PATH_SCHEME_SEPARATOR)
                || normalizedFileKey.indexOf(NULL_CHARACTER) >= 0) {
            throw new ServiceException("远程服务器文件标识格式非法: " + fileKey);
        }
        for (String segment : normalizedFileKey.split(PATH_SEPARATOR)) {
            if (segment.isBlank() || CURRENT_DIRECTORY.equals(segment)
                    || PARENT_DIRECTORY.equals(segment)) {
                throw new ServiceException("远程服务器文件标识不允许目录跳转: " + fileKey);
            }
        }
        String basePath = trimTrailingSlash(requiredProperties().getBasePath()
                .replace(WINDOWS_PATH_SEPARATOR_CHAR, PATH_SEPARATOR_CHAR));
        return basePath + PATH_SEPARATOR + normalizedFileKey;
    }

    /**
     * 递归创建远程目录。
     *
     * @param channel   已连接的SFTP通道
     * @param directory 远程目录
     * @throws SftpException 远程目录查询或创建失败时抛出
     */
    private void createDirectories(ChannelSftp channel, String directory) throws SftpException {
        String normalized = directory.replace(WINDOWS_PATH_SEPARATOR_CHAR, PATH_SEPARATOR_CHAR);
        String current = normalized.startsWith(PATH_SEPARATOR) ? PATH_SEPARATOR : EMPTY_PATH;
        for (String segment : normalized.split(PATH_SEPARATOR)) {
            if (segment.isBlank()) {
                continue;
            }
            current = current.endsWith(PATH_SEPARATOR)
                    ? current + segment
                    : current + PATH_SEPARATOR + segment;
            try {
                channel.stat(current);
            } catch (SftpException exception) {
                if (exception.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    throw exception;
                }
                channel.mkdir(current);
            }
        }
    }

    /**
     * 获取远程文件父目录。
     *
     * @param remotePath 远程文件路径
     * @return 远程父目录
     */
    private String parentPath(String remotePath) {
        int separator = remotePath.lastIndexOf(PATH_SEPARATOR_CHAR);
        return separator <= 0 ? PATH_SEPARATOR : remotePath.substring(0, separator);
    }

    /**
     * 创建在流关闭时同步释放SFTP连接的输入流。
     *
     * @param inputStream 远程文件输入流
     * @param channel     SFTP通道
     * @return 具备连接释放能力的输入流
     */
    private InputStream closeConnectionWith(InputStream inputStream, ChannelSftp channel) {
        return new FilterInputStream(inputStream) {
            @Override
            public void close() throws IOException {
                try {
                    super.close();
                } finally {
                    RemoteServerFileStorageClient.this.close(channel);
                }
            }
        };
    }

    /**
     * 关闭SFTP通道及其SSH会话。
     *
     * @param channel 待关闭SFTP通道
     */
    private void close(ChannelSftp channel) {
        if (channel == null) {
            return;
        }
        Session session = null;
        try {
            session = channel.getSession();
        } catch (JSchException exception) {
            session = null;
        }
        channel.disconnect();
        if (session != null) {
            session.disconnect();
        }
    }
}
