package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import com.hk.message.core.consumer.MessageConsumer;
import com.hk.message.spring.MessageConsumerRegistry;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;

import static com.hk.message.channel.constant.MessageChannelConstants.*;

/**
 * RocketMQ 消息入站消费自动配置。
 *
 * @author hk
 * @date 2026-07-30 11:48:19
 */
@AutoConfiguration
@AutoConfigureAfter(name = "com.hk.message.spring.MessageAutoConfiguration")
@ConditionalOnClass(DefaultMQPushConsumer.class)
@ConditionalOnProperty(
        prefix = ROCKET_MQ_PROPERTY_PREFIX,
        name = ROCKET_MQ_CONSUMER_ENABLED_PROPERTY,
        havingValue = PROPERTY_TRUE
)
@EnableConfigurationProperties(RocketMqMessageProperties.class)
public class RocketMqMessageSubscriberAutoConfiguration {

    /**
     * 创建并启动 RocketMQ 消息入站订阅器。
     *
     * @param properties        消息通道配置
     * @param objectMapper      JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     * @return RocketMQ 消息入站订阅器
     * @throws Exception RocketMQ 消费者启动失败时抛出
     */
    @Bean
    @ConditionalOnMissingBean
    public RocketMqMessageSubscriber rocketMqMessageSubscriber(
            RocketMqMessageProperties properties,
            ObjectMapper objectMapper,
            MessageInboundDispatcher inboundDispatcher,
            MessageConsumerRegistry consumerRegistry,
            ObjectProvider<MessageConsumer> consumers) throws Exception {
        consumers.orderedStream().toList();
        return new RocketMqMessageSubscriber(properties, objectMapper, inboundDispatcher, consumerRegistry);
    }
}
