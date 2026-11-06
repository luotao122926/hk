package com.hk.workflow.core.enums;

/**
 * 工作流回调处理结果类型。
 *
 * @author hk
 */
public enum WorkflowCallbackResultType {
    /**
     * 处理成功。
     */
    SUCCESS,
    /**
     * 可重试失败。
     */
    RETRYABLE_FAILURE,
    /**
     * 不可重试失败。
     */
    NON_RETRYABLE_FAILURE
}
