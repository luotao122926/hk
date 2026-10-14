package com.hk.workflow.service.impl;

import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.flowable.FlowableQueryAdapter;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowTaskSnapshot;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.workflow.domain.vo.WorkflowOperationLogVO;
import com.hk.workflow.domain.vo.WorkflowApprovalPathVO.NodeState;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowActivitySnapshot;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import org.springframework.dao.DuplicateKeyException;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doReturn;
import com.alibaba.fastjson2.JSON;

/**
 * 工作流申请业务实现的详情和查看资格回归测试。
 *
 * @author hk
 * @date 2026-10-13 14:37:26
 */
class WorkflowApplicationServiceImplTest {

    /**
     * 验证请求幂等冲突转换为事务控制异常。
     */
    @Test
    void shouldIdentifyDuplicateRequest() {
        WorkflowApplicationServiceImpl service = spy(new WorkflowApplicationServiceImpl(
                null, null, null, null, null));
        WorkflowApplication application = new WorkflowApplication();
        application.setRequestId("request-1");
        DuplicateKeyException duplicate = new DuplicateKeyException("duplicate request");
        doThrow(duplicate).when(service).save(application);
        doReturn(new WorkflowApplication()).when(service).getByRequestId("request-1");

        DuplicateRequestIdException error = assertThrows(DuplicateRequestIdException.class,
                () -> service.saveSubmission(application));

        assertSame(duplicate, error.getCause());
    }

    /**
     * 验证非请求幂等的唯一键冲突原样抛出，不返回其他申请。
     */
    @Test
    void shouldPreserveUnrelatedUniqueKeyFailure() {
        WorkflowApplicationServiceImpl service = spy(new WorkflowApplicationServiceImpl(
                null, null, null, null, null));
        WorkflowApplication application = new WorkflowApplication();
        application.setRequestId("request-1");
        DuplicateKeyException duplicate = new DuplicateKeyException("duplicate primary key");
        doThrow(duplicate).when(service).save(application);
        doReturn(null).when(service).getByRequestId("request-1");

        assertSame(duplicate, assertThrows(DuplicateKeyException.class,
                () -> service.saveSubmission(application)));
    }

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
        when(engine.findActivityHistory("instance")).thenReturn(List.of());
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

    /**
     * 验证审批节点摘要使用申请冻结版本，并优先标记当前会签节点。
     */
    @Test
    void shouldReturnFrozenApprovalPathWithActualActivityStates() {
        WorkflowApplicationMapper mapper = mock(WorkflowApplicationMapper.class);
        IWorkflowApplicationDataService data = mock(IWorkflowApplicationDataService.class);
        IWorkflowProcessVersionService processes = mock(IWorkflowProcessVersionService.class);
        IWorkflowOperationLogService logs = mock(IWorkflowOperationLogService.class);
        FlowableQueryAdapter engine = mock(FlowableQueryAdapter.class);
        OrganizationDirectoryPort directory = mock(OrganizationDirectoryPort.class);
        WorkflowApplicationServiceImpl service = new WorkflowApplicationServiceImpl(data, processes, logs, engine, directory);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setApplicantId("applicant");
        application.setStatus("APPROVING");
        application.setProcessVersionId(40L);
        application.setProcessInstanceId("instance");
        WorkflowProcessVersion process = new WorkflowProcessVersion();
        process.setId(40L);
        process.setVersionNo(1);
        process.setVersionStatus("SUPERSEDED");
        process.setModelJson("""
                {"nodes":[
                  {"nodeId":"start","nodeType":"START","label":"申请人"},
                  {"nodeId":"split","nodeType":"CONDITION","label":"金额判断","gatewayRole":"SPLIT","joinNodeId":"join"},
                  {"nodeId":"route1","nodeType":"CONDITION","label":"大额","gatewayRole":"ROUTE"},
                  {"nodeId":"route2","nodeType":"CONDITION","label":"普通","gatewayRole":"ROUTE"},
                  {"nodeId":"approval","nodeType":"COUNTERSIGN","label":"会签","position":{"x":120,"y":240},
                    "assigneeRuleParams":{"userIds":["100"]},"fieldPermissions":{"secret":"HIDDEN"}},
                  {"nodeId":"join","nodeType":"CONDITION","label":"汇合","gatewayRole":"JOIN"},
                  {"nodeId":"end","nodeType":"END","label":"结束"}],
                 "edges":[{"source":"start","target":"split"},
                   {"source":"split","target":"route1","condition":{"field":"secret","value":123}},
                   {"source":"split","target":"route2"},{"source":"route1","target":"approval"},
                   {"source":"approval","target":"join"},{"source":"route2","target":"join"},
                   {"source":"join","target":"end"}]}
                """);
        when(mapper.selectById(20L)).thenReturn(application);
        when(processes.getById(40L)).thenReturn(process);
        WorkflowOperationLogVO pastAction = new WorkflowOperationLogVO();
        pastAction.setNodeCode("approval");
        pastAction.setOperatorId("previous-user");
        pastAction.setOperatorName("已办人员");
        pastAction.setAction("TRANSFER");
        when(logs.selectTimeline(20L)).thenReturn(List.of(pastAction));
        when(data.readSnapshot(20L)).thenReturn(List.of());
        when(engine.findTasks("instance")).thenReturn(List.of(
                new WorkflowTaskSnapshot("task", "instance", "approval", "100")));
        when(engine.findActivityHistory("instance")).thenReturn(List.of(
                new WorkflowActivitySnapshot("start", true), new WorkflowActivitySnapshot("split", true),
                new WorkflowActivitySnapshot("route1", true), new WorkflowActivitySnapshot("approval", true),
                new WorkflowActivitySnapshot("approval", false)));
        when(directory.resolve(any())).thenReturn(List.of(
                new OrganizationDirectoryPort.OrganizationUser("100", "luogu", null, null)));

        WorkflowApplicationDetailVO detail = service.detail(20L, "applicant", false, null);

        assertEquals(1, detail.processVersionNo());
        assertEquals(1, detail.approvalPath().nodes().size());
        assertEquals(NodeState.CURRENT, detail.approvalPath().nodes().get(0).state());
        assertEquals("会签", detail.approvalPath().nodes().get(0).approvalType());
        assertEquals(List.of("已办人员", "luogu"), detail.approvalPath().nodes().get(0).participants());
        String pathJson = JSON.toJSONString(detail.approvalPath());
        assertFalse(pathJson.contains("secret"));
        assertFalse(pathJson.contains("userIds"));
        assertFalse(pathJson.contains("edges"));
        verify(processes).getById(40L);
        verifyNoMoreInteractions(processes);
        assertEquals(1, service.detail(20L, "previous-user", false, null).approvalPath().nodes().size());
        when(engine.canComplete("task", "100")).thenReturn(true);
        assertEquals(NodeState.CURRENT, service.detail(20L, "100", false, "task").approvalPath().nodes().get(0).state());

        application.setStatus("APPROVED");
        when(engine.findTasks("instance")).thenReturn(List.of());
        when(engine.findActivityHistory("instance")).thenReturn(List.of(
                new WorkflowActivitySnapshot("start", true), new WorkflowActivitySnapshot("approval", true),
                new WorkflowActivitySnapshot("end", true)));
        WorkflowApplicationDetailVO finished = service.detail(20L, "applicant", false, null);
        assertEquals(NodeState.VISITED, finished.approvalPath().nodes().get(0).state());
        assertFalse(finished.approvalPath().nodes().stream().anyMatch(node -> node.state() == NodeState.CURRENT));
    }
}
