package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 算法输入数据组装上下文。
 *
 * @param <P> 业务请求数据类型
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@Getter
@RequiredArgsConstructor
public class AlgorithmAssemblyContext<P> {

    /**
     * 当前算法执行日志。
     */
    private final AlgorithmExecutionLog execution;

    /**
     * 已完成类型绑定和参数校验的业务请求数据。
     */
    private final P businessData;
}
