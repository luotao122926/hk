package com.hk.message.spring;

import com.hk.message.core.channel.AbstractMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.task.TaskExecutor;

/**
 * Spring 应用进程内的异步消息通道。
 *
 * @author hk
 * @date 2026-07-29 14:30:00
 */
public class LocalMessageChannel extends AbstractMessageChannel {
    /**
     * Spring 应用事件发布器。
     */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 本地消息消费执行器。
     */
    private final TaskExecutor taskExecutor;

    /**
     * 创建 Spring 本地消息通道。
     *
     * @param eventPublisher Spring 应用事件发布器
     * @param taskExecutor 本地消息消费执行器
     */
    public LocalMessageChannel(ApplicationEventPublisher eventPublisher, TaskExecutor taskExecutor) {
        this.eventPublisher = eventPublisher;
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
     * 将消息异步发布到当前 Spring 应用进程。
     *
     * @param envelope 消息信封
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
        taskExecutor.execute(() -> eventPublisher.publishEvent(new LocalMessageEvent(envelope)));
    }
}
