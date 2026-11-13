package com.hk.common.message.channel.mq.rocketmq;

import com.hk.common.message.core.enums.MessageConsumeResult;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.spring.consumer.MessageConsumerRegistry;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.remoting.protocol.heartbeat.MessageModel;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * RocketMQ 消息入站订阅器，将消息信封交给统一分发入口处理。
 *
 * @author hk
 * @date 2026-07-30 11:48:19
 */
@Slf4j
public class RocketMqMessageSubscriber {

    /**
     * RocketMQ 推送消费者。
     */
    private final DefaultMQPushConsumer consumer;

    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 消息入站统一分发器。
     */
    private final MessageInboundDispatcher inboundDispatcher;

    /**
     * 创建并启动 RocketMQ 广播消费者。
     *
     * @param properties        消息通道配置
     * @param objectMapper      JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     * @param consumerRegistry  消费者注册中心
     * @throws MQClientException RocketMQ 消费者启动失败时抛出
     */
    public RocketMqMessageSubscriber(RocketMqMessageProperties properties,
                                     ObjectMapper objectMapper,
                                     MessageInboundDispatcher inboundDispatcher,
                                     MessageConsumerRegistry consumerRegistry) throws MQClientException {
        validate(properties);
        this.objectMapper = objectMapper;
        this.inboundDispatcher = inboundDispatcher;
        this.consumer = new DefaultMQPushConsumer(properties.getConsumerGroup());
        this.consumer.changeInstanceNameToPID();
        this.consumer.setNamesrvAddr(properties.getNameServer());
        this.consumer.setMessageModel(MessageModel.BROADCASTING);
        this.consumer.setConsumeMessageBatchMaxSize(1);
        Set<String> topics = new LinkedHashSet<>(properties.getConsumerTopics());
        topics.addAll(consumerRegistry.getTopics());
        if (topics.isEmpty()) {
            throw new IllegalArgumentException("RocketMQ 消费主题不能为空，且未找到 @MessageListener 主题");
        }
        for (String topic : topics) {
            String physicalTopic = properties.resolveTopic(topic.trim());
            this.consumer.subscribe(physicalTopic, properties.getConsumerTagExpression());
            log.info("RocketMQ 入站消费者已订阅主题，logicalTopic={}，physicalTopic={}，tag={}",
                    topic.trim(), physicalTopic, properties.getConsumerTagExpression());
        }
        this.consumer.registerMessageListener(this::consume);
        this.consumer.start();
    }

    /**
     * 逐条反序列化 RocketMQ 消息并执行统一消息分发。
     *
     * @param messages RocketMQ 消息批次
     * @param context  RocketMQ 并发消费上下文
     * @return RocketMQ 消费结果
     */
    private ConsumeConcurrentlyStatus consume(List<MessageExt> messages,
                                              ConsumeConcurrentlyContext context) {
        for (MessageExt message : messages) {
            try {
                MessageEnvelope envelope = objectMapper.readValue(message.getBody(), MessageEnvelope.class);
                MessageConsumeResult result = inboundDispatcher.dispatch(envelope);
                if (result == MessageConsumeResult.FAILED) {
                    log.error("RocketMQ 消息业务消费失败，topic={}，messageId={}",
                            message.getTopic(), message.getMsgId());
                    return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                }
            } catch (Exception exception) {
                log.error("RocketMQ 入站消息消费异常，topic={}，messageId={}",
                        message.getTopic(), message.getMsgId(), exception);
                return ConsumeConcurrentlyStatus.RECONSUME_LATER;
            }
        }
        return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
    }

    /**
     * 校验显式启用的 RocketMQ 入站消费者配置。
     *
     * @param properties RocketMQ 配置
     */
    private void validate(RocketMqMessageProperties properties) {
        if (properties.getNameServer() == null || properties.getNameServer().isBlank()) {
            throw new IllegalArgumentException("RocketMQ NameServer 不能为空");
        }
        if (properties.getConsumerGroup() == null || properties.getConsumerGroup().isBlank()) {
            throw new IllegalArgumentException("RocketMQ 消费者组不能为空");
        }
        if (properties.getConsumerTopics() != null
                && properties.getConsumerTopics().stream().anyMatch(topic -> topic == null || topic.isBlank())) {
            throw new IllegalArgumentException("RocketMQ 消费主题不能为空");
        }
        if (properties.getConsumerTagExpression() == null || properties.getConsumerTagExpression().isBlank()) {
            throw new IllegalArgumentException("RocketMQ 消费标签表达式不能为空");
        }
    }

    /**
     * 关闭 RocketMQ 入站消费者。
     */
    @PreDestroy
    public void shutdown() {
        consumer.shutdown();
    }
}
