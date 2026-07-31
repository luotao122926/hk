package com.hk.algorithm.component;

import com.hk.algorithm.domain.model.AlgorithmMessageContext;

/**
 * 单个业务类型的算法生命周期消息和结果提示发送能力。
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
     * 根据业务提示规则发送算法结果提示。
     *
     * @param context 算法结果提示上下文
     */
    void notifyResult(AlgorithmMessageContext context);

}
