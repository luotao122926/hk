package com.hk.algorithm.component;

import com.hk.algorithm.domain.model.AlgorithmMessageContext;

/**
 * 单个业务类型的算法消息发送、消费和唤醒能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmMessageHandler extends AlgorithmBusinessComponent {

    /**
     * 发送算法生命周期或系统提示消息。
     *
     * @param context 算法消息上下文
     */
    void send(AlgorithmMessageContext context);

    /**
     * 消费已经获得状态处理权的算法消息。
     *
     * @param context 算法消息上下文
     * @throws Exception 业务消息处理失败时抛出
     */
    void consume(AlgorithmMessageContext context) throws Exception;

    /**
     * 唤醒当前业务类型中下一条可以执行的等待任务。
     *
     * @param context 算法消息上下文
     */
    void wakeup(AlgorithmMessageContext context);
}
