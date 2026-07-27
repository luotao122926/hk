package com.hk.algorithm.completion;

import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.enums.MessageSendMode;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageCommand;
import org.springframework.stereotype.Component;

/**
 * 消息队列算法完成事件发送策略。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
@Component
public class MqAlgorithmCompletionSender implements AlgorithmCompletionSender {
    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 创建消息队列完成事件发送策略。
     *
     * @param messagePublisher 统一消息发布器
     */
    public MqAlgorithmCompletionSender(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    /**
     * 获取消息队列发送方式。
     *
     * @return 消息队列发送方式
     */
    @Override
    public AlgorithmCompletionMode getMode() {
        return AlgorithmCompletionMode.MQ;
    }

    /**
     * 向消息队列发送算法完成事件。
     *
     * @param event 算法完成事件
     */
    @Override
    public void send(AlgorithmCompletionEvent event) {
        messagePublisher.publish(MessageCommand.builder()
                .messageId(event.getEventId())
                .businessType(AlgorithmMessageConstants.COMPLETION_BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.COMPLETION_TOPIC)
                .payload(event)
                .channels(new MessageChannelType[]{MessageChannelType.MQ})
                .mode(MessageSendMode.FALLBACK)
                .maxRetries(0)
                .build());
    }
}
