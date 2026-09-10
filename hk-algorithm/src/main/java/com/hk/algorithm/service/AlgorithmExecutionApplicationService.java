package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;


/**
 * 算法执行公共应用服务，统一处理多业务类型的任务提交和归档下载流程。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 算法执行配置服务。
     */
    private final IAlgorithmExecutionConfigService executionConfigService;

    /**
     * 算法生命周期消息服务。
     */
    private final AlgorithmMessageService messageService;

    /**
     * 算法执行流水线。
     */
    private final AlgorithmExecutionPipeline executionPipeline;

    /**
     * 创建算法执行公共应用服务。
     *
     * @param executionService       算法执行标准服务
     * @param executionConfigService 算法执行配置服务
     * @param messageService         算法生命周期消息服务
     * @param executionPipeline      算法执行流水线
     */
    public AlgorithmExecutionApplicationService(IAlgorithmExecutionService executionService,
                                                IAlgorithmExecutionConfigService executionConfigService,
                                                AlgorithmMessageService messageService,
                                                AlgorithmExecutionPipeline executionPipeline) {
        this.executionService = executionService;
        this.executionConfigService = executionConfigService;
        this.messageService = messageService;
        this.executionPipeline = executionPipeline;
    }

    /**
     * 接收内部Feign传入的动态JSON，并交由对应业务扩展生成输入文件。
     *
     * @param businessType 算法业务类型
     * @param businessData JSON业务输入数据
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submitJson(AlgorithmBusinessType businessType, JsonNode businessData) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(businessType, AlgorithmInputType.JSON);
        AlgorithmExecutionLog execution = createExecution(IdWorker.getId(), businessType, AlgorithmInputType.JSON, config);
        prepareInput(execution, businessData);
        return submit(execution);
    }

    /**
     * 使用上传文件提交新的算法执行任务。
     *
     * @param businessType 算法业务类型
     * @param file         算法输入文件
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submitFile(AlgorithmBusinessType businessType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("算法输入文件不能为空");
        }
        AlgorithmExecutionConfig config = executionConfigService.getRequired(businessType, AlgorithmInputType.FILE);
        long executionId = IdWorker.getId();
        AlgorithmExecutionLog execution = createExecution(executionId, businessType, AlgorithmInputType.FILE, config);
        prepareInput(execution, file);
        return submit(execution);
    }

    /**
     * 发布已完成输入文件处理的算法提交消息。
     *
     * @param execution 已创建并完成输入处理的执行日志
     * @return 算法提交结果
     */
    private AlgorithmSubmitResult submit(AlgorithmExecutionLog execution) {
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        try {
            messageService.send(execution, message);
        } catch (RuntimeException exception) {
            executionService.completeAssemblyFailure(execution.getExecutionId(), trim(exception.getMessage()));
            throw new ServiceException("算法消息失败：" + exception.getMessage());
        }
        return new AlgorithmSubmitResult(execution.getExecutionId(), execution.getExecutionStatus());
    }

    /**
     * 生成算法执行输入文件并按配置上传。
     *
     * @param <T>          输入数据类型
     * @param execution    执行日志
     * @param businessData 原始业务输入数据
     */
    private <T> void prepareInput(AlgorithmExecutionLog execution, T businessData) {
        try {
            executionPipeline.prepareInput(execution, businessData);
        } catch (Exception exception) {
            executionService.completeAssemblyFailure(execution.getExecutionId(), trim(exception.getMessage()));
            throw new ServiceException("算法输入文件处理失败：" + exception.getMessage());
        }
    }

    /**
     * 按执行日志记录的文件标识打开最终归档。
     *
     * @param executionId 执行日志主键
     * @return 文件下载结果
     */
    public FileDownloadResult openArchive(Long executionId) {
        AlgorithmExecutionLog execution = executionService.getRequired(executionId);
        if (execution.getArchiveFileKey() == null || execution.getArchiveFileKey().isBlank()) {
            throw new ServiceException("算法执行日志未记录最终归档路径: " + executionId);
        }
        FileDownloadResult result = FileUploadUtils.download(
                execution.getArchiveFileKey(), FileStorageEnum.ALGORITHM,
                execution.getFileStorageType());
        if (result == null || (result.getInputStream() == null
                && (result.getDownloadUrl() == null || result.getDownloadUrl().isBlank()))) {
            throw new ServiceException("文件服务未返回可下载的算法执行归档: " + executionId);
        }
        return result;
    }

    /**
     * 创建当前业务类型的新执行日志。
     *
     * @param executionId  执行日志主键
     * @param businessType 算法业务类型
     * @param inputType    算法输入类型
     * @param config       算法执行配置
     * @return 已保存的算法执行日志
     */
    private AlgorithmExecutionLog createExecution(
            long executionId,
            AlgorithmBusinessType businessType,
            AlgorithmInputType inputType,
            AlgorithmExecutionConfig config) {
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setExecutionId(executionId);
        execution.setConfigId(config.getConfigId());
        execution.setAlgorithmCode(config.getAlgorithmCode());
        execution.setBusinessType(businessType.getCode());
        execution.setInputType(inputType.getCode());
        execution.setFileStorageType(config.getFileStorageType());
        execution.setExecutionStatus(AlgorithmExecutionStatus.CREATED.name());
        execution.setTimeoutSeconds(config.getTimeoutSeconds());
        execution.setProgress(0);
        executionService.create(execution);
        return execution;
    }

    /**
     * 截断执行日志允许记录的异常说明。
     *
     * @param message 原始异常说明
     * @return 截断后的异常说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
