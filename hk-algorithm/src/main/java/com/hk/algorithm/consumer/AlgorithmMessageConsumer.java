package com.hk.algorithm.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmResultProcessingResult;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.AlgorithmExecutionPipeline;
import com.hk.algorithm.service.AlgorithmMessageService;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.consumer.MessageConsumer;
import com.hk.message.core.model.MessageConsumeContext;
import com.hk.message.core.model.MessageEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 算法生命周期统一消息消费者，仅负责消息校验、状态迁移和流水线触发。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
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
    private final AlgorithmExecutionPipeline executionPipeline;
    private final AlgorithmMessageService messageService;
    private final AlgorithmExecutionCoordinator executionCoordinator;

    /**
     * 创建算法生命周期统一消息消费者。
     *
     * @param objectMapper JSON数据转换器
     * @param executionService 算法执行服务
     * @param executionPipeline 算法执行流水线
     * @param messageService 算法消息服务
     * @param executionCoordinator 算法执行协调器
     */
    public AlgorithmMessageConsumer(ObjectMapper objectMapper,
                                    IAlgorithmExecutionService executionService,
                                    AlgorithmExecutionPipeline executionPipeline,
                                    AlgorithmMessageService messageService,
                                    AlgorithmExecutionCoordinator executionCoordinator) {
        this.objectMapper = objectMapper;
        this.executionService = executionService;
        this.executionPipeline = executionPipeline;
        this.messageService = messageService;
        this.executionCoordinator = executionCoordinator;
    }

    @Override
    public void consume(MessageConsumeContext context) throws Exception {
        MessageEnvelope envelope = context.getEnvelope();
        AlgorithmMessage message = objectMapper.readValue(envelope.getPayloadJson(), AlgorithmMessage.class);
        if (!isValidMessage(envelope, message) || !claim(message)) {
            return;
        }
        AlgorithmExecutionLog execution = executionService.getRequired(message.getExecutionId());
        try {
            if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
                consumeSubmitted(execution, message);
                executionCoordinator.dispatchAvailable();
                return;
            }
            consumeCompleted(execution, message);
        } catch (Exception exception) {
            recordFailure(message, exception);
            log.error("算法生命周期消息消费失败，executionId={}，scene={}",
                    message.getExecutionId(), message.getScene(), exception);
        }
    }

    /**
     * 校验算法消息基本字段和幂等标识。
     *
     * @param envelope 消息信封
     * @param message 算法消息
     * @return 消息是否有效
     */
    private boolean isValidMessage(MessageEnvelope envelope, AlgorithmMessage message) {
        if (message == null || message.getExecutionId() == null || message.getScene() == null) {
            log.warn("忽略缺少执行标识或场景的算法消息，messageId={}", envelope.getMessageId());
            return false;
        }
        String expectedId = "algorithm:" + message.getExecutionId() + ":" + message.getScene().name();
        if (!expectedId.equals(envelope.getMessageId())) {
            log.warn("忽略消息标识协议不匹配的算法消息，messageId={}", envelope.getMessageId());
            return false;
        }
        return true;
    }

    /**
     * 处理提交消息并将任务推进到等待执行状态。
     *
     * @param execution 执行日志
     * @param message 算法消息
     * @throws Exception 输入物化或上传失败时抛出
     */
    private void consumeSubmitted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message) throws Exception {
        executionPipeline.prepareInput(execution, message.getPayload());
        if (!executionService.queueAfterAssembly(execution.getExecutionId())) {
            throw new IllegalStateException("算法输入组装状态已变化");
        }
    }

    /**
     * 处理算法完成消息并写入最终执行状态。
     *
     * @param execution 执行日志
     * @param message 算法消息
     * @throws Exception 结果下载、解析或上传失败时抛出
     */
    private void consumeCompleted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message) throws Exception {
        AlgorithmResultProcessingResult result = executionPipeline.processResult(
                execution, message.getResultCode());
        if (!executionService.completeResult(execution.getExecutionId(), result.status(),
                trim(result.parseResult().message()), execution.getProgress(), result.archiveFileKey())) {
            throw new IllegalStateException("算法执行最终状态更新失败: " + execution.getExecutionId());
        }
        messageService.notifyResult(executionService.getRequired(execution.getExecutionId()),
                message, result.parseResult());
    }

    /**
     * 抢占当前消息对应的状态处理权。
     *
     * @param message 算法消息
     * @return 是否成功抢占
     */
    private boolean claim(AlgorithmMessage message) {
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            return executionService.beginAssembly(message.getExecutionId());
        }
        if (message.getScene() == AlgorithmMessageScene.COMPLETED) {
            return executionService.beginResultProcessing(message.getExecutionId());
        }
        return false;
    }

    /**
     * 记录算法消息处理失败状态。
     *
     * @param message 算法消息
     * @param exception 处理异常
     */
    private void recordFailure(AlgorithmMessage message, Exception exception) {
        String error = trim(exception.getMessage());
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            executionService.completeAssemblyFailure(message.getExecutionId(), error);
            return;
        }
        executionService.completeResult(message.getExecutionId(), AlgorithmExecutionStatus.ABNORMAL,
                error, null, null);
    }

    /**
     * 截断执行日志允许记录的异常说明。
     *
     * @param message 原始说明
     * @return 截断后的说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
