package com.hk.algorithm.component.ap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmMessageHandler;
import com.hk.algorithm.component.AbstractAlgorithmHandler;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmNotifyPayload;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.service.IAlgorithmExecutionConfigService;
import com.hk.common.core.domain.R;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageCommand;
import com.hk.message.core.model.MessageTarget;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.dto.MessageOutboxDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * AP业务算法消息处理器，负责生命周期消息和结果提示发送。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Slf4j
@Component
public class ApAlgorithmMessageHandler extends AbstractAlgorithmHandler
        implements AlgorithmMessageHandler {

    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 算法执行配置。
     */
    private final IAlgorithmExecutionConfigService executionConfigService;

    /**
     * 系统消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建AP业务算法消息处理器。
     *
     * @param messagePublisher     统一消息发布器
     * @param executionConfigService 算法执行配置服务
     * @param remoteMessageService 系统消息远程服务
     * @param objectMapper         JSON数据转换器
     */
    public ApAlgorithmMessageHandler(MessagePublisher messagePublisher,
                                     IAlgorithmExecutionConfigService executionConfigService,
                                     RemoteMessageService remoteMessageService,
                                     ObjectMapper objectMapper) {
        super(AlgorithmBusinessType.AP);
        this.messagePublisher = messagePublisher;
        this.executionConfigService = executionConfigService;
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 发送AP算法生命周期消息。
     *
     * @param execution 当前算法执行日志
     * @param message   算法生命周期消息
     */
    @Override
    public void send(AlgorithmExecutionLog execution, AlgorithmMessage message) {
        AlgorithmMessageScene scene = message.getScene();
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        messagePublisher.publish(MessageCommand.builder()
                .messageId(messageId(execution.getExecutionId(), scene))
                .businessType(AlgorithmMessageConstants.BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.TOPIC)
                .payload(message)
                .targets(List.of(new MessageTarget(
                        MessageChannelType.valueOf(
                                config.getMessageChannel().trim().toUpperCase(Locale.ROOT)),
                        config.getMessageSendType(), true)))
                .build());
    }

    /**
     * 根据AP业务配置向System服务写入算法结果提示。
     *
     * @param execution  当前算法执行日志
     * @param message    算法完成消息
     * @param parseResult 输出解析和业务处理结果
     */
    @Override
    public void notifyResult(AlgorithmExecutionLog execution,
                             AlgorithmMessage message,
                             AlgorithmParseResult parseResult) {
        AlgorithmExecutionConfig config = executionConfigService.getRequired(execution);
        if (!Boolean.TRUE.equals(config.getNotifyEnabled())) {
            return;
        }
        try {
            AlgorithmMessagePromptType promptType = resolvePromptType(
                    parsePromptType(config.getMessagePromptType()), parseResult.success());
            AlgorithmNotifyPayload payload = new AlgorithmNotifyPayload();
            payload.setExecutionId(execution.getExecutionId());
            payload.setAlgorithmCode(execution.getAlgorithmCode());
            payload.setAlgorithmResultCode(message.getResultCode());
            payload.setParseResult(parseResult.success() ? "SUCCESS" : "FAILED");
            payload.setPromptType(promptType.name());
            payload.setTitle(parseResult.success() ? "算法结果解析完成" : "算法结果解析失败");
            payload.setMessage(parseResult.message());
            payload.setCompletedAt(LocalDateTime.now());
            MessageOutboxDTO outbox = new MessageOutboxDTO();
            outbox.setMessageId("algorithm-notify:" + execution.getExecutionId());
            outbox.setBusinessType(AlgorithmMessageConstants.NOTIFY_BUSINESS_TYPE);
            outbox.setTopic(AlgorithmMessageConstants.NOTIFY_TOPIC);
            outbox.setChannel("MQ");
            outbox.setPayloadJson(objectMapper.writeValueAsString(payload));
            outbox.setTitle(payload.getTitle());
            outbox.setContent(payload.getMessage());
            outbox.setReceiversJson("[]");
            R<Boolean> result = remoteMessageService.saveOutbox(outbox);
            if (result == null || R.isError(result) || !Boolean.TRUE.equals(result.getData())) {
                throw new IllegalStateException(result == null ? "System服务未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.warn("写入算法结果系统提示消息失败，executionId={}",
                    execution.getExecutionId(), exception);
        }
    }

    /**
     * 解析自动系统消息提示类型。
     *
     * @param configuredType 已配置提示类型
     * @param success        业务处理是否成功
     * @return 实际提示类型
     */
    private AlgorithmMessagePromptType resolvePromptType(AlgorithmMessagePromptType configuredType,
                                                         boolean success) {
        AlgorithmMessagePromptType type = configuredType == null
                ? AlgorithmMessagePromptType.AUTO : configuredType;
        return type == AlgorithmMessagePromptType.AUTO
                ? (success ? AlgorithmMessagePromptType.SUCCESS : AlgorithmMessagePromptType.ERROR) : type;
    }

    /**
     * 将数据库消息提示类型转换为枚举，空值按自动类型处理。
     *
     * @param configuredType 数据库消息提示类型
     * @return 消息提示类型
     */
    private AlgorithmMessagePromptType parsePromptType(String configuredType) {
        return configuredType == null || configuredType.isBlank()
                ? AlgorithmMessagePromptType.AUTO
                : AlgorithmMessagePromptType.valueOf(
                        configuredType.trim().toUpperCase(Locale.ROOT));
    }

    /**
     * 生成可重复计算的算法生命周期消息标识。
     *
     * @param executionId 执行日志主键
     * @param scene       消息场景
     * @return 消息唯一标识
     */
    private String messageId(Long executionId, AlgorithmMessageScene scene) {
        return "algorithm:" + executionId + ":" + scene.name();
    }
}
