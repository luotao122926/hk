package com.hk.workflow.core.error;

import com.hk.workflow.core.model.WorkflowValidationError;

import java.util.List;

/**
 * 工作流扩展校验失败异常。
 *
 * @author hk
 */
public class WorkflowValidationException extends RuntimeException {

    /**
     * 校验错误列表。
     */
    private final List<WorkflowValidationError> errors;

    /**
     * 创建校验失败异常。
     *
     * @param message 异常消息
     * @param errors  校验错误列表
     */
    public WorkflowValidationException(String message, List<WorkflowValidationError> errors) {
        super(message);
        this.errors = errors == null ? List.of() : List.copyOf(errors);
    }

    /**
     * 获取校验错误列表。
     *
     * @return 校验错误列表
     */
    public List<WorkflowValidationError> getErrors() {
        return errors;
    }
}
