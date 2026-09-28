package com.hk.workflow.service.approval;

import com.hk.workflow.service.event.WorkflowEventOutboxService;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.port.WorkflowTaskPort;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 审批动作的申请快照路由测试。
 *
 * @author hk
 * @date 2026-09-24 10:39:25
 */
class WorkflowActionExecutorTest {

    /**
     * 验证审批后的回调目标只取申请创建时冻结的服务名。
     */
    @Test
    void shouldUseFrozenApplicationServiceForCallback() {
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        IWorkflowOperationLogService logs = mock(IWorkflowOperationLogService.class);
        WorkflowEventOutboxService outbox = mock(WorkflowEventOutboxService.class);
        WorkflowTaskPort tasks = mock(WorkflowTaskPort.class);
        WorkflowEngineQueryPort queries = mock(WorkflowEngineQueryPort.class);
        WorkflowNodePolicyService policies = mock(WorkflowNodePolicyService.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(1L);
        application.setRootApplicationId(1L);
        application.setBusinessType("PURCHASE");
        application.setBusinessId("PO-1");
        application.setFormVersionId(2L);
        application.setProcessInstanceId("process-1");
        application.setExtensionService("original-purchase-service");
        application.setVersion(0);
        WorkflowTaskActionCommand command = new WorkflowTaskActionCommand(
                "1", "task-1", WorkflowAction.APPROVE, "action-1", 0, null, null, List.of(), null);
        WorkflowOperator operator = new WorkflowOperator("9", "测试用户", null, "trace-1");
        when(applications.getByIdForUpdate(1L)).thenReturn(application);
        when(logs.insertActionBarrier(eq(application), eq(command), eq(operator), eq("approve")))
                .thenReturn(new WorkflowOperationLog());
        when(queries.findTask("task-1")).thenReturn(
                new WorkflowEngineQueryPort.WorkflowTaskSnapshot("task-1", "process-1", "approve", "9"));
        when(queries.canComplete("task-1", "9")).thenReturn(true);
        when(queries.isProcessRunning("process-1")).thenReturn(false);
        WorkflowActionExecutor executor = new WorkflowActionExecutor(
                applications, logs, outbox, tasks, queries, policies);

        executor.execute(command, operator);

        ArgumentCaptor<WorkflowApplication> saved = ArgumentCaptor.forClass(WorkflowApplication.class);
        verify(outbox).enqueueCompletion(saved.capture(), eq(WorkflowEventType.PROCESS_APPROVED),
                eq("task-1"), eq("9"), eq(WorkflowAction.APPROVE), any());
        assertEquals("original-purchase-service", saved.getValue().getExtensionService());
    }
}
