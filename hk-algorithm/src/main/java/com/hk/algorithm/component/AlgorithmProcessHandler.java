package com.hk.algorithm.component;

import com.hk.algorithm.domain.AlgorithmExecutionLog;

/**
 * 单个业务类型的算法进程启动和终止能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmProcessHandler extends AlgorithmBusinessComponent {

    /**
     * 启动已经完成数据库领取的算法任务。
     *
     * @param execution 已领取算法执行日志
     * @throws Exception 算法进程启动失败时抛出
     */
    void start(AlgorithmExecutionLog execution) throws Exception;
}
