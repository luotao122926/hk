package com.hk.workflow.core.model;

import com.hk.workflow.core.enums.WorkflowCallbackResultType;

/**
 * 业务回调对完整事件的整体处理结果。
 *
 * @param type    结果类型
 * @param message 结果说明
 * @author hk
 */
public record WorkflowCallbackResult(WorkflowCallbackResultType type, String message) {

    /**
     * 创建成功结果。
     *
     * @return 成功结果
     */
    public static WorkflowCallbackResult success() {
        return new WorkflowCallbackResult(WorkflowCallbackResultType.SUCCESS, null);
    }

    /**
     * 创建可重试失败结果。
     *
     * @param message 失败说明
     * @return 可重试结果
     */
    public static WorkflowCallbackResult retryableFailure(String message) {
        return new WorkflowCallbackResult(WorkflowCallbackResultType.RETRYABLE_FAILURE, message);
    }

    /**
     * 创建不可重试失败结果。
     *
     * @param message 失败说明
     * @return 不可重试结果
     */
    public static WorkflowCallbackResult nonRetryableFailure(String message) {
        return new WorkflowCallbackResult(WorkflowCallbackResultType.NON_RETRYABLE_FAILURE, message);
    }
}
