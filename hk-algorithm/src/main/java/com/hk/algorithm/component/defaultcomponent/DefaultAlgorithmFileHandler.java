package com.hk.algorithm.component.defaultcomponent;

import com.hk.algorithm.component.AlgorithmFileHandler;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.DefaultAlgorithmInput;
import com.hk.algorithm.service.AlgorithmZipService;
import com.hk.algorithm.strategy.defaultstrategy.DefaultAlgorithmBusinessResultHandler;
import com.hk.algorithm.strategy.defaultstrategy.DefaultAlgorithmDataAssembler;
import com.hk.algorithm.strategy.defaultstrategy.JsonAlgorithmInputFileGenerator;
import com.hk.algorithm.strategy.defaultstrategy.JsonAlgorithmOutputParser;
import com.hk.algorithm.support.AlgorithmExecutionPathResolver;
import com.hk.algorithm.support.PathMultipartFile;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.core.FileService;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/**
 * AP 业务算法文件处理器，封装输入、输出和归档文件的完整生命周期。
 *
 * @author hk
 * @date 2026-07-29 12:10:00
 */
@Component
public class DefaultAlgorithmFileHandler implements AlgorithmFileHandler {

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
     * 算法输入数据组装器。
     */
    private final DefaultAlgorithmDataAssembler dataAssembler;

    /**
     * 算法输入文件生成器。
     */
    private final JsonAlgorithmInputFileGenerator inputFileGenerator;

    /**
     * 算法输出文件解析器。
     */
    private final JsonAlgorithmOutputParser outputParser;

    /**
     * 算法业务结果处理器。
     */
    private final DefaultAlgorithmBusinessResultHandler resultHandler;

    /**
     * 算法执行路径解析器。
     */
    private final AlgorithmExecutionPathResolver pathResolver;

    /**
     * 算法目录压缩服务。
     */
    private final AlgorithmZipService zipService;

    /**
     * 文件公共服务。
     */
    private final FileService fileService;

