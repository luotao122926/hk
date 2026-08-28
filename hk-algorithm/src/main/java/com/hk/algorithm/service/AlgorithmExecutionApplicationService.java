package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessHandlerRegistry;
import com.hk.algorithm.component.AlgorithmBusinessHandlers;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.*;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.utils.FileUploadUtils;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法执行公共应用服务，统一处理多业务类型的任务提交和归档下载流程。
 *
 * @author hk
 * @date 2026-07-31 10:00:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessHandlerRegistry componentRegistry;

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 业务请求参数校验器。
     */
    private final Validator validator;

    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 算法执行配置服务。
     */
    private final IAlgorithmExecutionConfigService executionConfigService;

    /**
     * 创建算法执行公共应用服务。
     *
     * @param componentRegistry            算法业务组件注册中心
     * @param objectMapper                 JSON数据转换器
     * @param validator                    业务请求参数校验器
     * @param executionService             算法执行标准服务
     * @param executionConfigService       算法执行配置服务
     */
    public AlgorithmExecutionApplicationService(AlgorithmBusinessHandlerRegistry componentRegistry,
                                                 ObjectMapper objectMapper,
                                                 Validator validator,
                                                 IAlgorithmExecutionService executionService,
                                                 IAlgorithmExecutionConfigService executionConfigService) {
        this.componentRegistry = componentRegistry;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.executionService = executionService;
        this.executionConfigService = executionConfigService;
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
        String fileKey = uploadInputFile(
                businessType, executionId, file, config.getFileStorageType());
        try {
            return submit(businessType, AlgorithmInputType.FILE,
                    objectMapper.valueToTree(fileKey), executionId, config);
        } catch (RuntimeException exception) {
            try {
                FileUploadUtils.delete(fileKey, config.getFileStorageType());
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    /**
     * 统一校验输入、创建执行日志并发布算法提交消息。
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
        AlgorithmBusinessHandlers components = componentRegistry.getRequired(businessType);
        AlgorithmDataHandler<?> dataHandler =
                componentRegistry.getRequiredDataHandler(businessType, inputType);
        JsonNode payload = bindAndValidate(businessData, dataHandler);
        AlgorithmExecutionLog execution = createExecution(
                executionId, businessType, inputType, config);
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        message.setPayload(payload);
        try {
            components.messageHandler().send(execution, message);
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
     * @param executionId 执行日志主键
     * @param businessType 算法业务类型
     * @param inputType    算法输入类型
     * @param config 算法执行配置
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
     * 按业务数据处理器声明的类型绑定并校验请求数据。
     *
     * @param businessData 原始业务请求数据
     * @param dataHandler 当前算法输入处理器
     * @param <P>          业务请求数据类型
     * @return 重新序列化后的已校验请求数据
     */
    private <P> JsonNode bindAndValidate(JsonNode businessData,
                                         AlgorithmDataHandler<P> dataHandler) {
        if (businessData == null || businessData.isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        try {
            P request = objectMapper.convertValue(businessData, dataHandler.getRequestType());
            Set<ConstraintViolation<P>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(item -> item.getPropertyPath() + " " + item.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                throw new ServiceException("算法业务数据校验失败: " + message);
            }
            return objectMapper.valueToTree(request);
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("算法业务数据类型转换失败: " + exception.getMessage());
        }
    }

    /**
     * 将算法输入文件上传到执行任务对应的暂存位置。
     *
     * @param businessType 算法业务类型
     * @param executionId  执行日志主键
     * @param file         算法输入文件
     * @param storageType  文件存储类型
     * @return 文件存储标识
     */
    private String uploadInputFile(AlgorithmBusinessType businessType,
                                   long executionId,
                                   MultipartFile file,
                                   FileStorageType storageType) {
        String originalName = sanitizeFileName(file.getOriginalFilename());
        FileUploadRequest request = FileUploadUtils.buildUploadRequest(
                file, FileStorageEnum.ALGORITHM, storageType);
        request.setBusinessType(businessType.getCode());
        request.setTargetFileKey("staging/" + businessType.getCode()
                + "/" + executionId + "/" + originalName);
        FileInfo fileInfo = FileUploadUtils.upload(request);
        if (fileInfo == null || fileInfo.getFileKey() == null || fileInfo.getFileKey().isBlank()) {
            throw new ServiceException("文件服务未返回算法输入文件标识");
        }
        return fileInfo.getFileKey();
    }

    /**
     * 将上传文件名称转换为安全的单层文件名。
     *
     * @param originalName 上传文件原始名称
     * @return 安全文件名
     */
    private String sanitizeFileName(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            throw new ServiceException("算法输入文件名称不能为空");
        }
        String fileName = originalName.replace('\\', '/');
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._-]", "_");
        if (fileName.isBlank() || ".".equals(fileName) || "..".equals(fileName)) {
            throw new ServiceException("算法输入文件名称不合法");
        }
        return fileName;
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
