package com.hk.workflow.service.query;

import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * 申请详情当前任务的用户名展示回归测试。
 *
 * @author hk
 * @date 2026-10-09 10:20:43
 */
class WorkflowApplicationDetailServiceTest {

    /**
     * 验证办理人去重批量查询、用户账号展示和未分配任务，并保留原始分配标识。
     */
    @Test
    void shouldResolveUserNamesInOneBatchAndPreserveAssigneeIds() {
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        IWorkflowFormVersionService forms = mock(IWorkflowFormVersionService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowOperationLogService logs = mock(IWorkflowOperationLogService.class);
        WorkflowEngineQueryPort engine = mock(WorkflowEngineQueryPort.class);
        OrganizationDirectoryPort directory = mock(OrganizationDirectoryPort.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setFormVersionId(30L);
        application.setProcessVersionId(40L);
        application.setProcessInstanceId("instance");
        application.setStatus("APPROVING");
        application.setApplicantId("applicant");
        WorkflowFormVersion form = new WorkflowFormVersion();
        form.setId(30L);
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(40L);
        when(applications.getById(20L)).thenReturn(application);
        when(forms.getById(30L)).thenReturn(form);
        when(processes.getById(40L)).thenReturn(process);
        when(logs.selectTimeline(20L)).thenReturn(List.of());
        when(engine.findTasks("instance")).thenReturn(List.of(
                new WorkflowEngineQueryPort.WorkflowTaskSnapshot("one", "instance", "approval", "100"),
                new WorkflowEngineQueryPort.WorkflowTaskSnapshot("two", "instance", "approval", "100"),
                new WorkflowEngineQueryPort.WorkflowTaskSnapshot("three", "instance", "approval", "999"),
                new WorkflowEngineQueryPort.WorkflowTaskSnapshot("four", "instance", "approval", null)));
        when(directory.resolve(any())).thenReturn(List.of(
                new OrganizationDirectoryPort.OrganizationUser("100", "luogu", "用户昵称", null)));
        WorkflowApplicationDetailService service = new WorkflowApplicationDetailService(
                applications, forms, processes, logs, engine, directory);

        WorkflowApplicationDetailVO detail = service.detail(20L, "applicant", false, null);

        assertEquals("100", detail.currentTasks().get(0).assignee());
        assertEquals("luogu", detail.currentTasks().get(0).assigneeName());
        assertEquals("luogu", detail.currentTasks().get(1).assigneeName());
        assertEquals("999", detail.currentTasks().get(2).assignee());
        assertNull(detail.currentTasks().get(2).assigneeName());
        assertNull(detail.currentTasks().get(3).assignee());
        assertNull(detail.currentTasks().get(3).assigneeName());
        ArgumentCaptor<OrganizationDirectoryPort.OrganizationQuery> query =
                ArgumentCaptor.forClass(OrganizationDirectoryPort.OrganizationQuery.class);
        verify(directory).resolve(query.capture());
        assertEquals("USERS", query.getValue().queryType());
        assertEquals(List.of("100", "999"), query.getValue().userIds());
        verifyNoMoreInteractions(directory);

        assertNull(detail.actionableTaskId());
        assertEquals(List.of(), detail.availableActions());
        process.setModelJson("{\"nodes\":[{\"nodeId\":\"approval\",\"nodeType\":\"APPROVAL\"}],\"edges\":[]}");
        when(engine.canComplete("one", "100")).thenReturn(true);
        when(engine.canComplete("two", "100")).thenReturn(true);
        WorkflowApplicationDetailVO luogu = service.detail(20L, "100", false, null);
        assertEquals("one", luogu.actionableTaskId());
        assertEquals(true, luogu.availableActions().contains(WorkflowAction.APPROVE));
        WorkflowApplicationDetailVO selectedTask = service.detail(20L, "100", false, "two");
        assertEquals("two", selectedTask.actionableTaskId());
        WorkflowApplicationDetailVO administrator = service.detail(20L, "admin", true, null);
        assertNull(administrator.actionableTaskId());
        assertEquals(List.of(), administrator.availableActions());
    }
}