    /**
     * 创建 AP 业务算法文件处理器。
     *
     * @param dataAssembler 算法输入数据组装器
     * @param inputFileGenerator 算法输入文件生成器
     * @param outputParser 算法输出文件解析器
     * @param resultHandler 算法业务结果处理器
     * @param pathResolver 算法执行路径解析器
     * @param zipService 算法目录压缩服务
     * @param fileService 文件公共服务
     */
    public DefaultAlgorithmFileHandler(DefaultAlgorithmDataAssembler dataAssembler,
                                       JsonAlgorithmInputFileGenerator inputFileGenerator,
                                       JsonAlgorithmOutputParser outputParser,
                                       DefaultAlgorithmBusinessResultHandler resultHandler,
                                       AlgorithmExecutionPathResolver pathResolver,
                                       AlgorithmZipService zipService,
                                       FileService fileService) {
        this.dataAssembler = dataAssembler;
        this.inputFileGenerator = inputFileGenerator;
        this.outputParser = outputParser;
        this.resultHandler = resultHandler;
        this.pathResolver = pathResolver;
        this.zipService = zipService;
        this.fileService = fileService;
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
     * 组装并生成 AP 算法输入文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 输入数据组装失败时抛出
     */
    @Override
    public void prepareInput(AlgorithmFileContext context) throws Exception {
        AlgorithmExecutionLog execution = context.getExecution();
        if (context.getBusinessData() == null || context.getBusinessData().isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        DefaultAlgorithmInput input = dataAssembler.assemble(
                new AlgorithmAssemblyContext<>(execution, context.getBusinessData()));
        input.setExecutionId(execution.getExecutionId());
        input.setAlgorithmCode(execution.getAlgorithmCode());
        input.setBusinessType(execution.getBusinessType());
        inputFileGenerator.generate(execution, input,
                pathResolver.resolveInputDirectory(execution.getExecutionId()));
    }

    /**
     * 上传当前场景对应的 AP 算法归档。
     *
     * @param context 算法文件上下文
     * @throws Exception 归档生成或上传失败时抛出
     */
    @Override
    public void upload(AlgorithmFileContext context) throws Exception {
        String archiveName = archiveName(context.getScene());
        Path source = context.getScene() == AlgorithmFileScene.INPUT
                ? pathResolver.resolveInputDirectory(context.getExecution().getExecutionId())
                : pathResolver.resolveWorkDirectory(context.getExecution().getExecutionId());
        Path archive = resolveLocalArchive(context.getExecution().getExecutionId(), archiveName);
        zipService.createArchive(source, archive);
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFile(new PathMultipartFile(archive, ZIP_CONTENT_TYPE));
        request.setOriginalName(archiveName);
        request.setContentType(ZIP_CONTENT_TYPE);
        request.setFileSize(Files.size(archive));
        request.setBusinessType(context.getExecution().getBusinessType());
        request.setFileStorage(algorithmStorage());
        setTargetFileKey(request, relativeKey(context.getExecution(), archiveName));
        fileService.upload(request);
    }

    /**
     * 下载并展开当前场景对应的 AP 算法归档。
     *
     * @param context 算法文件上下文
     * @throws Exception 归档下载或解压失败时抛出
     */
    @Override
    public void download(AlgorithmFileContext context) throws Exception {
        String archiveName = archiveName(context.getScene());
        FileDownloadResult result = fileService.download(downloadRequest(context.getExecution(), archiveName));
        if (result == null || result.getInputStream() == null) {
            throw new ServiceException("文件服务未返回可读取的算法归档流: " + archiveName);
        }
        Long executionId = context.getExecution().getExecutionId();
        Path archive = resolveLocalArchive(executionId, archiveName);
        Files.createDirectories(archive.getParent());
        try (InputStream inputStream = result.getInputStream()) {
            Files.copy(inputStream, archive, StandardCopyOption.REPLACE_EXISTING);
        }
        Path target = context.getScene() == AlgorithmFileScene.INPUT
                ? pathResolver.resolveInputDirectory(executionId)
                : pathResolver.resolveWorkDirectory(executionId);
        zipService.deleteDirectory(pathResolver.resolveWorkDirectory(executionId));
        zipService.extractArchive(archive, target);
        zipService.deleteDirectory(pathResolver.resolveTransferDirectory(executionId));
    }

    /**
     * 解析 AP 算法输出并执行对应业务处理。
     *
     * @param context 算法文件上下文
     * @return 算法输出业务处理结果
     * @throws Exception 输出读取或业务处理失败时抛出
     */
    @Override
    public AlgorithmParseResult processOutput(AlgorithmFileContext context) throws Exception {
        Path outputDirectory = pathResolver.resolveOutputDirectory(context.getExecution().getExecutionId());
        if (!hasFiles(outputDirectory)) {
            return new AlgorithmParseResult(true, "算法执行未产生输出文件，无需业务解析");
        }
        return resultHandler.handle(context.getExecution(), context.getResultCode(),
                outputParser.parse(context.getExecution(), outputDirectory));
    }

    /**
     * 打开 AP 算法最终下载归档。
     *
     * @param context 算法文件上下文
     * @return 文件下载结果
     */
    @Override
    public FileDownloadResult openArchive(AlgorithmFileContext context) {
        return fileService.download(downloadRequest(context.getExecution(), FINAL_ARCHIVE));
    }

    /**
     * 清理已完成归档的 AP 算法临时文件。
     *
     * @param context 算法文件上下文
     * @throws Exception 临时文件清理失败时抛出
     */
    @Override
    public void cleanup(AlgorithmFileContext context) throws Exception {
        Long executionId = context.getExecution().getExecutionId();
        zipService.deleteDirectory(pathResolver.resolveWorkDirectory(executionId));
        zipService.deleteDirectory(pathResolver.resolveTransferDirectory(executionId));
        if (context.getScene() == AlgorithmFileScene.HANDOFF) {
            fileService.delete(fullKey(context.getExecution(), INPUT_ARCHIVE));
            fileService.delete(fullKey(context.getExecution(), HANDOFF_ARCHIVE));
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
     * @param execution 算法执行日志
     * @param archiveName 归档名称
     * @return 文件下载请求
     */
    private FileDownloadRequest downloadRequest(AlgorithmExecutionLog execution, String archiveName) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(relativeKey(execution, archiveName));
        request.setBusinessType(execution.getBusinessType());
        request.setFileStorage(algorithmStorage());
        return request;
    }

    /**
     * 生成业务归档的相对文件标识。
     *
     * @param execution 算法执行日志
     * @param archiveName 归档名称
     * @return 相对文件标识
     */
    private String relativeKey(AlgorithmExecutionLog execution, String archiveName) {
        return execution.getBusinessType() + "/" + execution.getExecutionId() + "/" + archiveName;
    }

    /**
     * 生成包含算法业务目录的完整文件标识。
     *
     * @param execution 算法执行日志
     * @param archiveName 归档名称
     * @return 完整文件标识
     */
    private String fullKey(AlgorithmExecutionLog execution, String archiveName) {
        return "algorithm/" + relativeKey(execution, archiveName);
    }

    /**
     * 获取当前 hk-file 版本提供的算法业务目录。
     *
     * @return 算法业务文件目录
     */
    private FileStorageEnum algorithmStorage() {
        try {
            return FileStorageEnum.valueOf("ALGORITHM");
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("当前 hk-file 版本未提供 ALGORITHM 文件目录");
        }
    }

    /**
     * 设置固定目标文件标识，并在 hk-file 版本不兼容时明确失败。
     *
     * @param request 文件上传请求
     * @param fileKey 固定目标文件标识
     */
    private void setTargetFileKey(FileUploadRequest request, String fileKey) {
        try {
            request.getClass().getMethod("setTargetFileKey", String.class).invoke(request, fileKey);
        } catch (ReflectiveOperationException exception) {
            throw new ServiceException("当前 hk-file 版本不支持固定目标文件标识");
        }
    }

    /**
     * 获取本地文件传输归档路径。
     *
     * @param executionId 执行日志主键
     * @param archiveName 归档名称
     * @return 本地归档路径
     */
    private Path resolveLocalArchive(Long executionId, String archiveName) {
        return pathResolver.resolveTransferDirectory(executionId).resolve(archiveName);
    }

    /**
     * 判断目录中是否包含普通文件。
     *
     * @param directory 待检查目录
     * @return 是否包含普通文件
     * @throws Exception 目录遍历失败时抛出
     */
    private boolean hasFiles(Path directory) throws Exception {
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.anyMatch(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS));
        }
    }
}
