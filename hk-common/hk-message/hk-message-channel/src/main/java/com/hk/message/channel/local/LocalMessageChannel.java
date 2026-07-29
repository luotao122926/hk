package com.hk.message.channel.local;

import com.hk.message.core.channel.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutionException;

import static com.hk.message.channel.constant.MessageChannelConstants.LOCAL_RETRY_DISABLED_DELAY_MILLIS;

/**
 * 本地消息一级通道，直接通过入站分发器完成进程内消息投递。
 *
 * @author hk
 * @date 2026-07-29 13:40:00
 */
public class LocalMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * 消息入站分发器提供器。
     */
    private final ObjectProvider<MessageInboundDispatcher> inboundDispatcherProvider;

    /**
     * 本地消息消费执行器。
     */
    private final ThreadPoolTaskExecutor taskExecutor;

    /**
     * 创建本地消息一级通道。
     *
     * @param inboundDispatcherProvider 消息入站分发器提供器
     * @param taskExecutor 本地消息消费执行器
     * @param outboxGateway 发件箱状态回写网关
     */
    public LocalMessageChannel(ObjectProvider<MessageInboundDispatcher> inboundDispatcherProvider,
                               ThreadPoolTaskExecutor taskExecutor,
                               MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.inboundDispatcherProvider = inboundDispatcherProvider;
        this.taskExecutor = taskExecutor;
    }

    /**
     * 获取本地消息通道类型。
     *
     * @return 本地消息通道类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.LOCAL;
    }

    /**
     * 将消息异步分发到当前 Spring 应用进程。
     *
     * @param envelope 消息信封
     */
    @Override
    protected void sendOnce(MessageEnvelope envelope) throws Exception {
        try {
            taskExecutor.submit(() -> dispatch(envelope)).get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw exception;
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception actualException) {
                throw actualException;
            }
            throw new IllegalStateException("本地消息分发失败", cause);
        }
    }

    /**
     * 执行本地消息分发。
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

    /**
     * 本地消息只纳入统一发件箱状态管理，不执行自动重试。
     *
     * @param envelope 消息信封
     * @return 固定返回不允许重试
     */
    @Override
    protected boolean retryEnabled(MessageEnvelope envelope) {
        return false;
    }

    /**
     * 本地消息不执行自动重试，返回占位延迟时间。
     *
     * @param retryCount 当前重试次数
     * @return 占位延迟毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return LOCAL_RETRY_DISABLED_DELAY_MILLIS;
    }
}
