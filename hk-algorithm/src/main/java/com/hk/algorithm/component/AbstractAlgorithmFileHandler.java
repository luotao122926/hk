package com.hk.algorithm.component;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.PathMultipartFile;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileArchiveUtils;
import com.hk.common.file.utils.FileUploadUtils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 算法文件生命周期公共实现模板，固化归档打包上传、下载解压和临时文件清理流程。
 * 文件路径解析等业务差异化方法由具体子类实现，归档命名等差异点可覆盖对应模板方法。
 *
 * @author hk
 * @date 2026-08-14 14:00:00
 */
public abstract class AbstractAlgorithmFileHandler extends AbstractAlgorithmHandler
        implements AlgorithmFileHandler {

    /**
     * ZIP 文件内容类型。
     */
    private static final String ZIP_CONTENT_TYPE = "application/zip";

    /**
     * 输入归档名称。
     */
    private static final String INPUT_ARCHIVE = "input.zip";

    /**
     * 执行交接归档名称。
     */
    private static final String HANDOFF_ARCHIVE = "handoff.zip";

    /**
     * 最终下载归档名称。
     */
    private static final String FINAL_ARCHIVE = "execution.zip";

    /**
     * 算法执行配置。
     */
    protected final AlgorithmExecutionProperties properties;

    /**
     * 创建算法文件生命周期公共处理器。
     *
     * @param businessType 算法业务类型
     * @param properties   算法执行配置
     */
    protected AbstractAlgorithmFileHandler(AlgorithmBusinessType businessType,
                                           AlgorithmExecutionProperties properties) {
        super(businessType);
        this.properties = properties;
    }

    /**
     * 上传当前场景对应的算法归档。
     *
     * @param context 算法文件上下文
     * @return 上传后的文件存储标识
     * @throws Exception 归档生成或上传失败时抛出
     */
    @Override
    public String upload(AlgorithmDataContext<?> context) throws Exception {
        AlgorithmFileScene scene = requireFileScene(context);
        AlgorithmExecutionLog execution = context.getExecution();
        String archiveName = archiveName(scene);
        Path source = scene == AlgorithmFileScene.INPUT
                ? resolveInputDirectory(execution)
                : resolveWorkDirectory(execution);
        Path archive = resolveLocalArchive(execution, archiveName);
        FileArchiveUtils.createZip(source, archive);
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
    }

    /**
     * 下载并展开当前场景对应的算法归档。
     *
     * @param context 算法文件上下文
     * @throws Exception 归档下载或解压失败时抛出
     */
    @Override
    public void download(AlgorithmDataContext<?> context) throws Exception {
        AlgorithmFileScene scene = requireFileScene(context);
        AlgorithmExecutionLog execution = context.getExecution();
        String archiveName = archiveName(scene);
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(relativeKey(execution, archiveName));
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(FileStorageEnum.ALGORITHM);
        request.setStorageType(execution.getFileStorageType());
        FileDownloadResult result = FileUploadUtils.download(request);
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法归档流: " + archiveName);
        }
        Path archive = resolveLocalArchive(execution, archiveName);
        Files.createDirectories(archive.getParent());
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, archive, StandardCopyOption.REPLACE_EXISTING);
        }
        Path target = scene == AlgorithmFileScene.INPUT
                ? resolveInputDirectory(execution)
                : resolveWorkDirectory(execution);
        FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
        FileArchiveUtils.extractZip(archive, target);
        FileArchiveUtils.deleteDirectory(resolveTransferDirectory(execution));
    }

    /**
     * 清理已完成归档的算法临时文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 临时文件清理失败时抛出
     */
    @Override
    public void cleanup(AlgorithmDataContext<?> context) throws Exception {
        AlgorithmFileScene scene = requireFileScene(context);
        AlgorithmExecutionLog execution = context.getExecution();
        FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
        FileArchiveUtils.deleteDirectory(resolveTransferDirectory(execution));
        if (scene == AlgorithmFileScene.HANDOFF) {
            FileUploadUtils.delete(fullKey(execution, INPUT_ARCHIVE), execution.getFileStorageType());
            FileUploadUtils.delete(fullKey(execution, HANDOFF_ARCHIVE), execution.getFileStorageType());
        }
    }

    /**
     * 获取文件场景对应的归档名称，业务可按自身归档格式覆盖。
     *
     * @param scene 文件场景
     * @return 归档名称
     */
    protected String archiveName(AlgorithmFileScene scene) {
        return switch (scene) {
            case INPUT -> INPUT_ARCHIVE;
            case HANDOFF -> HANDOFF_ARCHIVE;
            case FINAL_ARCHIVE -> FINAL_ARCHIVE;
        };
    }

    /**
     * 生成业务归档的相对文件标识。
     *
     * @param execution   算法执行日志
     * @param archiveName 归档名称
     * @return 相对文件标识
     */
    private String relativeKey(AlgorithmExecutionLog execution, String archiveName) {
        return execution.getBusinessType() + "/" + execution.getExecutionId() + "/" + archiveName;
    }

    /**
     * 生成包含算法业务目录的完整文件标识。
     *
     * @param execution   算法执行日志
     * @param archiveName 归档名称
     * @return 完整文件标识
     */
    private String fullKey(AlgorithmExecutionLog execution, String archiveName) {
        return "algorithm/" + relativeKey(execution, archiveName);
    }

    /**
     * 获取本地文件传输归档路径。
     *
     * @param execution   算法执行日志
     * @param archiveName 归档名称
     * @return 本地归档路径
     */
    private Path resolveLocalArchive(AlgorithmExecutionLog execution, String archiveName) {
        return resolveTransferDirectory(execution).resolve(archiveName);
    }
}
