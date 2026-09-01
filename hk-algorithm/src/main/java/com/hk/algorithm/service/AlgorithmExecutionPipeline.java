package com.hk.algorithm.service;

import com.fasterxml.jackson.databind.JsonNode;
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
import com.hk.algorithm.input.AlgorithmInputMaterializerRegistry;
import org.springframework.stereotype.Service;

/**
 * 算法执行流水线，统一编排输入物化、文件传输、命令执行、结果解析和本地清理。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Service
public class AlgorithmExecutionPipeline {

    private final IAlgorithmExecutionConfigService executionConfigService;
    private final AlgorithmBusinessExtensionRegistry extensionRegistry;
    private final AlgorithmInputMaterializerRegistry materializerRegistry;
    private final AlgorithmWorkspaceManager workspaceManager;
    private final AlgorithmStorageService storageService;
    private final AlgorithmProcessExecutor processExecutor;
    private final AlgorithmCleanupService cleanupService;

    /**
     * 创建算法执行流水线。
     *
     * @param executionConfigService 算法执行配置服务
     * @param extensionRegistry 算法业务扩展注册中心
     * @param materializerRegistry 输入物化策略注册中心
     * @param workspaceManager 工作空间管理服务
     * @param storageService 算法文件存储服务
     * @param processExecutor 算法进程执行器
     * @param cleanupService 本地文件清理服务
     */
    public AlgorithmExecutionPipeline(IAlgorithmExecutionConfigService executionConfigService,
                                      AlgorithmBusinessExtensionRegistry extensionRegistry,
                                      AlgorithmInputMaterializerRegistry materializerRegistry,
                                      AlgorithmWorkspaceManager workspaceManager,
                                      AlgorithmStorageService storageService,
                                      AlgorithmProcessExecutor processExecutor,
                                      AlgorithmCleanupService cleanupService) {
        this.executionConfigService = executionConfigService;
        this.extensionRegistry = extensionRegistry;
        this.materializerRegistry = materializerRegistry;
        this.workspaceManager = workspaceManager;
        this.storageService = storageService;
        this.processExecutor = processExecutor;
        this.cleanupService = cleanupService;
    }

    /**
     * 将提交参数物化为输入文件并上传到文件服务器。
     *
     * @param execution 执行日志
     * @param payload 原始输入参数
     * @throws Exception 输入转换、归档或上传失败时抛出
     */
    public void prepareInput(AlgorithmExecutionLog execution, JsonNode payload) throws Exception {
        AlgorithmExecutionContext context = createContext(execution, payload);
        AlgorithmWorkspace workspace = context.getWorkspace();
        workspaceManager.reset(workspace);
        try {
            AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
            materializerRegistry.getRequired(context.getInputType()).materialize(context, extension);
            storageService.uploadInput(context);
            if (context.getInputType() == AlgorithmInputType.FILE
                    && payload != null && payload.isTextual()) {
                storageService.deleteSubmittedFile(payload.asText(), execution.getFileStorageType());
            }
        } finally {
            cleanupService.cleanupInputWorkspace(workspace);
        }
    }

    /**
     * 下载输入文件、构建命令并启动算法进程。
     *
     * @param execution 执行日志
     * @throws Exception 输入下载、命令构建或进程启动失败时抛出
     */
    public void startExecution(AlgorithmExecutionLog execution) throws Exception {
        AlgorithmExecutionContext context = createContext(execution, null);
        workspaceManager.reset(context.getWorkspace());
        storageService.downloadInput(execution, context.getWorkspace());
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        processExecutor.execute(context, extension.buildCommand(context));
    }

    /**
     * 上传执行节点产生的结果交接归档并清理执行节点目录。
     *
     * @param execution 执行日志
     * @throws Exception 结果归档或上传失败时抛出
     */
    public void handoffResult(AlgorithmExecutionLog execution) throws Exception {
        AlgorithmExecutionContext context = createContext(execution, null);
        storageService.uploadHandoff(execution, context.getWorkspace());
        cleanupService.cleanupExecutionWorkspace(context.getWorkspace());
    }

    /**
     * 下载执行结果、完成业务解析并上传最终结果文件。
     *
     * @param execution 执行日志
     * @param resultCode 算法统一结果编码
     * @return 结果处理信息
     * @throws Exception 结果下载、解析或上传失败时抛出
     */
    public AlgorithmResultProcessingResult processResult(AlgorithmExecutionLog execution,
                                                         String resultCode) throws Exception {
        AlgorithmExecutionContext context = createContext(execution, null);
        AlgorithmExecutionConfig config = context.getConfig();
        boolean success = false;
        boolean resultProcessed = false;
        workspaceManager.reset(context.getWorkspace());
        try {
            storageService.downloadHandoff(execution, context.getWorkspace());
            AlgorithmParseResult parseResult = extensionRegistry.getRequired(execution).parseOutput(context);
            String archiveFileKey = null;
            if (!Boolean.FALSE.equals(config.getResultUploadEnabled())) {
                archiveFileKey = storageService.uploadResult(context);
            }
            resultProcessed = true;
            AlgorithmExecutionStatus status = parseResult.success()
                    ? resolveStatus(resultCode) : AlgorithmExecutionStatus.ABNORMAL;
            success = parseResult.success() && status == AlgorithmExecutionStatus.SUCCESS;
            return new AlgorithmResultProcessingResult(status, parseResult, archiveFileKey);
        } finally {
            cleanupService.cleanupResultWorkspace(context.getWorkspace(), config, success);
            if (resultProcessed) {
                storageService.deleteIntermediateFiles(execution);
            }
        }
    }

    /**
     * 获取指定执行日志的工作空间。
     *
     * @param execution 执行日志
     * @return 算法工作空间
     */
    public AlgorithmWorkspace resolveWorkspace(AlgorithmExecutionLog execution) {
        return workspaceManager.resolve(execution, executionConfigService.getRequired(execution));
    }

    /**
     * 创建算法执行上下文。
     *
     * @param execution 执行日志
     * @param payload 原始输入参数
     * @return 算法执行上下文
     */
    private AlgorithmExecutionContext createContext(AlgorithmExecutionLog execution, JsonNode payload) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        return AlgorithmExecutionContext.builder()
                .execution(execution)
                .config(config)
                .inputType(AlgorithmInputType.fromCode(execution.getInputType()))
                .businessData(payload)
                .workspace(workspaceManager.resolve(execution, config))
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
