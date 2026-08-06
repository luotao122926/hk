package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.enums.MessageConsumeResult;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import com.hk.message.core.model.MessageEnvelope;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.CloseOptions;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_CONSUMER_THREAD_NAME_PREFIX;

/**
 * Kafka 消息入站订阅器，将消息信封交给统一分发入口处理。
 *
 * @author hk
 * @date 2026-08-05 15:20:00
 */
@Slf4j
public class KafkaMessageSubscriber {

    /**
     * Kafka 消费者。
     */
    private final KafkaConsumer<String, byte[]> consumer;

    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 消息入站统一分发器。
     */
    private final MessageInboundDispatcher inboundDispatcher;

    /**
     * Kafka 子通道配置。
     */
    private final KafkaMessageProperties properties;

    /**
     * Kafka 消费线程。
     */
    private final Thread consumerThread;

    /**
     * Kafka 消费循环运行状态。
     */
    private volatile boolean running = true;

    /**
     * 创建并启动 Kafka 入站订阅器。
     *
     * @param properties Kafka 子通道配置
     * @param objectMapper JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     */
    public KafkaMessageSubscriber(KafkaMessageProperties properties,
                                  ObjectMapper objectMapper,
                                  MessageInboundDispatcher inboundDispatcher) {
        validate(properties);
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.inboundDispatcher = inboundDispatcher;
        this.consumer = new KafkaConsumer<>(createConsumerProperties(properties));
        this.consumer.subscribe(properties.resolveConsumerTopics());
        this.consumerThread = new Thread(this::consumeLoop,
                KAFKA_CONSUMER_THREAD_NAME_PREFIX + properties.resolveConsumerInstanceId());
        this.consumerThread.setDaemon(true);
        this.consumerThread.start();
    }

    /**
     * 持续轮询 Kafka 消息并处理消费者唤醒信号。
     */
    private void consumeLoop() {
        try {
            while (running) {
                ConsumerRecords<String, byte[]> records = consumer.poll(
                        Duration.ofMillis(properties.getPollTimeoutMillis()));
                for (ConsumerRecord<String, byte[]> record : records) {
                    consumeRecord(record);
                }
            }
        } catch (WakeupException exception) {
            if (running) {
                log.error("Kafka 消费者被异常唤醒", exception);
            }
        } catch (Exception exception) {
            log.error("Kafka 消费循环异常", exception);
        } finally {
            consumer.close(CloseOptions.timeout(Duration.ofSeconds(5)));
        }
    }

    /**
     * 消费单条 Kafka 消息，成功后提交偏移量，失败时回退当前位置等待重新消费。
     *
     * @param record Kafka 消息记录
     */
    private void consumeRecord(ConsumerRecord<String, byte[]> record) {
        TopicPartition partition = new TopicPartition(record.topic(), record.partition());
        try {
            MessageEnvelope envelope = objectMapper.readValue(record.value(), MessageEnvelope.class);
            MessageConsumeResult result = inboundDispatcher.dispatch(envelope);
            if (result == MessageConsumeResult.FAILED) {
                throw new IllegalStateException("Kafka 消息业务消费失败");
            }
            consumer.commitSync(Map.of(partition, new OffsetAndMetadata(record.offset() + 1L)));
        } catch (Exception exception) {
            log.error("Kafka 入站消息消费异常，topic={}，partition={}，offset={}，messageId={}",
                    record.topic(), record.partition(), record.offset(), record.key(), exception);
            consumer.seek(partition, record.offset());
            backoffAfterFailure();
        }
    }

    /**
     * 消费失败后执行短暂退避，避免故障消息形成空转循环。
     */
    private void backoffAfterFailure() {
        try {
            Thread.sleep(properties.getConsumeBackoffMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }

    /**
     * 校验显式启用的 Kafka 消费者配置。
     *
     * @param properties Kafka 子通道配置
     */
    private void validate(KafkaMessageProperties properties) {
        properties.resolveBootstrapServers();
        properties.resolveConsumerTopics();
        properties.resolveConsumerGroup();
        if (properties.getConsumerClientId() == null || properties.getConsumerClientId().isBlank()) {
            throw new IllegalArgumentException("Kafka consumer-client-id 不能为空");
        }
        if (properties.getPollTimeoutMillis() <= 0L) {
            throw new IllegalArgumentException("Kafka poll-timeout-millis 必须大于 0");
        }
        if (properties.getConsumeBackoffMillis() < 0L) {
            throw new IllegalArgumentException("Kafka consume-backoff-millis 不能小于 0");
        }
        if (properties.getAutoOffsetReset() == null || properties.getAutoOffsetReset().isBlank()) {
            throw new IllegalArgumentException("Kafka auto-offset-reset 不能为空");
        }
    }

    /**
     * 创建 Kafka 消费者配置并关闭自动提交。
     *
     * @param properties Kafka 子通道配置
     * @return Kafka 消费者配置
     */
    private Map<String, Object> createConsumerProperties(KafkaMessageProperties properties) {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, properties.resolveBootstrapServers());
        configs.put(ConsumerConfig.GROUP_ID_CONFIG, properties.resolveConsumerGroup());
        configs.put(ConsumerConfig.CLIENT_ID_CONFIG, properties.getConsumerClientId().trim()
                + "-" + properties.resolveConsumerInstanceId());
        configs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);
        configs.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        configs.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, properties.getAutoOffsetReset().trim());
        configs.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);
        return configs;
    }

    /**
     * 停止 Kafka 消费循环并释放消费者资源。
     */
    @PreDestroy
    public void shutdown() {
        running = false;
        consumer.wakeup();
        try {
            consumerThread.join(Duration.ofSeconds(5).toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
