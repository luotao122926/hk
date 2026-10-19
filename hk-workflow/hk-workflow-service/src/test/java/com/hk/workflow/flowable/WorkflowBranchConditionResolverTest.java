package com.hk.workflow.flowable;

import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowDisplayType;
import com.hk.workflow.core.enums.WorkflowSourceType;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * 运行时分支必须使用申请发布的字段与流程版本测试。
 *
 * @author hk
 * @date 2026-10-08 15:10:00
 */
class WorkflowBranchConditionResolverTest {

    /**
     * 验证条件来自发布版本且人员标识不使用子串判断。
     */
    @Test
    void shouldEvaluateFrozenVersionAndExactPersonnel() {
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowApplicationDataService data = mock(IWorkflowApplicationDataService.class);
        DelegateExecution execution = mock(DelegateExecution.class);
        when(execution.getVariable("applicationId")).thenReturn("31");
        WorkflowApplication application = new WorkflowApplication();
        application.setId(31L);
        application.setProcessVersionId(41L);
        when(applications.getById("31")).thenReturn(application);
        WorkflowFieldDefinition owner = new WorkflowFieldDefinition("owner", "负责人", WorkflowDataType.STRING,
                WorkflowDisplayType.TEXT, WorkflowSourceType.BUSINESS, "users", true, false, true,
                null, 0, null, null);
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setModelJson("""
                {"nodes":[],"fields":[{"key":"owner","label":"负责人","dataType":"STRING",
                "sourceType":"BUSINESS","sourceKey":"users","multiple":true,"conditionEnabled":true}],
                "edges":[{"source":"branch","target":"approval",
                "condition":{"field":"owner","operator":"CONTAINS","value":"2"}}]}
                """);
        when(processes.getById(41L)).thenReturn(process);
        when(data.readSnapshot(31L)).thenReturn(List.of(new WorkflowDataNode(owner, "FIELD",
                List.of("12"), List.of("12"), List.of())));
        WorkflowBranchConditionResolver resolver = new WorkflowBranchConditionResolver(applications, processes, data);

        assertFalse(resolver.matches(execution, "branch", "approval"));
        when(data.readSnapshot(31L)).thenReturn(List.of(new WorkflowDataNode(owner, "FIELD",
                List.of("2"), List.of("2"), List.of())));
        assertTrue(resolver.matches(execution, "branch", "approval"));
        verify(processes, times(2)).getById(41L);
        verify(data, times(2)).readSnapshot(31L);
    }
}
