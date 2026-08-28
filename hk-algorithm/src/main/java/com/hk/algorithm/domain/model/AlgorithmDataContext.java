package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import lombok.Builder;
import lombok.Getter;

/**
 * 算法输入、输出及文件处理统一上下文。
 *
 * @param <P> 业务数据类型
 * @author hk
 * @date 2026-08-28 13:00:00
 */
@Getter
@Builder
public class AlgorithmDataContext<P> {

    /**
     * 当前算法执行日志。
     */
    private final AlgorithmExecutionLog execution;

    /**
     * 当前文件生命周期场景。
     */
    private final AlgorithmFileScene scene;

    /**
     * 算法进程完成结果编码。
     */
    private final String resultCode;

    /**
     * 已完成类型绑定和参数校验的业务数据。
     */
    private final P businessData;
}
