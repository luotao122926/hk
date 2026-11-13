package com.hk.common.file.client;

import com.hk.common.file.multipart.InputStreamMultipartFile;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.exception.file.FileException;
import com.hk.common.core.exception.file.FileNameLengthLimitExceededException;
import com.hk.common.core.exception.file.FileSizeLimitExceededException;
import com.hk.common.core.exception.file.InvalidExtensionException;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileTypeUtils;
import com.hk.common.core.utils.file.MimeTypeUtils;
import com.hk.common.core.utils.id.Seq;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.executor.FileThreadPool;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;

/**
 * 文件存储客户端抽象基类。
 *
 * @author hk
 * @date 2026-07-29 10:05:00
 */
public abstract class AbstractFileStorageClient implements FileStorageClient {

    /**
     * 默认允许上传的最大文件大小。
     */
    protected static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024L;
    /**
     * 默认允许上传的最大文件名长度。
     */
    protected static final int DEFAULT_FILE_NAME_LENGTH = 100;

    /**
     * 批量上传文件并限制并发数量。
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
        List<MultipartFile> files = request.getMultipartFiles();
        List<Future<FileInfo>> futures = new ArrayList<>(files.size());
        for (MultipartFile file : files) {
            FileUploadRequest item = copyRequest(request, file);
            futures.add(FileThreadPool.executor().submit(() -> upload(item)));
        }
        List<FileInfo> results = new ArrayList<>(files.size());
        for (Future<FileInfo> future : futures) {
            results.add(future.get());
        }
        return results;
    }

    /**
     * 复制批量请求的公共属性并绑定当前文件。
     *
     * @param source 批量请求
     * @param file   当前文件
     * @return 单文件上传请求
     */
    private FileUploadRequest copyRequest(FileUploadRequest source, MultipartFile file) {
        FileUploadRequest target = new FileUploadRequest();
        target.setMultipartFile(file);
        target.setOriginalName(file.getOriginalFilename());
        target.setContentType(file.getContentType());
        target.setFileSize(file.getSize());
        target.setBusinessType(source.getBusinessType());
        target.setFileStorage(source.getFileStorage());
        target.setStorageType(source.getStorageType());
        String targetDirectory = source.getTargetFileKey();
        target.setTargetFileKey(hasText(targetDirectory)
                ? targetDirectory.replaceAll("[/\\\\]+$", "") + "/" + file.getOriginalFilename()
                : null);
        return target;
    }

    /**
     * 校验文件上传请求并返回表单文件对象。
     *
     * @param request 文件上传请求
     * @return 表单文件对象
     */
    protected MultipartFile validateUploadRequest(FileUploadRequest request) {
        if (request == null) {
            throw new ServiceException("文件上传请求不能为空");
        }
        if (request.getFileStorage() == null) {
            throw new ServiceException("文件业务存储目录不能为空");
        }
        MultipartFile file = request.getMultipartFile();
        if (file != null) {
            return file;
        }
        if (request.getInputStream() == null) {
            throw new ServiceException("文件上传对象或输入流不能为空");
        }
        if (StringUtils.isEmpty(request.getOriginalName())) {
            throw new ServiceException("输入流上传的文件名称不能为空");
        }
        long fileSize = request.getFileSize() == null ? 0L : request.getFileSize();
        return new InputStreamMultipartFile(request.getOriginalName(), request.getContentType(),
                fileSize, request.getInputStream());
    }

    /**
     * 校验文件下载请求并返回文件标识。
     *
     * @param request 文件下载请求
     * @return 文件存储唯一标识或文件访问地址
     */
    protected String validateDownloadRequest(FileDownloadRequest request) {
        if (request == null) {
            throw new ServiceException("文件下载请求不能为空");
        }
        if (request.getFileStorage() == null) {
            throw new ServiceException("文件业务存储目录不能为空");
        }
        String fileKey = hasText(request.getFileKey()) ? request.getFileKey() : request.getFileUrl();
        if (!hasText(fileKey)) {
            throw new ServiceException("文件下载标识不能为空");
        }
        return fileKey;
    }

    /**
     * 根据上传请求生成文件存储标识。
     *
     * @param request 文件上传请求
     * @param file    表单文件对象
     * @return 文件存储唯一标识
     */
    protected String buildFileKey(FileUploadRequest request, MultipartFile file) {
        String targetFileKey = resolveTargetFileKey(request.getTargetFileKey(), request.getFileStorage());
        return targetFileKey == null ? extractFilename(file, request.getFileStorage()) : targetFileKey;
    }

