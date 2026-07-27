package com.hk.algorithm.completion;

import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;

/**
 * 算法完成事件发送策略。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
public interface AlgorithmCompletionSender {
    /**
     * 获取完成事件发送方式。
     *
     * @return 完成事件发送方式
     */
    AlgorithmCompletionMode getMode();

    /**
     * 发送算法完成事件。
     *
     * @param event 算法完成事件
     */
    void send(AlgorithmCompletionEvent event);
}
