package com.hk.common.message.spring.consumer;

import com.hk.common.core.trace.TraceContext;

import com.hk.common.message.core.annotation.MessageListener;
import com.hk.common.message.core.consumer.MessageConsumer;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.enums.MessageConsumeMode;
import com.hk.common.message.core.enums.MessageConsumeResult;
import com.hk.common.message.core.model.MessageConsumeContext;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageConsumeService;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * 统一消息消费模板测试。
 *
 * @author hk
 * @date 2026-07-30 12:30:00
 */
class AbstractMessageConsumeTemplateTest {

    /**
     * 验证广播消息在当前实例执行消费者且不访问集中式消费网关。
     */
    @Test
    void shouldDispatchBroadcastWithoutCentralizedGateway() {
        MessageConsumerRegistry consumerRegistry = new MessageConsumerRegistry();
        CountingMessageConsumer consumer = new CountingMessageConsumer();
        consumerRegistry.postProcessAfterInitialization(consumer, "countingMessageConsumer");
        IMessageConsumeService consumeGateway = mock(IMessageConsumeService.class);
        DefaultMessageConsumeTemplate consumeTemplate = new DefaultMessageConsumeTemplate(
                consumerRegistry, consumeGateway);
        String traceId = TraceContext.generate();
        MessageEnvelope envelope = MessageEnvelope.builder()
                .traceId(traceId)
                .deliveryId("delivery-1")
                .messageId("message-1")
                .businessType("DATASOURCE_CHANGED")
                .topic("hk-datasource-changed")
                .channel(MessageChannelType.REDIS)
                .consumeMode(MessageConsumeMode.BROADCAST)
                .consumeRequired(true)
                .build();

        String outer = TraceContext.generate();
        MessageConsumeResult result;
        try (TraceContext.Scope ignored = TraceContext.open(outer)) {
            result = consumeTemplate.dispatch(envelope);
            assertEquals(outer, TraceContext.current());
        }

        assertEquals(MessageConsumeResult.SUCCESS, result);
        assertEquals(1, consumer.getConsumedCount());
        assertEquals(traceId, consumer.traceId);
        verifyNoInteractions(consumeGateway);
    }

    /**
     * 用于记录当前实例消费次数的广播消息消费者。
     *
     * @author hk
     * @date 2026-07-30 12:30:00
     */
    @MessageListener(
            businessType = "DATASOURCE_CHANGED",
            topic = "hk-datasource-changed",
            consumerCode = "testBroadcastConsumer"
    )
    private static class CountingMessageConsumer implements MessageConsumer {

        /**
         * 当前实例累计消费次数。
         */
        private final AtomicInteger consumedCount = new AtomicInteger();

        /**
         * 消费时观察到的链路编号。
         */
        private String traceId;

        /**
         * 记录一次广播消息消费。
         *
         * @param context 消息消费上下文
         */
        @Override
        public void consume(MessageConsumeContext context) {
            traceId = TraceContext.current();
            consumedCount.incrementAndGet();
        }

        /**
         * 获取当前实例累计消费次数。
         *
         * @return 当前实例累计消费次数
         */
        private int getConsumedCount() {
            return consumedCount.get();
        }
    }
}


