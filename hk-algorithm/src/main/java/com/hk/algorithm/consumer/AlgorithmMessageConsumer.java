package com.hk.algorithm.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;
import com.hk.algorithm.extension.AlgorithmBusinessExtensionRegistry;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.AlgorithmMessageService;
import com.hk.algorithm.service.AlgorithmRuntime;
import com.hk.algorithm.service.IAlgorithmExecutionConfigService;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.common.file.utils.FileUploadUtils;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.consumer.MessageConsumer;
import com.hk.message.core.model.MessageConsumeContext;
import com.hk.message.core.model.MessageEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 算法生命周期统一消息消费者，仅负责公共状态编排。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Slf4j
@Component
@MessageListener(
        businessType = AlgorithmMessageConstants.BUSINESS_TYPE,
        topic = AlgorithmMessageConstants.TOPIC,
        consumerCode = AlgorithmMessageConstants.CONSUMER
)
public class AlgorithmMessageConsumer implements MessageConsumer {

    private final ObjectMapper objectMapper;
    private final IAlgorithmExecutionService executionService;
    private final IAlgorithmExecutionConfigService executionConfigService;
    private final AlgorithmBusinessExtensionRegistry extensionRegistry;
    private final AlgorithmRuntime runtime;
    private final AlgorithmMessageService messageService;
    private final AlgorithmExecutionCoordinator executionCoordinator;

    /**
     * 创建算法生命周期消息消费者。
     *
     * @param objectMapper           JSON 数据转换器
     * @param executionService       执行服务
     * @param executionConfigService 执行配置服务
     * @param extensionRegistry      业务扩展注册中心
     * @param runtime                算法运行时
     * @param messageService         消息服务
     * @param executionCoordinator   执行协调器
     */
    public AlgorithmMessageConsumer(ObjectMapper objectMapper,
                                    IAlgorithmExecutionService executionService,
                                    IAlgorithmExecutionConfigService executionConfigService,
                                    AlgorithmBusinessExtensionRegistry extensionRegistry,
                                    AlgorithmRuntime runtime,
                                    AlgorithmMessageService messageService,
                                    AlgorithmExecutionCoordinator executionCoordinator) {
        this.objectMapper = objectMapper;
        this.executionService = executionService;
        this.executionConfigService = executionConfigService;
        this.extensionRegistry = extensionRegistry;
        this.runtime = runtime;
        this.messageService = messageService;
        this.executionCoordinator = executionCoordinator;
    }

    @Override
    public void consume(MessageConsumeContext context) throws Exception {
        MessageEnvelope envelope = context.getEnvelope();
        AlgorithmMessage message = objectMapper.readValue(envelope.getPayloadJson(), AlgorithmMessage.class);
        if (message == null || message.getExecutionId() == null || message.getScene() == null) {
            log.warn("忽略缺少执行标识或场景的算法消息，messageId={}", envelope.getMessageId());
            return;
        }
        String expectedId = "algorithm:" + message.getExecutionId() + ":" + message.getScene().name();
        if (!expectedId.equals(envelope.getMessageId())) {
            log.warn("忽略消息标识协议不匹配的算法消息，messageId={}", envelope.getMessageId());
            return;
        }
        if (!claim(message)) {
            return;
        }
        AlgorithmExecutionLog execution = executionService.getRequired(message.getExecutionId());
        AlgorithmBusinessExtension extension = extensionRegistry.getRequired(execution);
        try {
            if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
                consumeSubmitted(execution, message, extension);
                executionCoordinator.dispatchAvailable();
                return;
            }
            consumeCompleted(execution, message, extension);
        } catch (Exception exception) {
            recordFailure(message, exception);
            log.error("算法生命周期消息消费失败，executionId={}，scene={}",
                    message.getExecutionId(), message.getScene(), exception);
        }
    }

    private void consumeSubmitted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message,
                                  AlgorithmBusinessExtension extension) throws Exception {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        AlgorithmInputType inputType = AlgorithmInputType.fromCode(execution.getInputType());
        JsonNode payload = message.getPayload();
        try {
            runtime.assembleInput(execution, config, inputType, payload, extension);
            if (!executionService.queueAfterAssembly(execution.getExecutionId())) {
                throw new IllegalStateException("算法输入组装状态已变化");
            }
        } finally {
            runtime.cleanupLocal(execution);
        }
    }

    private void consumeCompleted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message,
                                  AlgorithmBusinessExtension extension) throws Exception {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        AlgorithmInputType inputType = AlgorithmInputType.fromCode(execution.getInputType());
        AlgorithmExecutionContext context = runtime.context(execution, config, inputType, null, null);
        AlgorithmParseResult parseResult;
        AlgorithmExecutionStatus finalStatus;
        String archiveFileKey = null;
        try {
            runtime.downloadHandoff(execution);
            parseResult = extension.parseOutput(context);
            archiveFileKey = runtime.uploadFinalArchive(execution);
            finalStatus = parseResult.success()
                    ? resultStatus(message.getResultCode()) : AlgorithmExecutionStatus.ABNORMAL;
        } catch (Exception exception) {
            parseResult = new AlgorithmParseResult(false, trim(exception.getMessage()));
            finalStatus = AlgorithmExecutionStatus.ABNORMAL;
            log.warn("算法输出处理失败，executionId={}", execution.getExecutionId(), exception);
        }
        runtime.cleanupLocal(execution, !Boolean.FALSE.equals(config.getDeleteLocalResult()));
        if (!executionService.completeResult(execution.getExecutionId(), finalStatus,
                trim(parseResult.message()), execution.getProgress(), archiveFileKey)) {
            throw new IllegalStateException("算法执行最终状态更新失败: " + execution.getExecutionId());
        }
        runtime.cleanupArtifacts(execution);
        messageService.notifyResult(
                executionService.getRequired(execution.getExecutionId()), message, parseResult);
    }

    private boolean claim(AlgorithmMessage message) {
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            return executionService.beginAssembly(message.getExecutionId());
        }
        if (message.getScene() == AlgorithmMessageScene.COMPLETED) {
            return executionService.beginResultProcessing(message.getExecutionId());
        }
        return false;
    }

    private AlgorithmExecutionStatus resultStatus(String resultCode) {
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

    private void recordFailure(AlgorithmMessage message, Exception exception) {
        String error = trim(exception.getMessage());
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            executionService.completeAssemblyFailure(message.getExecutionId(), error);
            return;
        }
        executionService.completeResult(message.getExecutionId(), AlgorithmExecutionStatus.ABNORMAL,
                error, null, null);
    }

    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
