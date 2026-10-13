package com.hk.workflow.service.impl;

import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.flowable.FlowableQueryAdapter;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowTaskSnapshot;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 工作流申请业务实现的详情和查看资格回归测试。
 *
 * @author hk
 * @date 2026-10-13 14:37:26
 */
class WorkflowApplicationServiceImplTest {

    /**
     * 验证办理人去重批量查询、用户账号展示和未分配任务，并保留原始分配标识。
     */
    @Test
    void shouldResolveUserNamesInOneBatchAndPreserveAssigneeIds() {
        WorkflowApplicationMapper applications = mock(WorkflowApplicationMapper.class);
        IWorkflowApplicationDataService dataService = mock(IWorkflowApplicationDataService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowOperationLogService logs = mock(IWorkflowOperationLogService.class);
        FlowableQueryAdapter engine = mock(FlowableQueryAdapter.class);
        OrganizationDirectoryPort directory = mock(OrganizationDirectoryPort.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setProcessVersionId(40L);
        application.setProcessInstanceId("instance");
        application.setStatus("APPROVING");
        application.setApplicantId("applicant");
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(40L);
        when(applications.selectById(20L)).thenReturn(application);
        when(dataService.readSnapshot(20L)).thenReturn(List.of());
        process.setModelJson("{\"nodes\":[],\"edges\":[],\"fields\":[]}");
        when(processes.getById(40L)).thenReturn(process);
        when(logs.selectTimeline(20L)).thenReturn(List.of());
        when(engine.findTasks("instance")).thenReturn(List.of(
                new WorkflowTaskSnapshot("one", "instance", "approval", "100"),
                new WorkflowTaskSnapshot("two", "instance", "approval", "100"),
                new WorkflowTaskSnapshot("three", "instance", "approval", "999"),
                new WorkflowTaskSnapshot("four", "instance", "approval", null)));
        when(directory.resolve(any())).thenReturn(List.of(
                new OrganizationDirectoryPort.OrganizationUser("100", "luogu", "用户昵称", null)));
        WorkflowApplicationServiceImpl service = new WorkflowApplicationServiceImpl(
                dataService, processes, logs, engine, directory);
        ReflectionTestUtils.setField(service, "baseMapper", applications);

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

        ServiceException denied = assertThrows(ServiceException.class,
                () -> service.detail(20L, "other", false, null));
        assertEquals("当前用户无权查看该工作流申请", denied.getMessage());
        when(applications.selectById(20L)).thenReturn(null);
        ServiceException missing = assertThrows(ServiceException.class,
                () -> service.detail(20L, "applicant", false, null));
        assertEquals("工作流申请不存在", missing.getMessage());
    }

    /**
     * 验证无查看权限时不会读取申请字段数据。
     */
    @Test
    void shouldRejectUnrelatedUserBeforeReadingFieldData() {
        WorkflowApplicationMapper mapper = mock(WorkflowApplicationMapper.class);
        IWorkflowApplicationDataService data = mock(IWorkflowApplicationDataService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowOperationLogService logs = mock(IWorkflowOperationLogService.class);
        FlowableQueryAdapter engine = mock(FlowableQueryAdapter.class);
        OrganizationDirectoryPort directory = mock(OrganizationDirectoryPort.class);
        WorkflowApplicationServiceImpl service = new WorkflowApplicationServiceImpl(
                data, processes, logs, engine, directory);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setApplicantId("applicant");
        application.setProcessVersionId(40L);
        when(mapper.selectById(20L)).thenReturn(application);
        when(logs.selectTimeline(20L)).thenReturn(List.of());

        ServiceException denied = assertThrows(ServiceException.class,
                () -> service.detail(20L, "other", false, null));

        assertEquals("当前用户无权查看该工作流申请", denied.getMessage());
        verifyNoInteractions(data, directory, engine);
    }
}
