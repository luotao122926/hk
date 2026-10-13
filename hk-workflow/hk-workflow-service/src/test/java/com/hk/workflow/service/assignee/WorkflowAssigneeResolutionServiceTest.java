package com.hk.workflow.service.assignee;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import com.hk.workflow.domain.assignee.ApprovalRuleContext;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.flowable.common.engine.api.variable.VariableContainer;
import org.flowable.common.engine.impl.el.DefaultExpressionManager;
import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 会签表达式直接调用审批人解析服务的测试。
 *
 * @author hk
 * @date 2026-10-13 14:16:09
 */
class WorkflowAssigneeResolutionServiceTest {

    /**
     * 验证会签表达式直接调用解析服务，并按发布版本解析数字或字符串申请标识。
     */
    @Test
    void shouldResolveCountersignExpressionUsingApplicationId() {
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        ApprovalAssigneeRuleRegistry rules = mock(ApprovalAssigneeRuleRegistry.class);
        IWorkflowApplicationDataService data = mock(IWorkflowApplicationDataService.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setProcessVersionId(40L);
        application.setApplicantId("9");
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setModelJson("""
                {"nodes":[{"nodeId":"joint","nodeType":"COUNTERSIGN",
                "assigneeRuleCode":"SPECIFIED_USERS",
                "assigneeRuleParams":{"userIds":["100","200"]}}],"edges":[]}
                """);
        when(applications.getById(20L)).thenReturn(application);
        when(processes.getById(40L)).thenReturn(process);
        when(data.readSnapshot(20L)).thenReturn(List.of());
        List<String> assignees = List.of("100", "200");
        Map<String, Object> parameters = Map.of("userIds", assignees);
        when(rules.resolve(eq(ApprovalRuleCode.SPECIFIED_USERS), any(), eq(parameters)))
                .thenReturn(assignees);

        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(WorkflowAssigneeResolutionService.class,
                    () -> new WorkflowAssigneeResolutionService(applications, processes, rules, data));
            context.refresh();
            Object service = context.getBean("workflowAssigneeResolutionService");
            assertEquals(1, context.getBeansOfType(WorkflowAssigneeResolutionService.class).size());
            DelegateExecution execution = mock(DelegateExecution.class);
            DefaultExpressionManager expressions = new DefaultExpressionManager(Map.of(
                    "workflowAssigneeResolutionService", service,
                    "execution", execution));
            for (Object applicationId : List.of(20L, "20")) {
                when(execution.getVariable("applicationId")).thenReturn(applicationId);
                assertEquals(assignees, expressions.createExpression(
                        "${workflowAssigneeResolutionService.resolve(execution.getVariable('applicationId'), 'joint')}")
                        .getValue(VariableContainer.empty()));
            }
        }

        verify(applications, times(2)).getById(20L);
        verify(processes, times(2)).getById(40L);
        ArgumentCaptor<ApprovalRuleContext> ruleContext = ArgumentCaptor.forClass(ApprovalRuleContext.class);
        verify(rules, times(2)).resolve(eq(ApprovalRuleCode.SPECIFIED_USERS), ruleContext.capture(), eq(parameters));
        for (ApprovalRuleContext value : ruleContext.getAllValues()) {
            assertEquals("20", value.applicationId());
            assertEquals("9", value.applicantId());
        }
    }
}
