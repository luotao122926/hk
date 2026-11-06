package com.hk.workflow.core.spi;

import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowValidationResult;

/**
 * 业务流程提交校验器，用于承载业务数据、重复审批等发起前规则。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
public interface WorkflowSubmissionValidator extends WorkflowExtensionHandler {

    /**
     * 校验本次流程提交。
     *
     * @param request 完整工作流提交请求
     * @return 校验结果
     */
    WorkflowValidationResult validate(WorkflowSubmitRequest request);
}
