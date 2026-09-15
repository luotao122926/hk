package com.hk.algorithm.service;

import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmNotifyPayload;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.dto.MessageOutboxDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * 算法生命周期消息和结果通知公共服务。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Slf4j
@Service
public class AlgorithmMessageService {

    private final MessagePublisher messagePublisher;
    private final IAlgorithmExecutionConfigService executionConfigService;
    private final RemoteMessageService remoteMessageService;
    private final ObjectMapper objectMapper;

    /**
     * 创建算法消息服务。
     *
     * @param messagePublisher       消息发布器
     * @param executionConfigService 执行配置服务
     * @param remoteMessageService   系统消息服务
     * @param objectMapper           JSON 数据转换器
     */
    public AlgorithmMessageService(MessagePublisher messagePublisher,
                                   IAlgorithmExecutionConfigService executionConfigService,
                                   RemoteMessageService remoteMessageService,
                                   ObjectMapper objectMapper) {
        this.messagePublisher = messagePublisher;
        this.executionConfigService = executionConfigService;
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 发布算法生命周期消息。
     *
     * @param execution 执行日志
     * @param message   生命周期消息
     */
    public void send(AlgorithmExecutionLog execution, AlgorithmMessage message) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        messagePublisher.publish(MessageCommand.builder()
                .messageId(messageId(execution.getExecutionId(), message.getScene()))
                .businessType(AlgorithmMessageConstants.BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.TOPIC)
                .payload(message)
                .targets(List.of(new MessageTarget(
                        MessageChannelType.valueOf(config.getMessageChannel().trim().toUpperCase(Locale.ROOT)),
                        config.getMessageSendType(), true)))
                .build());
    }

    /**
     * 根据执行配置发送结果提示。
     *
     * @param execution   执行日志
     * @param message     完成消息
     * @param parseResult 业务解析结果
     */
    public void notifyResult(AlgorithmExecutionLog execution,
                             AlgorithmMessage message,
                             AlgorithmParseResult parseResult) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        if (!Boolean.TRUE.equals(config.getNotifyEnabled())) {
            return;
        }
        try {
            boolean success = parseResult.success();
            AlgorithmMessagePromptType configured = config.getMessagePromptType() == null
                    || config.getMessagePromptType().isBlank()
                    ? AlgorithmMessagePromptType.AUTO
                    : AlgorithmMessagePromptType.valueOf(
                    config.getMessagePromptType().trim().toUpperCase(Locale.ROOT));
            AlgorithmMessagePromptType promptType = configured == AlgorithmMessagePromptType.AUTO
                    ? (success ? AlgorithmMessagePromptType.SUCCESS : AlgorithmMessagePromptType.ERROR)
                    : configured;
            AlgorithmNotifyPayload payload = new AlgorithmNotifyPayload();
            payload.setExecutionId(execution.getExecutionId());
            payload.setAlgorithmCode(execution.getAlgorithmCode());
            payload.setAlgorithmResultCode(message.getResultCode());
            payload.setParseResult(success ? "SUCCESS" : "FAILED");
            payload.setPromptType(promptType.name());
            payload.setTitle(success ? "算法结果解析完成" : "算法结果解析失败");
            payload.setMessage(parseResult.message());
            payload.setCompletedAt(LocalDateTime.now());
            MessageOutboxDTO outbox = new MessageOutboxDTO();
            outbox.setMessageId("algorithm-notify:" + execution.getExecutionId());
            outbox.setBusinessType(AlgorithmMessageConstants.NOTIFY_BUSINESS_TYPE);
            outbox.setTopic(AlgorithmMessageConstants.NOTIFY_TOPIC);
            outbox.setChannel(config.getMessageChannel());
            outbox.setPayloadJson(objectMapper.writeValueAsString(payload));
            outbox.setTitle(payload.getTitle());
            outbox.setContent(payload.getMessage());
            outbox.setReceiversJson("[]");
            AjaxResult<Boolean> result = remoteMessageService.saveOutbox(outbox);
            if (result == null || AjaxResult.isError(result) || !Boolean.TRUE.equals(result.getData())) {
                throw new IllegalStateException(result == null ? "System服务未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.warn("写入算法结果系统提示消息失败，executionId={}", execution.getExecutionId(), exception);
        }
    }

    private String messageId(Long executionId, AlgorithmMessageScene scene) {
        return "algorithm:" + executionId + ":" + scene.name();
    }
}
