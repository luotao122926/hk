package com.hk.algorithm.component.ap;

import com.hk.algorithm.component.AlgorithmFileHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.file.client.PathMultipartFile;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.utils.FileUploadUtils;
import com.hk.common.file.utils.FileArchiveUtils;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * AP业务算法文件处理器，负责文件上传、下载、归档和本地清理。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
@Component
public class ApAlgorithmFileHandler implements AlgorithmFileHandler {

    /**
     * AP算法输入文件目录名称。
     */
    private static final String INPUT_DIRECTORY = "input";

    /**
     * AP算法输出文件目录名称。
     */
    private static final String OUTPUT_DIRECTORY = "output";

    /**
     * AP算法状态文件名称。
     */
    private static final String STATUS_FILE = "status.json";

    /**
     * AP算法运行日志文件名称。
     */
    private static final String LOG_FILE = "run.log";

    /**
     * AP算法文件传输临时目录名称。
     */
    private static final String TRANSFER_DIRECTORY = ".transfer";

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
    private final AlgorithmExecutionProperties properties;

    /**
     * 创建 AP 业务算法文件处理器。
     *
     * @param properties       算法执行配置
     */
    public ApAlgorithmFileHandler(AlgorithmExecutionProperties properties) {
        this.properties = properties;
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return AP 业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    /**
     * 获取AP算法执行对应的本地工作目录。
     *
     * @param execution 算法执行日志
     * @return 本地工作目录
     */
    @Override
    public Path resolveWorkDirectory(AlgorithmExecutionLog execution) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path workDirectory = scriptRoot.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!workDirectory.startsWith(scriptRoot)) {
            throw new ServiceException("AP算法执行目录超出受控根目录");
        }
        return workDirectory;
    }

    /**
     * 获取AP算法输入文件目录。
     *
     * @param execution 算法执行日志
     * @return 输入文件目录
     */
    @Override
    public Path resolveInputDirectory(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(INPUT_DIRECTORY);
    }

    /**
     * 获取AP算法输出文件目录。
     *
     * @param execution 算法执行日志
     * @return 输出文件目录
     */
    @Override
    public Path resolveOutputDirectory(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(OUTPUT_DIRECTORY);
    }

    /**
     * 获取AP算法状态文件路径。
     *
     * @param execution 算法执行日志
     * @return 状态文件路径
     */
    @Override
    public Path resolveStatusPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(STATUS_FILE);
    }

    /**
     * 获取AP算法运行日志文件路径。
     *
     * @param execution 算法执行日志
     * @return 运行日志文件路径
     */
    @Override
    public Path resolveLogPath(AlgorithmExecutionLog execution) {
        return resolveWorkDirectory(execution).resolve(LOG_FILE);
    }

    /**
     * 获取AP算法文件传输临时目录。
     *
     * @param execution 算法执行日志
     * @return 文件传输临时目录
     */
    @Override
    public Path resolveTransferDirectory(AlgorithmExecutionLog execution) {
        Path scriptRoot = properties.getScriptRoot().toAbsolutePath().normalize();
        Path transferRoot = scriptRoot.resolve(TRANSFER_DIRECTORY).normalize();
        Path transferDirectory = transferRoot.resolve(String.valueOf(execution.getExecutionId())).normalize();
        if (!transferDirectory.startsWith(transferRoot)) {
            throw new ServiceException("AP算法文件传输目录超出受控根目录");
        }
        return transferDirectory;
    }

    /**
     * 上传当前场景对应的 AP 算法归档。
     *
     * @param context 算法文件上下文
     * @throws Exception 归档生成或上传失败时抛出
     */
    @Override
    public String upload(AlgorithmDataContext<?> context) throws Exception {
        String archiveName = archiveName(context.getScene());
        Path source = context.getScene() == AlgorithmFileScene.INPUT
                ? resolveInputDirectory(context.getExecution())
                : resolveWorkDirectory(context.getExecution());
        Path archive = resolveLocalArchive(context.getExecution(), archiveName);
        FileArchiveUtils.createZip(source, archive);
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFile(new PathMultipartFile(archive, ZIP_CONTENT_TYPE));
        request.setOriginalName(archiveName);
        request.setContentType(ZIP_CONTENT_TYPE);
        request.setFileSize(Files.size(archive));
        request.setBusinessType(context.getExecution().getBusinessType());
        request.setFileStorage(algorithmStorage());
        request.setStorageType(storageType(context.getExecution()));
        setTargetFileKey(request, relativeKey(context.getExecution(), archiveName));
        FileInfo fileInfo = FileUploadUtils.upload(request);
        if (fileInfo == null || fileInfo.getFileKey() == null || fileInfo.getFileKey().isBlank()) {
            throw new ServiceException("文件服务未返回算法归档文件标识: " + archiveName);
        }
        return fileInfo.getFileKey();
    }

    /**
     * 下载并展开当前场景对应的 AP 算法归档。
     *
     * @param context 算法文件上下文
     * @throws Exception 归档下载或解压失败时抛出
     */
    @Override
    public void download(AlgorithmDataContext<?> context) throws Exception {
        String archiveName = archiveName(context.getScene());
        FileDownloadResult result = FileUploadUtils.download(
                downloadRequest(context.getExecution(), archiveName));
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法归档流: " + archiveName);
        }
        AlgorithmExecutionLog execution = context.getExecution();
        Path archive = resolveLocalArchive(execution, archiveName);
        Files.createDirectories(archive.getParent());
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, archive, StandardCopyOption.REPLACE_EXISTING);
        }
        Path target = context.getScene() == AlgorithmFileScene.INPUT
                ? resolveInputDirectory(execution)
                : resolveWorkDirectory(execution);
        FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
        FileArchiveUtils.extractZip(archive, target);
        FileArchiveUtils.deleteDirectory(resolveTransferDirectory(execution));
    }

    /**
     * 清理已完成归档的 AP 算法临时文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 临时文件清理失败时抛出
     */
    @Override
    public void cleanup(AlgorithmDataContext<?> context) throws Exception {
        AlgorithmExecutionLog execution = context.getExecution();
        FileArchiveUtils.deleteDirectory(resolveWorkDirectory(execution));
        FileArchiveUtils.deleteDirectory(resolveTransferDirectory(execution));
        if (context.getScene() == AlgorithmFileScene.HANDOFF) {
            FileUploadUtils.delete(fullKey(context.getExecution(), INPUT_ARCHIVE),
                    storageType(context.getExecution()));
            FileUploadUtils.delete(fullKey(context.getExecution(), HANDOFF_ARCHIVE),
                    storageType(context.getExecution()));
        }
    }

    /**
     * 获取文件场景对应的固定归档名称。
     *
     * @param scene 文件场景
     * @return 固定归档名称
     */
    private String archiveName(AlgorithmFileScene scene) {
        return switch (scene) {
            case INPUT -> INPUT_ARCHIVE;
            case HANDOFF -> HANDOFF_ARCHIVE;
            case FINAL_ARCHIVE -> FINAL_ARCHIVE;
        };
    }

    /**
     * 创建文件下载请求。
     *
     * @param execution   算法执行日志
     * @param archiveName 归档名称
     * @return 文件下载请求
     */
    private FileDownloadRequest downloadRequest(AlgorithmExecutionLog execution, String archiveName) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(relativeKey(execution, archiveName));
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(algorithmStorage());
        request.setStorageType(storageType(execution));
        return request;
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
     * 获取当前 hk-common-file 版本提供的算法业务目录。
     *
     * @return 算法业务文件目录
     */
    private FileStorageEnum algorithmStorage() {
        try {
            return FileStorageEnum.valueOf("ALGORITHM");
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("当前 hk-common-file 版本未提供 ALGORITHM 文件目录");
        }
    }

    /**
     * 获取当前算法执行配置指定的文件存储类型。
     *
     * @param execution 算法执行日志
     * @return 文件存储类型
     */
    private FileStorageType storageType(AlgorithmExecutionLog execution) {
        return execution.getFileStorageType();
    }

    /**
     * 设置固定目标文件标识。
     *
     * @param request 文件上传请求
     * @param fileKey 固定目标文件标识
     */
    private void setTargetFileKey(FileUploadRequest request, String fileKey) {
        request.setTargetFileKey(fileKey);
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
