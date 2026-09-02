package com.hk.common.message.channel.mq.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import static com.hk.common.message.channel.constant.MessageChannelConstants.*;

/**
 * Kafka 消息入站消费自动配置。
 *
 * @author hk
 * @date 2026-08-05 15:20:00
 */
@Configuration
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
     * @param properties        Kafka 子通道配置
     * @param objectMapper      JSON 反序列化器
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
