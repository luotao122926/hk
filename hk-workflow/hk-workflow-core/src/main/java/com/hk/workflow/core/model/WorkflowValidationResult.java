package com.hk.workflow.core.model;

import java.util.List;

/**
 * 工作流校验结果。
 *
 * @param valid  是否通过
 * @param errors 字段错误列表
 * @author hk
 */
public record WorkflowValidationResult(boolean valid, List<WorkflowValidationError> errors) {

    /**
     * 发布错误列表并保持结果一致。
     */
    public WorkflowValidationResult {
        errors = errors == null ? List.of() : List.copyOf(errors);
        if (valid && !errors.isEmpty()) {
            throw new IllegalArgumentException("通过的校验结果不能包含错误");
        }
    }

    /**
     * 创建通过结果。
     *
     * @return 通过结果
     */
    public static WorkflowValidationResult success() {
        return new WorkflowValidationResult(true, List.of());
    }

    /**
     * 创建失败结果。
     *
     * @param errors 错误列表
     * @return 失败结果
     */
    public static WorkflowValidationResult failure(List<WorkflowValidationError> errors) {
        if (errors == null || errors.isEmpty()) {
            throw new IllegalArgumentException("失败的校验结果必须包含错误");
        }
        return new WorkflowValidationResult(false, errors);
    }
}
