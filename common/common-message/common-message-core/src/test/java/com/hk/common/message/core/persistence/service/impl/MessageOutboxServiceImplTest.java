package com.hk.common.message.core.persistence.service.impl;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.mapper.MessageOutboxMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 消息发件箱持久化服务测试。
 *
 * @author hk
 * @date 2026-09-23 12:16:54
 */
class MessageOutboxServiceImplTest {

    /**
     * 验证接收人会随发送记录持久化，供失败重发恢复。
     */
    @Test
    void shouldPersistReceiversForResend() {
        MessageOutboxMapper mapper = mock(MessageOutboxMapper.class);
        MessageOutboxServiceImpl service = new MessageOutboxServiceImpl();
        ReflectionTestUtils.setField(service, "mapper", mapper);
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        MessageEnvelope envelope = MessageEnvelope.builder()
                .deliveryId("delivery-1")
                .messageId("message-1")
                .traceId("trace-1")
                .businessType("WORKFLOW_NOTIFICATION")
                .channel(MessageChannelType.MAIL)
                .sendType("smtp")
                .receivers(List.of("100", "200"))
                .build();

        service.save(envelope);

        ArgumentCaptor<MessageOutbox> captor = ArgumentCaptor.forClass(MessageOutbox.class);
        verify(mapper).insert(captor.capture());
        assertEquals("[\"100\",\"200\"]", captor.getValue().getReceiversJson());
        assertEquals("trace-1", captor.getValue().getTraceId());
    }
}
