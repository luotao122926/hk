package com.hk.common.message.channel.local;

import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.model.MessageEnvelope;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutionException;

import static com.hk.common.message.channel.constant.MessageChannelConstants.LOCAL_SPRING_EVENT_SEND_TYPE;

/**
 * 通过本地执行器和统一入站分发器发送 Spring Event 模式消息。
 *
 * @author hk
 * @date 2026-07-29 16:00:00
 */
public class SpringEventLocalMessageSender implements LocalMessageSender {

    /**
     * 消息入站分发器提供器。
     */
    private final ObjectProvider<MessageInboundDispatcher> inboundDispatcherProvider;

    /**
     * 本地消息消费执行器。
     */
    private final ThreadPoolTaskExecutor taskExecutor;

    /**
     * 创建 Spring Event 本地消息发送器。
     *
     * @param inboundDispatcherProvider 消息入站分发器提供器
     * @param taskExecutor              本地消息消费执行器
     */
    public SpringEventLocalMessageSender(
            ObjectProvider<MessageInboundDispatcher> inboundDispatcherProvider,
            ThreadPoolTaskExecutor taskExecutor) {
        this.inboundDispatcherProvider = inboundDispatcherProvider;
        this.taskExecutor = taskExecutor;
    }

    /**
     * 获取 Spring Event 本地发送类型编码。
     *
     * @return Spring Event 本地发送类型编码
     */
    @Override
    public String getSendType() {
        return LOCAL_SPRING_EVENT_SEND_TYPE;
    }

    /**
     * 在线程池中执行本地消息分发，并等待实际分发结果。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        try {
            taskExecutor.submit(() -> dispatch(envelope)).get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("本地消息分发被中断", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("本地消息分发失败", cause);
        }
    }

    /**
     * 调用统一入站分发器处理本地消息。
     *
     * @param envelope 消息信封
     */
    private void dispatch(MessageEnvelope envelope) {
        MessageInboundDispatcher inboundDispatcher = inboundDispatcherProvider.getIfAvailable();
        if (inboundDispatcher == null) {
            throw new IllegalStateException("未注册消息入站分发器");
        }
        inboundDispatcher.dispatch(envelope);
    }
}
