package com.hk.algorithm.component.ap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmMessageHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmNotifyPayload;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.common.core.domain.R;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageCommand;
import com.hk.message.core.model.MessageTarget;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.dto.MessageOutboxDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AP业务算法消息处理器，负责生命周期消息和结果提示发送。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Slf4j
@Component
public class ApAlgorithmMessageHandler implements AlgorithmMessageHandler {

    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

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
     * @param properties           算法执行配置
     * @param remoteMessageService 系统消息远程服务
     * @param objectMapper         JSON数据转换器
     */
    public ApAlgorithmMessageHandler(MessagePublisher messagePublisher,
                                     AlgorithmExecutionProperties properties,
                                     RemoteMessageService remoteMessageService,
                                     ObjectMapper objectMapper) {
        this.messagePublisher = messagePublisher;
        this.properties = properties;
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return AP业务类型
     */
    @Override
    public AlgorithmBusinessType getBusinessType() {
        return AlgorithmBusinessType.AP;
    }

    /**
     * 发送AP算法生命周期消息。
     *
     * @param context 算法消息上下文
     */
    @Override
    public void send(AlgorithmMessageContext context) {
        AlgorithmMessageScene scene = context.getMessage().getScene();
        if (scene == AlgorithmMessageScene.NOTIFY) {
            throw new IllegalArgumentException("算法结果提示必须通过notifyResult发送");
        }
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(context.getExecution().getBusinessType());
        messagePublisher.publish(MessageCommand.builder()
                .messageId(messageId(context.getExecution().getExecutionId(), scene))
                .businessType(AlgorithmMessageConstants.BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.TOPIC)
                .payload(context.getMessage())
                .targets(List.of(new MessageTarget(
                        policy.getMessageChannel(), policy.getMessageSendType(), true)))
                .build());
    }

    /**
     * 根据AP业务配置向System服务写入算法结果提示。
     *
     * @param context 算法结果提示上下文
     */
    @Override
    public void notifyResult(AlgorithmMessageContext context) {
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(context.getExecution().getBusinessType());
        if (!policy.isNotifyEnabled()) {
            return;
        }
        try {
            AlgorithmParseResult parseResult = context.getParseResult();
            AlgorithmMessagePromptType promptType = resolvePromptType(
                    policy.getMessagePromptType(), parseResult.isSuccess());
            AlgorithmNotifyPayload payload = new AlgorithmNotifyPayload();
            payload.setExecutionId(context.getExecution().getExecutionId());
            payload.setAlgorithmCode(context.getExecution().getAlgorithmCode());
            payload.setAlgorithmResultCode(context.getMessage().getResultCode());
            payload.setParseResult(parseResult.isSuccess() ? "SUCCESS" : "FAILED");
            payload.setPromptType(promptType.name());
            payload.setTitle(parseResult.isSuccess() ? "算法结果解析完成" : "算法结果解析失败");
            payload.setMessage(parseResult.getMessage());
            payload.setCompletedAt(LocalDateTime.now());
            MessageOutboxDTO message = new MessageOutboxDTO();
            message.setMessageId("algorithm-notify:" + context.getExecution().getExecutionId());
            message.setBusinessType(AlgorithmMessageConstants.NOTIFY_BUSINESS_TYPE);
            message.setTopic(AlgorithmMessageConstants.NOTIFY_TOPIC);
            message.setChannel("MQ");
            message.setPayloadJson(objectMapper.writeValueAsString(payload));
            message.setTitle(payload.getTitle());
            message.setContent(payload.getMessage());
            message.setReceiversJson("[]");
            R<Boolean> result = remoteMessageService.saveOutbox(message);
            if (result == null || R.isError(result) || !Boolean.TRUE.equals(result.getData())) {
                throw new IllegalStateException(result == null ? "System服务未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.warn("写入算法结果系统提示消息失败，executionId={}",
                    context.getExecution().getExecutionId(), exception);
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
