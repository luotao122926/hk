package com.hk.workflow.core.model;

/**
 * 工作流字段校验错误。
 *
 * @param field   表单字段稳定键
 * @param code    错误编码
 * @param message 错误消息
 * @author hk
 */
public record WorkflowValidationError(String field, String code, String message) {
}
