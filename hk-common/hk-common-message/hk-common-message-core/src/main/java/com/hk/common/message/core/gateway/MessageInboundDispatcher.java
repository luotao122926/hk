package com.hk.common.message.core.gateway;

import com.hk.common.message.core.enums.MessageConsumeResult;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消息入站统一分发接口。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public interface MessageInboundDispatcher {

    /**
     * 将通道接收的消息分发给匹配的业务监听器。
     *
     * @param envelope 消息信封
     * @return 统一消费结果
     */
    MessageConsumeResult dispatch(MessageEnvelope envelope);
}
