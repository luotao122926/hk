package com.hk.common.message.core.channel;

import com.hk.common.message.core.channel.AbstractMessageSendingChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 消息发送通道失败传播测试。
 *
 * @author hk
 * @date 2026-07-30 13:25:00
 */
class AbstractMessageSendingChannelTest {

    /**
     * 验证真实发送失败后会回写失败状态并将异常继续抛给上层降级逻辑。
     */
    @Test
    void shouldMarkFailureAndRethrowException() {
        IMessageOutboxService outboxGateway = mock(IMessageOutboxService.class);
        FailingMessageChannel channel = new FailingMessageChannel(outboxGateway);
        MessageEnvelope envelope = MessageEnvelope.builder()
                .deliveryId("delivery-1")
                .messageId("message-1")
                .businessType("DATASOURCE_CHANGED")
                .channel(MessageChannelType.REDIS)
                .build();

        assertThrows(IllegalStateException.class, () -> channel.send(envelope));

        verify(outboxGateway).markSending("delivery-1");
        verify(outboxGateway).markFailure("delivery-1", "模拟消息发送失败");
    }

    /**
     * 固定抛出异常的测试消息通道。
     *
     * @author hk
     * @date 2026-07-30 13:25:00
     */
    private static final class FailingMessageChannel extends AbstractMessageSendingChannel {

        /**
         * 创建固定失败的测试消息通道。
         *
         * @param outboxGateway 发件箱状态网关
         */
        private FailingMessageChannel(IMessageOutboxService outboxGateway) {
            super(outboxGateway);
        }

        /**
         * 获取测试消息通道类型。
         *
         * @return Redis 消息通道类型
         */
        @Override
        public MessageChannelType getType() {
            return MessageChannelType.REDIS;
        }

        /**
         * 模拟真实消息发送失败。
         *
         * @param envelope 消息信封
         */
        @Override
        protected void sendOnce(MessageEnvelope envelope) {
            throw new IllegalStateException("模拟消息发送失败");
        }
    }
}