    /**
     * 规范化调用方指定的目标文件标识。
     *
     * @param targetFileKey 调用方指定的目标文件标识
     * @param fileStorage   文件业务存储目录
     * @return 规范化后的文件存储唯一标识
     */
    protected String resolveTargetFileKey(String targetFileKey, FileStorageEnum fileStorage) {
        if (StringUtils.isEmpty(targetFileKey)) {
            return null;
        }
        if (fileStorage == null) {
            throw new IllegalArgumentException("文件业务存储目录不能为空");
        }
        String normalized = targetFileKey.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isEmpty() || normalized.contains(":") || normalized.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("目标文件标识格式非法: " + targetFileKey);
        }
        for (String segment : normalized.split("/")) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                throw new IllegalArgumentException("目标文件标识不允许包含空目录或目录跳转: " + targetFileKey);
            }
        }
        String relativePath = trimPath(fileStorage.getRelativePath());
        if (normalized.equals(relativePath) || normalized.startsWith(relativePath + "/")) {
            return normalized;
        }
        return relativePath + "/" + normalized;
    }

    /**
     * 上传文件到本地目录。
     *
     * @param baseDir       本地保存根目录
     * @param file          上传文件
     * @param fileStorage   文件业务存储目录
     * @param targetFileKey 调用方指定的目标文件标识
     * @return 文件相对访问路径
     * @throws IOException 文件校验或写入失败时抛出
     */
    protected String uploadLocalFile(String baseDir,
                                     MultipartFile file,
                                     FileStorageEnum fileStorage,
                                     String targetFileKey) throws IOException {
        try {
            assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
            String fileName = hasText(targetFileKey) ? resolveTargetFileKey(targetFileKey, fileStorage) : extractFilename(file, fileStorage);
            String absPath = getAbsoluteFile(baseDir, fileName).getAbsolutePath();
            file.transferTo(Paths.get(absPath));
            return getPathFileName(fileName);
        } catch (FileException exception) {
            throw new IOException(exception.getDefaultMessage(), exception);
        } catch (Exception exception) {
            throw new IOException(exception.getMessage(), exception);
        }
    }

    /**
     * 生成上传文件存储名称。
     *
     * @param file        上传文件
     * @param fileStorage 文件业务存储目录
     * @return 文件存储名称
     */
    protected String extractFilename(MultipartFile file, FileStorageEnum fileStorage) {
        FileStorageEnum storage = fileStorage == null ? FileStorageEnum.COMMON : fileStorage;
        return StringUtils.format("{}/{}/{}_{}.{}", trimPath(storage.getRelativePath()), DateUtils.datePath(),
                FilenameUtils.getBaseName(file.getOriginalFilename()),
                Seq.getId(Seq.uploadSeqType),
                FileTypeUtils.getExtension(file));
    }

    /**
     * 校验上传文件是否满足大小和后缀限制。
     *
     * @param file             上传文件
     * @param allowedExtension 允许上传的文件后缀
     * @throws FileSizeLimitExceededException 文件大小超过限制时抛出
     * @throws InvalidExtensionException      文件后缀不合法时抛出
     */
    protected void assertAllowed(MultipartFile file, String[] allowedExtension)
            throws FileSizeLimitExceededException, InvalidExtensionException {
        int fileNameLength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNameLength > DEFAULT_FILE_NAME_LENGTH) {
            throw new FileNameLengthLimitExceededException(DEFAULT_FILE_NAME_LENGTH);
        }
        long size = file.getSize();
        if (size > DEFAULT_MAX_SIZE) {
            throw new FileSizeLimitExceededException(DEFAULT_MAX_SIZE / 1024 / 1024);
        }
        String fileName = file.getOriginalFilename();
        String extension = FileTypeUtils.getExtension(file);
        if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension)) {
            if (allowedExtension == MimeTypeUtils.IMAGE_EXTENSION) {
                throw new InvalidExtensionException.InvalidImageExtensionException(allowedExtension, extension, fileName);
            } else if (allowedExtension == MimeTypeUtils.FLASH_EXTENSION) {
                throw new InvalidExtensionException.InvalidFlashExtensionException(allowedExtension, extension, fileName);
            } else if (allowedExtension == MimeTypeUtils.MEDIA_EXTENSION) {
                throw new InvalidExtensionException.InvalidMediaExtensionException(allowedExtension, extension, fileName);
            } else if (allowedExtension == MimeTypeUtils.VIDEO_EXTENSION) {
                throw new InvalidExtensionException.InvalidVideoExtensionException(allowedExtension, extension, fileName);
            } else {
                throw new InvalidExtensionException(allowedExtension, extension, fileName);
            }
        }
    }

    /**
     * 判断文件后缀是否在允许范围内。
     *
     * @param extension        文件后缀
     * @param allowedExtension 允许上传的文件后缀
     * @return 是否允许上传
     */
    protected boolean isAllowedExtension(String extension, String[] allowedExtension) {
        for (String str : allowedExtension) {
            if (str.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取本地保存文件对象。
     *
     * @param uploadDir 本地保存根目录
     * @param fileName  文件存储名称
     * @return 本地保存文件对象
     * @throws IOException 创建父级目录失败时抛出
     */
    protected File getAbsoluteFile(String uploadDir, String fileName) throws IOException {
        File desc = new File(uploadDir + File.separator + fileName);
        if (!desc.exists() && !desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        return desc.isAbsolute() ? desc : desc.getAbsoluteFile();
    }

    /**
     * 获取文件相对访问路径。
     *
     * @param fileName 文件存储名称
     * @return 文件相对访问路径
     */
    protected String getPathFileName(String fileName) {
        return "/" + fileName;
    }

    /**
     * 创建文件存储结果信息。
     *
     * @param fileKey 文件存储唯一标识
     * @param file    表单文件对象
     * @param url     文件访问地址
     * @return 文件存储结果信息
     */
    protected FileInfo buildFileInfo(String fileKey, MultipartFile file, String url) {
        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileKey(fileKey);
        fileInfo.setOriginalName(file.getOriginalFilename());
        fileInfo.setContentType(file.getContentType());
        fileInfo.setFileSize(file.getSize());
        fileInfo.setStorageType(getStorageType().getCode());
        fileInfo.setUrl(url);
        return fileInfo;
    }

    /**
     * 拼接文件访问地址。
     *
     * @param domain  文件访问域名
     * @param prefix  文件访问前缀
     * @param fileKey 文件存储唯一标识
     * @return 文件访问地址
     */
    protected String joinUrl(String domain, String prefix, String fileKey) {
        String left = defaultString(domain) + defaultString(prefix);
        return trimTrailingSlash(left) + "/" + trimLeadingSlash(fileKey);
    }

    /**
     * 根据文件业务存储目录规范化文件标识。
     *
     * @param fileKey     文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @return 规范化后的文件存储唯一标识
     */
    protected String normalizeFileKey(String fileKey, FileStorageEnum fileStorage) {
        String relativePath = trimLeadingSlash(fileStorage.getRelativePath());
        if (fileKey.startsWith(relativePath + "/") || fileKey.startsWith(relativePath + "\\")) {
            return fileKey;
        }
        return relativePath + "/" + fileKey;
    }

    /**
     * 截取指定分隔符之后的字符串。
     *
     * @param value     原始字符串
     * @param separator 分隔符
     * @return 分隔符之后的字符串
     */
    protected String substringAfter(String value, String separator) {
        if (!hasText(value) || !hasText(separator)) {
            return "";
        }
        int index = value.indexOf(separator);
        return index < 0 ? "" : value.substring(index + separator.length());
    }

    /**
     * 判断字符串是否存在有效文本。
     *
     * @param value 待判断字符串
     * @return 是否存在有效文本
     */
    protected boolean hasText(String value) {
        return StringUtils.isNotEmpty(value) && !value.trim().isEmpty();
    }

    /**
     * 获取非空字符串。
     *
     * @param value 原始字符串
     * @return 非空字符串
     */
    protected String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 移除路径左侧斜杠。
     *
     * @param value 路径字符串
     * @return 移除左侧斜杠后的路径
     */
    protected String trimLeadingSlash(String value) {
        if (value == null) {
            return "";
        }
        while (value.startsWith("/") || value.startsWith("\\")) {
            value = value.substring(1);
        }
        return value;
    }

    /**
     * 移除路径右侧斜杠。
     *
     * @param value 路径字符串
     * @return 移除右侧斜杠后的路径
     */
    protected String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        while (value.endsWith("/") || value.endsWith("\\")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    /**
     * 清理文件存储相对路径。
     *
     * @param path 文件存储相对路径
     * @return 清理后的文件存储相对路径
     */
    protected String trimPath(String path) {
        if (path == null) {
            return "";
        }
        while (path.startsWith("/") || path.startsWith("\\")) {
            path = path.substring(1);
        }
        while (path.endsWith("/") || path.endsWith("\\")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }
}
