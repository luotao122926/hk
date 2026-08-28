package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

/**
 * 单个业务类型的算法生命周期消息和结果提示发送能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmMessageHandler extends AlgorithmBusinessHandler {

    /**
     * 发送算法生命周期或系统提示消息。
     *
     * @param execution 当前算法执行日志
     * @param message   算法生命周期消息
     */
    void send(AlgorithmExecutionLog execution, AlgorithmMessage message);

    /**
     * 根据业务提示规则发送算法结果提示。
     *
     * @param execution  当前算法执行日志
     * @param message    算法完成消息
     * @param parseResult 输出解析和业务处理结果
     */
    void notifyResult(AlgorithmExecutionLog execution,
                      AlgorithmMessage message,
                      AlgorithmParseResult parseResult);

}
