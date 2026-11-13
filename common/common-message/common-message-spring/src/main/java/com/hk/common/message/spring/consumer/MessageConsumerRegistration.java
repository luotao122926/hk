package com.hk.common.message.spring.consumer;

import com.hk.common.message.core.annotation.MessageListener;
import com.hk.common.message.core.consumer.MessageConsumer;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消息消费者实例及其类级监听元数据的注册定义。
 *
 * @param consumer     消息消费者实例
 * @param consumerCode 消费者编码
 * @param businessType 业务消息类型
 * @param topic        消息主题
 * @param idempotent   是否启用幂等控制
 * @author hk
 * @date 2026-07-29 16:03:31
 */
public record MessageConsumerRegistration(MessageConsumer consumer,
                                          String consumerCode,
                                          String businessType,
                                          String topic,
                                          boolean idempotent) {

    /**
     * 根据类级监听声明创建消费者注册定义。
     *
     * @param consumer 消息消费者实例
     * @param listener 类级监听声明
     */
    public MessageConsumerRegistration(MessageConsumer consumer, MessageListener listener) {
        this(consumer, listener.consumerCode(), listener.businessType(), listener.topic(), listener.idempotent());
    }

    /**
     * 判断注册定义是否支持指定消息。
     *
     * @param envelope 消息信封
     * @return 是否支持消费
     */
    public boolean supports(MessageEnvelope envelope) {
        return businessType.equals(envelope.getBusinessType())
                && (topic.isBlank() || topic.equals(envelope.getTopic()));
    }
}
