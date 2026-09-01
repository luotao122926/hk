package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.*;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


/**
 * 算法执行公共应用服务，统一处理多业务类型的任务提交和归档下载流程。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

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

    private final AlgorithmStorageService storageService;

    /**
     * 创建算法执行公共应用服务。
     *
     * @param objectMapper           JSON数据转换器
     * @param executionService       算法执行标准服务
     * @param executionConfigService 算法执行配置服务
     * @param messageService         算法生命周期消息服务
     * @param storageService         算法文件存储服务
     */
    public AlgorithmExecutionApplicationService(ObjectMapper objectMapper,
                                                IAlgorithmExecutionService executionService,
                                                IAlgorithmExecutionConfigService executionConfigService,
                                                AlgorithmMessageService messageService,
                                                AlgorithmStorageService storageService) {
        this.objectMapper = objectMapper;
        this.executionService = executionService;
        this.executionConfigService = executionConfigService;
        this.messageService = messageService;
        this.storageService = storageService;
    }

    /**
     * 使用JSON业务数据提交新的算法执行任务。
     *
     * @param businessType 算法业务类型
     * @param businessData JSON业务输入数据
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submitJson(AlgorithmBusinessType businessType, JsonNode businessData) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(
                businessType, AlgorithmInputType.JSON);
        return submit(businessType, AlgorithmInputType.JSON, businessData, IdWorker.getId(), config);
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
        AlgorithmExecutionConfig config = executionConfigService.getRequired(
                businessType, AlgorithmInputType.FILE);
        long executionId = IdWorker.getId();
        String fileKey = storageService.uploadSubmittedFile(
                businessType, executionId, file, config.getFileStorageType());
        try {
            return submit(businessType, AlgorithmInputType.FILE,
                    objectMapper.valueToTree(fileKey), executionId, config);
        } catch (RuntimeException exception) {
            try {
                storageService.deleteSubmittedFile(fileKey, config.getFileStorageType());
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    /**
     * 透传输入、创建执行日志并发布算法提交消息。
     *
     * @param businessType 算法业务类型
     * @param inputType    算法输入类型
     * @param businessData 原始业务输入数据
     * @param executionId  执行日志主键
     * @param config       算法执行配置
     * @return 算法提交结果
     */
    private AlgorithmSubmitResult submit(AlgorithmBusinessType businessType,
                                         AlgorithmInputType inputType,
                                         JsonNode businessData,
                                         long executionId,
                                         AlgorithmExecutionConfig config) {
        AlgorithmExecutionLog execution = createExecution(
                executionId, businessType, inputType, config);
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        message.setPayload(businessData);
        try {
            messageService.send(execution, message);
        } catch (RuntimeException exception) {
            executionService.completeAssemblyFailure(execution.getExecutionId(), trim(exception.getMessage()));
            throw exception;
        }
        return new AlgorithmSubmitResult(execution.getExecutionId(), execution.getExecutionStatus());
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
