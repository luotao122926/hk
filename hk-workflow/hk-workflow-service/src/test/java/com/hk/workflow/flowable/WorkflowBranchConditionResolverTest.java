package com.hk.workflow.flowable;

import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 运行时分支必须使用申请冻结的表单与流程版本测试。
 *
 * @author hk
 * @date 2026-10-08 15:10:00
 */
class WorkflowBranchConditionResolverTest {

    /**
     * 验证条件来自冻结版本且人员标识不使用子串判断。
     */
    @Test
    void shouldEvaluateFrozenVersionAndExactPersonnel() {
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowFormVersionService forms = mock(IWorkflowFormVersionService.class);
        DelegateExecution execution = mock(DelegateExecution.class);
        when(execution.getVariable("applicationId")).thenReturn("31");
        WorkflowApplication application = new WorkflowApplication();
        application.setProcessVersionId(41L);
        application.setFormVersionId(51L);
        application.setDataJson("{\"owner\":\"12\"}");
        when(applications.getById("31")).thenReturn(application);
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setModelJson("""
                {"nodes":[],"edges":[{"source":"branch","target":"approval",
                "condition":{"field":"owner","operator":"CONTAINS","value":"2"}}]}
                """);
        when(processes.getById(41L)).thenReturn(process);
        WorkflowFormVersion form = new WorkflowFormVersion();
        form.setFormSchemaJson("{\"fields\":[{\"key\":\"owner\",\"dataType\":\"API\",\"component\":\"user\"}]}");
        when(forms.getById(51L)).thenReturn(form);
        WorkflowBranchConditionResolver resolver = new WorkflowBranchConditionResolver(applications, processes, forms);

        assertFalse(resolver.matches(execution, "branch", "approval"));
        application.setDataJson("{\"owner\":\"2\"}");
        assertTrue(resolver.matches(execution, "branch", "approval"));
        verify(processes, times(2)).getById(41L);
        verify(forms, times(2)).getById(51L);
    }
}
