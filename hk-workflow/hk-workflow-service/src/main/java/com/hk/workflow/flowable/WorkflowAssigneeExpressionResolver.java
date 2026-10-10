package com.hk.workflow.flowable;

import com.hk.workflow.service.assignee.WorkflowAssigneeResolutionService;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Flowable 会签多实例集合表达式解析器。
 *
 * @author hk
 */
@Component("workflowAssigneeExpressionResolver")
public class WorkflowAssigneeExpressionResolver {

    private final WorkflowAssigneeResolutionService resolutionService;

    /**
     * @param resolutionService 审批人解析服务
     */
    public WorkflowAssigneeExpressionResolver(WorkflowAssigneeResolutionService resolutionService) {
        this.resolutionService = resolutionService;
    }

    /**
     * 解析会签实例审批人集合。
     *
     * @param execution Flowable 执行上下文
     * @param nodeCode  节点编码
     * @return 审批人标识
     */
    public List<String> resolveUsers(DelegateExecution execution, String nodeCode) {
        return resolutionService.resolve(String.valueOf(execution.getVariable("applicationId")), nodeCode);
    }
}
