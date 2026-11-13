package com.hk.common.message.spring.consumer;

import com.hk.common.message.spring.publisher.DefaultMessagePublisher;

import com.hk.common.core.trace.TraceContext;
import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import com.hk.common.message.core.persistence.service.IMessageTemplateService;
import com.hk.common.message.core.template.MessageTemplateRenderer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证多通道消息发送、失败重发与请求上下文之间的链路边界。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
class MessageTracePropagationTest {

    /**
     * 无请求上下文时，同一消息多个投递目标也应共享一个编号。
     */
    @Test
    void sharesTraceAcrossTargetsAndRestoresAfterFailedResend() {
        List<MessageEnvelope> sent = new ArrayList<>();
        StaticListableBeanFactory beans = new StaticListableBeanFactory();
        beans.addBean("channel", new MessageChannel() {
            /**
             * 返回测试通道类型。
             *
             * @return 本地通道
             */
            @Override
            public MessageChannelType getType() {
                return MessageChannelType.LOCAL;
            }

            /**
             * 校验实际发送作用域与持久化信封保持一致。
             *
             * @param envelope 消息信封
             */
            @Override
            public void send(MessageEnvelope envelope) {
                assertEquals(envelope.getTraceId(), TraceContext.current());
                sent.add(envelope);
                if (sent.size() > 2) {
                    throw new IllegalStateException("测试重发失败");
                }
            }
        });
        DefaultMessagePublisher publisher = new DefaultMessagePublisher(JsonMapper.builder().build(),
                beans.getBeanProvider(MessageChannel.class), beans.getBeanProvider(IMessageTemplateService.class),
                beans.getBeanProvider(IMessageOutboxService.class), new MessageTemplateRenderer());
        publisher.publish(MessageCommand.builder().messageId("message-1").businessType("TEST")
                .targets(List.of(new MessageTarget(MessageChannelType.LOCAL, "first", true),
                        new MessageTarget(MessageChannelType.LOCAL, "second", true))).build());
        assertEquals(2, sent.size());
        assertTrue(TraceContext.isValid(sent.get(0).getTraceId()));
        assertEquals(sent.get(0).getTraceId(), sent.get(1).getTraceId());
        assertNull(TraceContext.current());
        String outer = TraceContext.generate();
        try (TraceContext.Scope ignored = TraceContext.open(outer)) {
            assertThrows(IllegalStateException.class, () -> publisher.resend(sent.get(0)));
            assertEquals(outer, TraceContext.current());
        }
    }
}
