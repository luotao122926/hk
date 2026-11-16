package com.hk.common.message.core.consumer;

import com.hk.common.message.core.model.MessageConsumeContext;

/**
 * 可由业务模块自定义实现的统一消息消费者。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public interface MessageConsumer {

    /**
     * 执行业务消息消费。
     *
     * @param context 消息消费上下文
     * @throws Exception 业务消费失败时抛出
     */
    void consume(MessageConsumeContext context) throws Exception;
}
