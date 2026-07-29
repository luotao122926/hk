package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import lombok.Builder;
import lombok.Getter;

/**
 * 算法消息发送、消费和唤醒上下文。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
@Getter
@Builder
public class AlgorithmMessageContext {

    /**
     * 当前算法执行日志。
     */
    private final AlgorithmExecutionLog execution;

    /**
     * 当前算法生命周期消息。
     */
    private final AlgorithmMessage message;

    /**
     * 输出解析和业务处理结果。
     */
    private final AlgorithmParseResult parseResult;
}
