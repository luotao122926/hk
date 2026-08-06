package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_CONSUMER_ENABLED_PROPERTY;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_PROPERTY_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;

/**
 * Kafka 消息入站消费自动配置。
 *
 * @author hk
 * @date 2026-08-05 15:20:00
 */
@AutoConfiguration
@AutoConfigureAfter(name = "com.hk.message.spring.MessageAutoConfiguration")
@ConditionalOnClass(KafkaConsumer.class)
@ConditionalOnProperty(
        prefix = KAFKA_PROPERTY_PREFIX,
        name = KAFKA_CONSUMER_ENABLED_PROPERTY,
        havingValue = PROPERTY_TRUE
)
@EnableConfigurationProperties(KafkaMessageProperties.class)
public class KafkaMessageSubscriberAutoConfiguration {

    /**
     * 创建并启动 Kafka 消息入站订阅器。
     *
     * @param properties Kafka 子通道配置
     * @param objectMapper JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     * @return Kafka 消息入站订阅器
     */
    @Bean
    @ConditionalOnMissingBean
    public KafkaMessageSubscriber kafkaMessageSubscriber(
            KafkaMessageProperties properties,
            ObjectMapper objectMapper,
            MessageInboundDispatcher inboundDispatcher) {
        return new KafkaMessageSubscriber(properties, objectMapper, inboundDispatcher);
    }
}
