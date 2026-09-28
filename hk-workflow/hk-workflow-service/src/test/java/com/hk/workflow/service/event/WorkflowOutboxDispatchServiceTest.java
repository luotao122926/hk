package com.hk.workflow.service.event;

import com.alibaba.fastjson2.JSON;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.port.WorkflowCallbackInvoker;
import com.hk.workflow.config.WorkflowOutboxProperties;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 工作流 Outbox 投递路由测试。
 *
 * @author hk
 * @date 2026-09-23 12:16:54
 */
class WorkflowOutboxDispatchServiceTest {

    /**
     * 验证流程结束事件直接投递给业务扩展服务。
     */
    @Test
    void shouldDispatchWorkflowCallback() {
        IWorkflowEventOutboxService persistenceService = mock(IWorkflowEventOutboxService.class);
        WorkflowCallbackInvoker callbackInvoker = mock(WorkflowCallbackInvoker.class);
        WorkflowOutboxProperties properties = new WorkflowOutboxProperties();
        WorkflowEvent event = new WorkflowEvent(
                "event-1", WorkflowEventType.PROCESS_APPROVED, 1, Instant.now(), 1,
                "20", "20", "PURCHASE", "purchase-1", "10", "process-1",
                null, "100", null, Map.of());
        WorkflowEventOutbox record = new WorkflowEventOutbox();
        record.setId(30L);
        record.setEventId("event-1");
        record.setStatus(WorkflowOutboxStatus.PENDING.name());
        record.setRetryCount(0);
        record.setTargetService("purchase-service");
        record.setPayloadJson(JSON.toJSONString(event));
        when(persistenceService.claimForDispatch(any())).thenReturn(true);
        doAnswer(invocation -> {
            record.setStatus(WorkflowOutboxStatus.COMPLETED.name());
            return null;
        }).when(persistenceService).markCompleted(record);
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.success());
        WorkflowOutboxDispatchService service = new WorkflowOutboxDispatchService(
                callbackInvoker, persistenceService, properties);

        service.dispatch(record);

        verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        verify(persistenceService).markCompleted(record);
        org.junit.jupiter.api.Assertions.assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getStatus());
    }

    /**
     * 验证回调失败后保留可人工重试状态和失败原因。
     */
    @Test
    void shouldKeepRetryableFailureForManualRetry() {
        IWorkflowEventOutboxService persistenceService = mock(IWorkflowEventOutboxService.class);
        WorkflowCallbackInvoker callbackInvoker = mock(WorkflowCallbackInvoker.class);
        WorkflowOutboxProperties properties = new WorkflowOutboxProperties();
        WorkflowEvent event = new WorkflowEvent(
                "event-2", WorkflowEventType.PROCESS_REJECTED, 1, Instant.now(), 1,
                "21", "21", "PURCHASE", "purchase-2", "10", "process-2",
                null, "100", null, Map.of());
        WorkflowEventOutbox record = new WorkflowEventOutbox();
        record.setId(31L);
        record.setEventId("event-2");
        record.setStatus(WorkflowOutboxStatus.PENDING.name());
        record.setRetryCount(0);
        record.setTargetService("purchase-service");
        record.setPayloadJson(JSON.toJSONString(event));
        when(persistenceService.claimForDispatch(any())).thenReturn(true);
        doAnswer(invocation -> {
            record.setRetryCount(invocation.getArgument(1));
            record.setStatus(((WorkflowOutboxStatus) invocation.getArgument(2)).name());
            record.setLastError(invocation.getArgument(3));
            return null;
        }).when(persistenceService).markFailed(eq(record), any(Integer.class),
                any(WorkflowOutboxStatus.class), any(String.class));
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.retryableFailure("temporary"));
        WorkflowOutboxDispatchService service = new WorkflowOutboxDispatchService(
                callbackInvoker, persistenceService, properties);

        service.dispatch(record);

        verify(persistenceService).markFailed(eq(record), eq(1),
                eq(WorkflowOutboxStatus.RETRY), eq("temporary"));
        org.junit.jupiter.api.Assertions.assertEquals(WorkflowOutboxStatus.RETRY.name(), record.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(1, record.getRetryCount());
        org.junit.jupiter.api.Assertions.assertEquals("temporary", record.getLastError());
    }

    /**
     * 验证服务中断后可人工恢复处于处理中的回调事件。
     */
    @Test
    void shouldRecoverInterruptedProcessingCallback() {
        IWorkflowEventOutboxService persistenceService = mock(IWorkflowEventOutboxService.class);
        WorkflowCallbackInvoker callbackInvoker = mock(WorkflowCallbackInvoker.class);
        WorkflowOutboxProperties properties = new WorkflowOutboxProperties();
        WorkflowEvent event = new WorkflowEvent(
                "event-3", WorkflowEventType.PROCESS_APPROVED, 1, Instant.now(), 1,
                "22", "22", "PURCHASE", "purchase-3", "10", "process-3",
                null, "100", null, Map.of());
        WorkflowEventOutbox record = new WorkflowEventOutbox();
        record.setId(32L);
        record.setEventId("event-3");
        record.setStatus(WorkflowOutboxStatus.PROCESSING.name());
        record.setRetryCount(0);
        record.setTargetService("purchase-service");
        record.setPayloadJson(JSON.toJSONString(event));
        when(persistenceService.claimForDispatch(any())).thenReturn(true);
        doAnswer(invocation -> {
            record.setStatus(WorkflowOutboxStatus.COMPLETED.name());
            return null;
        }).when(persistenceService).markCompleted(record);
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.success());
        WorkflowOutboxDispatchService service = new WorkflowOutboxDispatchService(
                callbackInvoker, persistenceService, properties);

        service.dispatch(record);

        verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        org.junit.jupiter.api.Assertions.assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getStatus());
    }

    /**
     * 验证关闭重试后首次回调仍执行，但失败事件不允许再次投递。
     */
    @Test
    void shouldDisableRetryWithoutDisablingInitialCallback() {
        IWorkflowEventOutboxService persistenceService = mock(IWorkflowEventOutboxService.class);
        WorkflowCallbackInvoker callbackInvoker = mock(WorkflowCallbackInvoker.class);
        WorkflowOutboxProperties properties = new WorkflowOutboxProperties();
        properties.setEnabledRetry(false);
        WorkflowEvent event = new WorkflowEvent(
                "event-4", WorkflowEventType.PROCESS_APPROVED, 1, Instant.now(), 1,
                "23", "23", "PURCHASE", "purchase-4", "10", "process-4",
                null, "100", null, Map.of());
        WorkflowEventOutbox record = new WorkflowEventOutbox();
        record.setId(33L);
        record.setEventId("event-4");
        record.setStatus(WorkflowOutboxStatus.PENDING.name());
        record.setRetryCount(0);
        record.setTargetService("purchase-service");
        record.setPayloadJson(JSON.toJSONString(event));
        when(persistenceService.claimForDispatch(any())).thenReturn(true);
        doAnswer(invocation -> {
            record.setRetryCount(invocation.getArgument(1));
            record.setStatus(((WorkflowOutboxStatus) invocation.getArgument(2)).name());
            record.setLastError(invocation.getArgument(3));
            return null;
        }).when(persistenceService).markFailed(eq(record), any(Integer.class),
                any(WorkflowOutboxStatus.class), any(String.class));
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.retryableFailure("temporary"));
        WorkflowOutboxDispatchService service = new WorkflowOutboxDispatchService(
                callbackInvoker, persistenceService, properties);

        service.dispatch(record);
        service.dispatch(record);

        verify(callbackInvoker, times(1))
                .handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        org.junit.jupiter.api.Assertions.assertEquals(WorkflowOutboxStatus.DEAD.name(), record.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(1, record.getRetryCount());
    }
}
