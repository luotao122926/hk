package com.hk.workflow.core.spi;

import com.hk.workflow.core.context.WorkflowValidationContext;
import com.hk.workflow.core.model.WorkflowValidationResult;

/**
 * 业务流程提交校验器，用于承载业务数据、重复审批等发起前规则。
 *
 * @author hk
 * @date 2026-09-22 14:40:00
 */
public interface WorkflowSubmissionValidator extends WorkflowExtensionHandler {

    /**
     * 校验本次流程提交。
     *
     * @param context 提交校验上下文
     * @return 校验结果
     */
    WorkflowValidationResult validate(WorkflowValidationContext context);
}
