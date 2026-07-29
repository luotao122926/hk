package com.hk.message.spring;

import org.springframework.context.event.EventListener;

/**
 * Spring 本地消息事件统一消费入口。
 *
 * @author hk
 * @date 2026-07-28 16:59:10
 */
public class LocalMessageEventListener {
    /**
     * 消息监听方法注册表。
     */
    private final MessageListenerRegistry listenerRegistry;

    /**
     * 创建 Spring 本地消息事件监听器。
     *
     * @param listenerRegistry 消息监听方法注册表
     */
    public LocalMessageEventListener(MessageListenerRegistry listenerRegistry) {
        this.listenerRegistry = listenerRegistry;
    }

    /**
     * 将本地消息信封交给统一监听注册表分发。
     *
     * @param event Spring 本地消息事件
     */
    @EventListener
    public void consume(LocalMessageEvent event) {
        listenerRegistry.dispatch(event.getEnvelope());
    }
}
