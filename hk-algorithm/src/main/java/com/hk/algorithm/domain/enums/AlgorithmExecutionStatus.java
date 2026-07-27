package com.hk.algorithm.domain.enums;

/**
 * 算法执行生命周期状态。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmExecutionStatus {
    /**
     * 已创建执行记录。
     */
    CREATED,
    /**
     * 正在组装输入数据。
     */
    ASSEMBLING,
    /**
     * 等待调度执行。
     */
    QUEUED,
    /**
     * 已被执行节点领取。
     */
    CLAIMED,
    /**
     * 算法进程已经启动。
     */
    PROCESS_STARTED,
    /**
     * 算法进程运行中。
     */
    RUNNING,
    /**
     * 正在保存算法输出制品。
     */
    FINALIZING,
    /**
     * 本次算法执行已经结束。
     */
    COMPLETED
}
