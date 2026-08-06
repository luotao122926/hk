package com.hk.message.spring;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.gateway.MessageTemplateGateway;
import com.hk.message.core.model.MessageCommand;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.message.core.model.MessageTarget;
import com.hk.message.core.template.MessageTemplateRenderer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_MQ_GROUP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 默认消息发布器的 MQ 分组测试。
 *
 * @author hk
 * @date 2026-08-06 10:24:00
 */
class DefaultMessagePublisherGroupTest {

    /**
     * 验证 MQ 消息未提供分组时写入默认分组。
     */
    @Test
    void shouldUseDefaultGroupWhenMqGroupIsBlank() {
        CapturingMessageChannel channel = new CapturingMessageChannel();
        DefaultMessagePublisher publisher = createPublisher(channel);

        publisher.publish(createCommand(" "));

        assertEquals(DEFAULT_MQ_GROUP, channel.envelope.getGroup());
    }

    /**
     * 验证 MQ 消息提供分组时保留去除首尾空格后的分组。
     */
    @Test
    void shouldUseExplicitMqGroup() {
        CapturingMessageChannel channel = new CapturingMessageChannel();
        DefaultMessagePublisher publisher = createPublisher(channel);

        publisher.publish(createCommand(" order-10001 "));

        assertEquals("order-10001", channel.envelope.getGroup());
    }

    /**
     * 创建仅注册捕获通道的消息发布器。
     *
     * @param channel 捕获消息通道
     * @return 默认消息发布器
     */
    @SuppressWarnings("unchecked")
    private DefaultMessagePublisher createPublisher(CapturingMessageChannel channel) {
        ObjectProvider<MessageChannel> channelProvider = mock(ObjectProvider.class);
        ObjectProvider<MessageTemplateGateway> templateProvider = mock(ObjectProvider.class);
        ObjectProvider<MessageOutboxGateway> outboxProvider = mock(ObjectProvider.class);
        when(channelProvider.orderedStream()).thenReturn(Stream.of(channel));
        when(templateProvider.getIfAvailable()).thenReturn(null);
        when(outboxProvider.getIfAvailable()).thenReturn(null);
        return new DefaultMessagePublisher(
                new ObjectMapper(), channelProvider, templateProvider, outboxProvider,
                new MessageTemplateRenderer());
    }

    /**
     * 创建测试消息命令。
     *
     * @param group MQ 消息分组
     * @return 测试消息命令
     */
    private MessageCommand createCommand(String group) {
        return MessageCommand.builder()
                .messageId("message-1")
                .businessType("ORDER_CREATED")
                .topic("order.created")
                .group(group)
                .payload(Map.of("orderId", 10001L))
                .targets(List.of(new MessageTarget(MessageChannelType.MQ, "rocketmq", true)))
                .build();
    }

    /**
     * 捕获发布结果的测试消息通道。
     *
     * @author hk
     * @date 2026-08-06 10:24:00
     */
    private static final class CapturingMessageChannel implements MessageChannel {

        /**
         * 最近一次收到的消息信封。
         */
        private MessageEnvelope envelope;

        /**
         * 获取测试通道类型。
         *
         * @return MQ 通道类型
         */
        @Override
        public MessageChannelType getType() {
            return MessageChannelType.MQ;
        }

        /**
         * 捕获消息信封。
         *
         * @param envelope 消息信封
         */
        @Override
        public void send(MessageEnvelope envelope) {
            this.envelope = envelope;
        }
    }
}
