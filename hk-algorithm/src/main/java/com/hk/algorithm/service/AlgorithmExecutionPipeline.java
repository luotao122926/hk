package com.hk.algorithm.service;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.AlgorithmResultProcessingResult;
import com.hk.algorithm.domain.model.AlgorithmWorkspace;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;
import com.hk.algorithm.extension.AlgorithmBusinessExtensionRegistry;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 算法执行流水线，统一编排输入文件生成、文件传输、命令执行和结果解析。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmExecutionPipeline {

    private final IAlgorithmExecutionConfigService executionConfigService;
    private final AlgorithmBusinessExtensionRegistry extensionRegistry;
    private final AlgorithmWorkspaceManager workspaceManager;
    private final AlgorithmStorageService storageService;
    private final AlgorithmProcessExecutor processExecutor;

    /**
     * 创建算法执行流水线。
     *
     * @param executionConfigService 算法执行配置服务
     * @param extensionRegistry      算法业务扩展注册中心
     * @param workspaceManager       工作空间管理服务
     * @param storageService         算法文件存储服务
     * @param processExecutor        算法进程执行器
     */
    public AlgorithmExecutionPipeline(IAlgorithmExecutionConfigService executionConfigService,
                                      AlgorithmBusinessExtensionRegistry extensionRegistry,
                                      AlgorithmWorkspaceManager workspaceManager,
                                      AlgorithmStorageService storageService,
                                      AlgorithmProcessExecutor processExecutor) {
        this.executionConfigService = executionConfigService;
        this.extensionRegistry = extensionRegistry;
        this.workspaceManager = workspaceManager;
        this.storageService = storageService;
        this.processExecutor = processExecutor;
    }

    /**
     * 将提交参数生成算法输入文件并按配置上传到文件服务器。
     *
     * @param <T>       输入数据类型
     * @param execution 执行日志
     * @param payload   原始输入参数
     * @throws Exception 输入转换、归档或上传失败时抛出
     */
    public <T> void prepareInput(AlgorithmExecutionLog execution, T payload) throws Exception {
        AlgorithmExecutionContext<T> context = createContext(execution, payload);
        AlgorithmWorkspace workspace = context.getWorkspace();
        workspaceManager.reset(workspace);
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        List<Path> inputFiles = extension.prepareInput(context);
        if (!Boolean.FALSE.equals(context.getConfig().getUploadEnabled())) {
            storageService.uploadInput(context, inputFiles);
        }
    }

    /**
     * 下载输入文件、构建命令并启动算法进程。
     *
     * @param execution 执行日志
     * @throws Exception 输入下载、命令构建或进程启动失败时抛出
     */
    public void startExecution(AlgorithmExecutionLog execution) throws Exception {
        AlgorithmExecutionContext<Void> context = createContext(execution, null);
        Files.createDirectories(context.getWorkspace().inputDirectory());
        Files.createDirectories(context.getWorkspace().outputDirectory());
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        processExecutor.execute(context, extension.buildCommand(context));
    }

    /**
     * 解析本地执行结果，并按配置上传最终结果归档。
     *
     * @param execution  执行日志
     * @param resultCode 算法统一结果编码
     * @return 结果处理信息
     * @throws Exception 结果下载、解析或上传失败时抛出
     */
    public AlgorithmResultProcessingResult processResult(AlgorithmExecutionLog execution,
                                                         String resultCode) throws Exception {
        AlgorithmExecutionContext<Void> context = createContext(execution, null);
        AlgorithmExecutionConfig config = context.getConfig();
        Files.createDirectories(context.getWorkspace().outputDirectory());
        String archiveFileKey = Boolean.FALSE.equals(config.getUploadEnabled())
                ? null : storageService.uploadResult(context);
        AlgorithmParseResult parseResult = extensionRegistry.getRequired(execution).parseOutput(context);
        AlgorithmExecutionStatus status = parseResult.success()
                ? resolveStatus(resultCode) : AlgorithmExecutionStatus.ABNORMAL;
        return new AlgorithmResultProcessingResult(status, parseResult, archiveFileKey);
    }

    /**
     * 获取指定执行日志的工作空间。
     *
     * @param execution 执行日志
     * @return 算法工作空间
     */
    public AlgorithmWorkspace resolveWorkspace(AlgorithmExecutionLog execution) {
        return createContext(execution, null).getWorkspace();
    }

    /**
     * 创建算法执行上下文。
     *
     * @param execution 执行日志
     * @param payload   原始输入参数
     * @return 算法执行上下文
     */
    private <T> AlgorithmExecutionContext<T> createContext(AlgorithmExecutionLog execution, T payload) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        return AlgorithmExecutionContext.<T>builder()
                .execution(execution)
                .config(config)
                .inputType(AlgorithmInputType.fromCode(execution.getInputType()))
                .businessData(payload)
                .workspace(extension.resolveWorkspace(execution, config, workspaceManager))
                .build();
    }

    /**
     * 将算法结果编码转换为最终执行状态。
     *
     * @param resultCode 算法结果编码
     * @return 最终执行状态
     */
    private AlgorithmExecutionStatus resolveStatus(String resultCode) {
        if (AlgorithmResultCode.SUCCESS.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.SUCCESS;
        }
        if (AlgorithmResultCode.FAILED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.FAILED;
        }
        if (AlgorithmResultCode.CANCELLED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.CANCELLED;
        }
        if (AlgorithmResultCode.TIMEOUT.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.TIMEOUT;
        }
        return AlgorithmExecutionStatus.ABNORMAL;
    }
}
