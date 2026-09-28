package com.hk.workflow.flowable;

import com.hk.workflow.service.approval.WorkflowNodePolicyService;
import com.hk.workflow.service.assignee.WorkflowAssigneeResolutionService;
import com.hk.workflow.service.notification.WorkflowNotificationPublisher;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.notification.WorkflowNotificationMessage;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.flowable.task.service.delegate.DelegateTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Flowable 任务审批人分配与节点进入通知测试。
 *
 * @author hk
 * @date 2026-09-24 13:00:00
 */
class WorkflowTaskAssignmentListenerTest {

    /**
     * 验证任务创建后向实际审批人发送一次节点进入通知。
     */
    @Test
    void shouldPublishEnterNotificationToResolvedUsers() {
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        WorkflowAssigneeResolutionService resolutionService = mock(WorkflowAssigneeResolutionService.class);
        WorkflowNodePolicyService nodePolicyService = mock(WorkflowNodePolicyService.class);
        WorkflowNotificationPublisher publisher = mock(WorkflowNotificationPublisher.class);
        DelegateTask task = mock(DelegateTask.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(100L);
        application.setTitle("采购审批");

        when(task.getVariable("applicationId")).thenReturn("100");
        when(task.getTaskDefinitionKey()).thenReturn("department-manager");
        when(task.getProcessInstanceId()).thenReturn("process-100");
        when(task.getId()).thenReturn("task-100");
        when(resolutionService.resolve("100", "department-manager")).thenReturn(List.of("9"));
        when(applicationService.getById(100L)).thenReturn(application);
        when(nodePolicyService.resolveEnterNotificationChannels(application, "department-manager"))
                .thenReturn(Optional.of(Set.of("MAIL")));
        WorkflowTaskAssignmentListener listener = new WorkflowTaskAssignmentListener(
                applicationService, resolutionService, nodePolicyService, publisher);

        listener.notify(task);

        verify(task).setAssignee("9");
        ArgumentCaptor<WorkflowNotificationMessage> message =
                ArgumentCaptor.forClass(WorkflowNotificationMessage.class);
        verify(publisher).publish(message.capture());
        assertEquals("TASK_CREATED:process-100:task-100", message.getValue().eventId());
        assertEquals("TASK_CREATED", message.getValue().notificationType());
        assertEquals(List.of("9"), message.getValue().receiverIds());
        assertEquals(Set.of("MAIL"), message.getValue().channels());
    }

    /**
     * 验证通知策略读取失败不会回滚已经完成的任务审批人分配。
     */
    @Test
    void shouldKeepAssignmentWhenNotificationFails() {
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        WorkflowAssigneeResolutionService resolutionService = mock(WorkflowAssigneeResolutionService.class);
        WorkflowNodePolicyService nodePolicyService = mock(WorkflowNodePolicyService.class);
        WorkflowNotificationPublisher publisher = mock(WorkflowNotificationPublisher.class);
        DelegateTask task = mock(DelegateTask.class);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(100L);
        when(task.getVariable("applicationId")).thenReturn("100");
        when(task.getTaskDefinitionKey()).thenReturn("department-manager");
        when(task.getId()).thenReturn("task-100");
        when(resolutionService.resolve("100", "department-manager")).thenReturn(List.of("9"));
        when(applicationService.getById(100L)).thenReturn(application);
        when(nodePolicyService.resolveEnterNotificationChannels(application, "department-manager"))
                .thenThrow(new IllegalStateException("notification unavailable"));
        WorkflowTaskAssignmentListener listener = new WorkflowTaskAssignmentListener(
                applicationService, resolutionService, nodePolicyService, publisher);

        assertDoesNotThrow(() -> listener.notify(task));

        verify(task).setAssignee("9");
    }
}
