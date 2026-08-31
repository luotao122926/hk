package com.hk.algorithm.component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileUploadUtils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 文件算法输入公共处理模板，统一完成文件标识校验、下载和临时文件清理。
 *
 * @author hk
 * @date 2026-08-28 10:00:00
 */
public abstract class AbstractFileDataHandler extends AbstractAlgorithmHandler
        implements AlgorithmDataHandler<String> {

    /**
     * 文件标识输入类型引用。
     */
    private static final TypeReference<String> FILE_KEY_TYPE = new TypeReference<>() {
    };

    /**
     * 文件输入统一存储目录前缀。
     */
    private static final String FILE_KEY_PREFIX = "algorithm/staging/";

    private final AlgorithmFileHandler fileHandler;

    /**
     * 创建文件算法输入公共处理器。
     *
     * @param businessType 算法业务类型
     * @param fileHandler  算法文件生命周期处理器
     */
    protected AbstractFileDataHandler(AlgorithmBusinessType businessType,
                                      AlgorithmFileHandler fileHandler) {
        super(businessType);
        this.fileHandler = fileHandler;
    }

    /**
     * 固定返回文件输入类型。
     *
     * @return 文件输入类型
     */
    @Override
    public final AlgorithmInputType getInputType() {
        return AlgorithmInputType.FILE;
    }

    /**
     * 获取文件标识字符串的反序列化类型。
     *
     * @return 文件标识字符串类型引用
     */
    @Override
    public final TypeReference<String> getRequestType() {
        return FILE_KEY_TYPE;
    }

    /**
     * 下载受控文件并交由具体业务处理。
     *
     * @param context 文件输入组装上下文
     * @throws Exception 文件下载或业务输入处理失败时抛出
     */
    @Override
    public final void prepareInput(AlgorithmDataContext<String> context) throws Exception {
        String fileKey = normalizeFileKey(requireBusinessData(context));
        AlgorithmExecutionLog execution = context.getExecution();
        Path transferDirectory = fileHandler.resolveTransferDirectory(execution)
                .toAbsolutePath().normalize();
        Files.createDirectories(transferDirectory);
        Path localFile = transferDirectory.resolve(resolveFileName(fileKey)).normalize();
        if (!localFile.startsWith(transferDirectory)) {
            throw new ServiceException("算法输入文件路径超出受控目录");
        }
        FileDownloadResult result = FileUploadUtils.download(
                fileKey, FileStorageEnum.ALGORITHM,
                execution.getFileStorageType());
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法输入文件: " + fileKey);
        }
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, localFile, StandardCopyOption.REPLACE_EXISTING);
        }
        prepareFileInput(execution, localFile, fileHandler.resolveInputDirectory(execution));
    }

    /**
     * 将已下载文件转换为具体业务算法需要的输入文件。
     *
     * @param execution      当前算法执行日志
     * @param localFile      已下载的本地暂存文件
     * @param inputDirectory 算法标准输入目录
     * @throws Exception 文件复制、解压或业务转换失败时抛出
     */
    protected abstract void prepareFileInput(AlgorithmExecutionLog execution,
                                             Path localFile,
                                             Path inputDirectory) throws Exception;

    /**
     * 校验并规范化文件存储标识。
     *
     * @param fileKey 原始文件存储标识
     * @return 规范化后的文件存储标识
     */
    private String normalizeFileKey(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) {
            throw new ServiceException("算法输入文件标识不能为空");
        }
        String normalized = fileKey.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.startsWith(FILE_KEY_PREFIX)
                || normalized.contains("../") || normalized.contains(":")) {
            throw new ServiceException("算法输入文件标识不合法: " + fileKey);
        }
        return normalized;
    }

    /**
     * 从文件存储标识中提取安全文件名。
     *
     * @param fileKey 文件存储标识
     * @return 安全文件名
     */
    private String resolveFileName(String fileKey) {
        String fileName = fileKey.substring(fileKey.lastIndexOf('/') + 1);
        if (fileName.isBlank() || ".".equals(fileName) || "..".equals(fileName)) {
            throw new ServiceException("算法输入文件名称不合法: " + fileKey);
        }
        return fileName;
    }
}
