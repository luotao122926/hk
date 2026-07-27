package com.hk.common.file.utils;

import com.hk.common.core.exception.file.FileException;
import com.hk.common.core.exception.file.FileNameLengthLimitExceededException;
import com.hk.common.core.exception.file.FileSizeLimitExceededException;
import com.hk.common.core.exception.file.InvalidExtensionException;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileTypeUtils;
import com.hk.common.core.utils.file.MimeTypeUtils;
import com.hk.common.core.utils.uuid.Seq;
import com.hk.common.file.enums.FileStorageEnum;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * 文件上传工具类。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public final class FileUploadUtils {
    /**
     * 默认允许上传的最大文件大小。
     */
    public static final long DEFAULT_MAX_SIZE = 50 * 1024 * 1024L;

    /**
     * 默认允许上传的最大文件名长度。
     */
    public static final int DEFAULT_FILE_NAME_LENGTH = 100;

    private FileUploadUtils() {
    }

    /**
     * 上传文件到本地目录。
     *
     * @param baseDir 本地保存根目录
     * @param file 上传文件
     * @return 文件相对路径
     * @throws IOException 文件写入失败时抛出
     */
    public static String upload(String baseDir, MultipartFile file) throws IOException {
        return upload(baseDir, file, FileStorageEnum.COMMON);
    }

    /**
     * 上传文件到本地目录。
     *
     * @param baseDir 本地保存根目录
     * @param file 上传文件
     * @param fileStorage 文件业务存储目录
     * @return 文件相对路径
     * @throws IOException 文件写入失败时抛出
     */
    public static String upload(String baseDir, MultipartFile file, FileStorageEnum fileStorage) throws IOException {
        try {
            return upload(baseDir, file, fileStorage, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
        } catch (FileException fe) {
            throw new IOException(fe.getDefaultMessage(), fe);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    /**
     * 上传文件到本地目录并限制文件后缀。
     *
     * @param baseDir 本地保存根目录
     * @param file 上传文件
     * @param allowedExtension 允许上传的文件后缀
     * @return 文件相对路径
     * @throws FileSizeLimitExceededException 文件大小超过限制时抛出
     * @throws IOException 文件写入失败时抛出
     * @throws FileNameLengthLimitExceededException 文件名称超过限制时抛出
     * @throws InvalidExtensionException 文件后缀不合法时抛出
     */
    public static String upload(String baseDir, MultipartFile file, String[] allowedExtension)
            throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException,
            InvalidExtensionException {
        return upload(baseDir, file, FileStorageEnum.COMMON, allowedExtension);
    }

    /**
     * 上传文件到本地目录并限制文件后缀。
     *
     * @param baseDir 本地保存根目录
     * @param file 上传文件
     * @param fileStorage 文件业务存储目录
     * @param allowedExtension 允许上传的文件后缀
     * @return 文件相对路径
     * @throws FileSizeLimitExceededException 文件大小超过限制时抛出
     * @throws IOException 文件写入失败时抛出
     * @throws FileNameLengthLimitExceededException 文件名称超过限制时抛出
     * @throws InvalidExtensionException 文件后缀不合法时抛出
     */
    public static String upload(String baseDir, MultipartFile file, FileStorageEnum fileStorage, String[] allowedExtension)
            throws FileSizeLimitExceededException, IOException, FileNameLengthLimitExceededException,
            InvalidExtensionException {
        int fileNameLength = Objects.requireNonNull(file.getOriginalFilename()).length();
        if (fileNameLength > DEFAULT_FILE_NAME_LENGTH) {
            throw new FileNameLengthLimitExceededException(DEFAULT_FILE_NAME_LENGTH);
        }
        assertAllowed(file, allowedExtension);
        String fileName = extractFilename(file, fileStorage);
        String absPath = getAbsoluteFile(baseDir, fileName).getAbsolutePath();
        file.transferTo(Paths.get(absPath));
        return getPathFileName(fileName);
    }

    /**
     * 生成上传文件存储名称。
     *
     * @param file 上传文件
     * @return 文件存储名称
     */
    public static String extractFilename(MultipartFile file) {
        return extractFilename(file, FileStorageEnum.COMMON);
    }

    /**
     * 生成上传文件存储名称。
     *
     * @param file 上传文件
     * @param fileStorage 文件业务存储目录
     * @return 文件存储名称
     */
    public static String extractFilename(MultipartFile file, FileStorageEnum fileStorage) {
        FileStorageEnum storage = fileStorage == null ? FileStorageEnum.COMMON : fileStorage;
        return StringUtils.format("{}/{}/{}_{}.{}", trimPath(storage.getRelativePath()), DateUtils.datePath(),
                FilenameUtils.getBaseName(file.getOriginalFilename()),
                Seq.getId(Seq.uploadSeqType),
                FileTypeUtils.getExtension(file));
    }

    /**
     * 校验上传文件是否满足大小和后缀限制。
     *
     * @param file 上传文件
     * @param allowedExtension 允许上传的文件后缀
     * @throws FileSizeLimitExceededException 文件大小超过限制时抛出
     * @throws InvalidExtensionException 文件后缀不合法时抛出
     */
    public static void assertAllowed(MultipartFile file, String[] allowedExtension)
            throws FileSizeLimitExceededException, InvalidExtensionException {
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
     * @param extension 文件后缀
     * @param allowedExtension 允许上传的文件后缀
     * @return 是否允许上传
     */
    public static boolean isAllowedExtension(String extension, String[] allowedExtension) {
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
     * @param fileName 文件存储名称
     * @return 本地保存文件对象
     * @throws IOException 创建父级目录失败时抛出
     */
    private static File getAbsoluteFile(String uploadDir, String fileName) throws IOException {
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
    private static String getPathFileName(String fileName) {
        return "/" + fileName;
    }

    /**
     * 清理文件存储相对路径。
     *
     * @param path 文件存储相对路径
     * @return 清理后的文件存储相对路径
     */
    private static String trimPath(String path) {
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
