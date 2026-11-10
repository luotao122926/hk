package com.hk.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.config.WorkflowOutboxProperties;
import com.hk.workflow.convert.WorkflowEventOutboxConvert;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.port.WorkflowCallbackInvoker;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import com.hk.workflow.mapper.WorkflowEventOutboxMapper;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 工作流发件箱统一业务实现的事件创建、事务时机、人工重投和回调状态测试。
 *
 * @author hk
 * @date 2026-10-13 14:43:28
 */
class WorkflowEventOutboxServiceImplTest {

    private WorkflowEventOutboxMapper mapper;
    private WorkflowCallbackInvoker callbackInvoker;
    private WorkflowOutboxProperties properties;
    private IWorkflowApplicationService applicationService;
    private WorkflowEventOutboxServiceImpl service;
    private WorkflowApplication application;

    /**
     * 创建真实业务实现及模拟的数据访问和远程回调依赖。
     */
    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                WorkflowEventOutbox.class);
        mapper = mock(WorkflowEventOutboxMapper.class);
        callbackInvoker = mock(WorkflowCallbackInvoker.class);
        properties = new WorkflowOutboxProperties();
        applicationService = mock(IWorkflowApplicationService.class);
        service = new WorkflowEventOutboxServiceImpl(mock(WorkflowEventOutboxConvert.class),
                callbackInvoker, properties, applicationService);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        when(mapper.insert(any(WorkflowEventOutbox.class))).thenReturn(1);
        when(mapper.update(isNull(), any())).thenReturn(1);
        when(mapper.updateById(any(WorkflowEventOutbox.class))).thenReturn(1);
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.success());
        application = new WorkflowApplication();
        application.setId(20L);
        application.setBusinessType("PURCHASE");
        application.setBusinessId("PO-20");
        application.setProcessInstanceId("process-20");
        application.setExtensionService("purchase-service");
        application.setTraceId("0123456789abcdef0123456789abcdef");
        WorkflowApplicationMapper applicationMapper = mock(WorkflowApplicationMapper.class);
        when(applicationMapper.selectList(any())).thenAnswer(call -> List.of(application));
        when(applicationService.getById(20L)).thenReturn(application);
    }

    /**
     * 清理测试注册的事务同步器，避免影响后续测试。
     */
    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    /**
     * 验证无事务时先保存、抢占再投递，并沿用申请发布的业务服务。
     */
    @Test
    void shouldEnqueueCompletionWithFrozenTargetAndDispatch() {
        service.enqueueCompletion(application, WorkflowEventType.PROCESS_APPROVED,
                "task-20", "9", null, Map.of());

        ArgumentCaptor<WorkflowEventOutbox> record = ArgumentCaptor.forClass(WorkflowEventOutbox.class);
        ArgumentCaptor<WorkflowEvent> event = ArgumentCaptor.forClass(WorkflowEvent.class);
        InOrder order = inOrder(mapper, callbackInvoker);
        order.verify(mapper).insert(record.capture());
        order.verify(mapper).update(isNull(), any());
        order.verify(callbackInvoker).handleCallback(eq("purchase-service"), event.capture());
        order.verify(mapper).updateById(record.getValue());
        assertEquals(1L, record.getValue().getSeq());
        assertEquals("purchase-service", record.getValue().getTargetService());
        assertEquals("PROCESS_APPROVED", record.getValue().getEventType());
        assertEquals("20", event.getValue().applicationId());
        assertEquals("PO-20", event.getValue().businessId());
        assertEquals("0123456789abcdef0123456789abcdef", event.getValue().traceId());
        assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getValue().getStatus());
        assertNotNull(record.getValue().getDeliveredAt());
    }

    /**
     * 验证事件在事务内保存，只有提交后才触发回调。
     */
    @Test
    void shouldDispatchOnlyAfterCommit() {
        TransactionSynchronizationManager.initSynchronization();
        service.enqueueCompletion(application, WorkflowEventType.PROCESS_APPROVED,
                "task-20", "9", null, Map.of());

        ArgumentCaptor<WorkflowEventOutbox> record = ArgumentCaptor.forClass(WorkflowEventOutbox.class);
        verify(mapper).insert(record.capture());
        assertEquals(WorkflowOutboxStatus.PENDING.name(), record.getValue().getStatus());
        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).update(isNull(), any());
        TransactionSynchronizationUtils.triggerAfterCommit();
        verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getValue().getStatus());
    }

    /**
     * 验证事务回滚不会投递流程结束回调。
     */
    @Test
    void shouldNotDispatchAfterRollback() {
        TransactionSynchronizationManager.initSynchronization();
        service.enqueueCompletion(application, WorkflowEventType.PROCESS_REJECTED,
                "task-20", "9", null, Map.of());
        TransactionSynchronizationUtils.triggerAfterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);

        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).update(isNull(), any());
    }

    /**
     * 验证非终态事件不会被保存或投递。
     */
    @Test
    void shouldRejectNonCompletionEvent() {
        assertThrows(ServiceException.class, () -> service.enqueueCompletion(application,
                WorkflowEventType.TASK_COMPLETED, "task-20", "9", null, Map.of()));
        verifyNoInteractions(mapper, callbackInvoker);
    }

    /**
     * 验证未配置业务回调服务的申请不会创建事件。
     */
    @Test
    void shouldSkipApplicationWithoutCallbackService() {
        application.setExtensionService(" ");
        service.enqueueCompletion(application, WorkflowEventType.PROCESS_APPROVED,
                "task-20", "9", null, Map.of());
        verifyNoInteractions(mapper, callbackInvoker);
    }

    /**
     * 验证回调成功后直接通过本类持久化完成状态。
     */
    @Test
    void shouldDispatchWorkflowCallback() {
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenAnswer(invocation -> {
                    assertEquals("0123456789abcdef0123456789abcdef", com.hk.common.core.trace.TraceContext.current());
                    return WorkflowCallbackResult.success();
                });
        application.setTraceId("0123456789abcdef0123456789abcdef");
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        service.dispatch(record);

        ArgumentCaptor<WorkflowEvent> eventCaptor = ArgumentCaptor.forClass(WorkflowEvent.class);
        verify(callbackInvoker).handleCallback(eq("purchase-service"), eventCaptor.capture());
        assertEquals("0123456789abcdef0123456789abcdef", eventCaptor.getValue().traceId());
        verify(mapper).updateById(record);
        assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getStatus());
        assertNotNull(record.getDeliveredAt());
    }

    /**
     * 验证历史事件缺少链路标识时从申请记录恢复原始编号。
     */
    @Test
    void shouldRestoreTraceIdForLegacyEvent() {
        application.setTraceId("0123456789abcdef0123456789abcdef");
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenAnswer(invocation -> {
                    assertEquals("0123456789abcdef0123456789abcdef", com.hk.common.core.trace.TraceContext.current());
                    return WorkflowCallbackResult.success();
                });
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        WorkflowEvent legacyEvent = new WorkflowEvent("event-1", WorkflowEventType.PROCESS_APPROVED,
                1, Instant.now(), 1, "20", "PURCHASE", "PO-20", "process-20",
                null, "9", null, null, Map.of());
        record.setPayloadJson(JSON.toJSONString(legacyEvent));

        service.dispatch(record);

        verify(applicationService).getById(20L);
        verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
    }

    /**
     * 验证可重试失败保留重试次数与原因。
     */
    @Test
    void shouldKeepRetryableFailureForManualRetry() {
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.retryableFailure("temporary"));
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        service.dispatch(record);

        verify(mapper).updateById(record);
        assertEquals(WorkflowOutboxStatus.RETRY.name(), record.getStatus());
        assertEquals(1, record.getRetryCount());
        assertEquals("temporary", record.getLastError());
    }

    /**
     * 验证服务中断后的处理中事件仍可人工恢复投递。
     */
    @Test
    void shouldRecoverInterruptedProcessingCallback() {
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PROCESSING);
        service.dispatch(record);

        verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getStatus());
    }

    /**
     * 验证禁用重试不影响首次投递，但失败后不再投递。
     */
    @Test
    void shouldDisableRetryWithoutDisablingInitialCallback() {
        properties.setEnabledRetry(false);
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenReturn(WorkflowCallbackResult.retryableFailure("temporary"));
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        service.dispatch(record);
        service.dispatch(record);

        verify(callbackInvoker, times(1)).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        assertEquals(WorkflowOutboxStatus.DEAD.name(), record.getStatus());
        assertEquals(1, record.getRetryCount());
    }

    /**
     * 验证抢占失败的事件不会触发远程回调或完成状态更新。
     */
    @Test
    void shouldNotDispatchWhenClaimFails() {
        when(mapper.update(isNull(), any())).thenReturn(0);
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        service.dispatch(record);

        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).updateById(any(WorkflowEventOutbox.class));
        assertEquals(WorkflowOutboxStatus.PENDING.name(), record.getStatus());
    }

    /**
     * 验证回调异常会保存失败状态，并截断超长错误信息。
     */
    @Test
    void shouldPersistCallbackExceptionAndLimitErrorLength() {
        when(callbackInvoker.handleCallback(eq("purchase-service"), any(WorkflowEvent.class)))
                .thenThrow(new IllegalStateException("x".repeat(2100)));
        WorkflowEventOutbox record = record(WorkflowOutboxStatus.PENDING);
        service.dispatch(record);

        verify(mapper).updateById(record);
        assertEquals(WorkflowOutboxStatus.RETRY.name(), record.getStatus());
        assertEquals(2000, record.getLastError().length());
    }

    /**
     * 验证人工重投会读取未完成事件，抢占后投递并保存完成状态。
     *
     * @param status 允许人工重投的事件状态
     */
    @ParameterizedTest
    @EnumSource(value = WorkflowOutboxStatus.class, names = {"PENDING", "PROCESSING", "RETRY", "DEAD"})
    void shouldRetryUnfinishedEvent(WorkflowOutboxStatus status) {
        WorkflowEventOutbox record = record(status);
        when(mapper.selectById(30L)).thenReturn(record);

        service.retry(30L);

        InOrder order = inOrder(mapper, callbackInvoker);
        order.verify(mapper).selectById(30L);
        order.verify(mapper).update(isNull(), any());
        order.verify(callbackInvoker).handleCallback(eq("purchase-service"), any(WorkflowEvent.class));
        order.verify(mapper).updateById(record);
        assertEquals(WorkflowOutboxStatus.COMPLETED.name(), record.getStatus());
    }

    /**
     * 验证不存在的事件不能人工重投，不触发回调或状态更新。
     */
    @Test
    void shouldRejectRetryForMissingEvent() {
        ServiceException exception = assertThrows(ServiceException.class, () -> service.retry(30L));

        assertEquals("工作流事件不存在", exception.getMessage());
        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).update(isNull(), any());
        verify(mapper, never()).updateById(any(WorkflowEventOutbox.class));
    }

    /**
     * 验证已完成的事件不能人工重投，不重复触发业务回调。
     */
    @Test
    void shouldRejectRetryForCompletedEvent() {
        when(mapper.selectById(30L)).thenReturn(record(WorkflowOutboxStatus.COMPLETED));

        ServiceException exception = assertThrows(ServiceException.class, () -> service.retry(30L));

        assertEquals("只有尚未完成的工作流回调可以人工重投", exception.getMessage());
        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).update(isNull(), any());
        verify(mapper, never()).updateById(any(WorkflowEventOutbox.class));
    }

    /**
     * 验证禁用重试时，各种未完成状态均禁止人工重投。
     *
     * @param status 未完成的事件状态
     */
    @ParameterizedTest
    @EnumSource(value = WorkflowOutboxStatus.class, names = {"PENDING", "PROCESSING", "RETRY", "DEAD"})
    void shouldRejectManualRetryWhenDisabled(WorkflowOutboxStatus status) {
        properties.setEnabledRetry(false);
        when(mapper.selectById(30L)).thenReturn(record(status));

        ServiceException exception = assertThrows(ServiceException.class, () -> service.retry(30L));

        assertEquals("工作流回调重试功能未启用", exception.getMessage());
        verifyNoInteractions(callbackInvoker);
        verify(mapper, never()).update(isNull(), any());
        verify(mapper, never()).updateById(any(WorkflowEventOutbox.class));
    }

    /**
     * 构造可投递的流程终态事件。
     *
     * @param status 初始投递状态
     * @return 发件箱事件记录
     */
    private WorkflowEventOutbox record(WorkflowOutboxStatus status) {
        WorkflowEvent event = new WorkflowEvent("event-1", WorkflowEventType.PROCESS_APPROVED,
                1, Instant.now(), 1, "20", "PURCHASE", "PO-20", "process-20",
                null, "9", null, "0123456789abcdef0123456789abcdef", Map.of());
        WorkflowEventOutbox record = new WorkflowEventOutbox();
        record.setId(30L);
        record.setApplicationId(20L);
        record.setEventId("event-1");
        record.setStatus(status.name());
        record.setRetryCount(0);
        record.setTargetService("purchase-service");
        record.setPayloadJson(JSON.toJSONString(event));
        return record;
    }
}
