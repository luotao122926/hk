package com.hk.workflow.service.event;

import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * 工作流结束回调记录服务测试。
 *
 * @author hk
 * @date 2026-09-24 14:30:00
 */
class WorkflowEventOutboxServiceTest {

    private IWorkflowEventOutboxService persistenceService;
    private WorkflowOutboxDispatchService dispatchService;
    private WorkflowEventOutboxService outboxService;

    /**
     * 创建 Outbox 服务测试上下文。
     */
    @BeforeEach
    void setUp() {
        persistenceService = mock(IWorkflowEventOutboxService.class);
        dispatchService = mock(WorkflowOutboxDispatchService.class);
        outboxService = new WorkflowEventOutboxService(persistenceService, dispatchService);
    }

    /**
     * 验证流程结束时保存回调记录并立即触发投递。
     */
    @Test
    void shouldEnqueueCompletionWithFrozenTargetAndDispatch() {
        WorkflowApplication application = new WorkflowApplication();
        application.setId(20L);
        application.setRootApplicationId(20L);
        application.setBusinessType("PURCHASE");
        application.setBusinessId("PO-20");
        application.setFormVersionId(30L);
        application.setProcessInstanceId("process-20");
        application.setExtensionService("purchase-service");

        outboxService.enqueueCompletion(application, WorkflowEventType.PROCESS_APPROVED,
                "task-20", "9", null, Map.of());

        ArgumentCaptor<WorkflowEventOutbox> record = ArgumentCaptor.forClass(WorkflowEventOutbox.class);
        verify(persistenceService).saveEvent(record.capture());
        assertEquals(1L, record.getValue().getSeq());
        assertEquals("purchase-service", record.getValue().getTargetService());
        assertEquals("PROCESS_APPROVED", record.getValue().getEventType());
        assertEquals(WorkflowOutboxStatus.PENDING.name(), record.getValue().getStatus());
        verify(dispatchService).dispatch(record.getValue());
    }

    /**
     * 验证非终态事件不会被错误创建。
     */
    @Test
    void shouldRejectNonCompletionEvent() {
        WorkflowApplication application = new WorkflowApplication();

        org.junit.jupiter.api.Assertions.assertThrows(
                RuntimeException.class,
                () -> outboxService.enqueueCompletion(application, WorkflowEventType.TASK_COMPLETED,
                        "task-20", "9", null, Map.of()));

        verify(persistenceService, never()).saveEvent(any());
    }
}
