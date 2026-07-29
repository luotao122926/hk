package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;

/**
 * 算法输入数据组装上下文。
 *
 * @param <P>          业务请求数据类型
 * @param execution    当前算法执行日志。
 * @param businessData 已完成类型绑定和参数校验的业务请求数据。
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public record AlgorithmAssemblyContext<P>(AlgorithmExecutionLog execution, P businessData) {

}
