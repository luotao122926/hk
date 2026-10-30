package com.hk.algorithm.domain.enums;

/**
 * 算法执行生命周期状态。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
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
     * 算法进程运行中。
     */
    RUNNING,

    /**
     * 已收到终止请求，等待所属节点停止算法进程。
     */
    TERMINATING,

    /**
     * 正在收口算法执行结果。
     */
    FINALIZING,

    /**
     * 算法进程已经结束，等待输出结果消费。
     */
    RESULT_PENDING,

    /**
     * 正在解析算法输出并处理业务数据。
     */
    RESULT_PROCESSING,

    /**
     * 算法执行和业务结果处理成功。
     */
    SUCCESS,

    /**
     * 算法返回失败状态。
     */
    FAILED,

    /**
     * 算法执行已被终止。
     */
    CANCELLED,

    /**
     * 算法执行超时。
     */
    TIMEOUT,

    /**
     * 算法执行或结果处理异常结束。
     */
    ABNORMAL
}
