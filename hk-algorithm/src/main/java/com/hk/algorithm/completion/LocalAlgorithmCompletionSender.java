package com.hk.algorithm.completion;

import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Spring 本地算法完成事件发送策略。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
@Component
public class LocalAlgorithmCompletionSender implements AlgorithmCompletionSender {
    /**
     * Spring 应用事件发布器。
     */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 创建本地完成事件发送策略。
     *
     * @param eventPublisher Spring 应用事件发布器
     */
    public LocalAlgorithmCompletionSender(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * 获取本地事件发送方式。
     *
     * @return 本地事件发送方式
     */
    @Override
    public AlgorithmCompletionMode getMode() {
        return AlgorithmCompletionMode.LOCAL_EVENT;
    }

    /**
     * 发布 Spring 本地算法完成事件。
     *
     * @param event 算法完成事件
     */
    @Override
    public void send(AlgorithmCompletionEvent event) {
        eventPublisher.publishEvent(event);
    }
}
