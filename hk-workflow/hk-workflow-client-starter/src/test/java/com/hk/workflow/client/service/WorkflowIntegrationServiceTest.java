package com.hk.workflow.client.service;

import com.hk.workflow.client.support.WorkflowDataCollector;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.registry.WorkflowExtensionRegistryFactory;
import com.hk.workflow.core.spi.WorkflowCallback;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 业务服务工作流统一集成服务测试。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
class WorkflowIntegrationServiceTest {

    /**
     * 创建记录执行顺序的回调处理器。
     *
     * @param name          处理器名称
     * @param order         执行顺序
     * @param calls         调用顺序记录
     * @param expectedEvent 预期接收的原始事件
     * @param result        处理结果
     * @return 回调处理器
     */
    private static WorkflowCallback callback(String name, int order, List<String> calls,
                                             WorkflowEvent expectedEvent, WorkflowCallbackResult result) {
        return new WorkflowCallback() {
            @Override
            public Set<String> businessTypes() {
                return Set.of("PURCHASE");
            }

            @Override
            public int order() {
                return order;
            }

            @Override
            public Set<WorkflowEventType> eventTypes() {
                return Set.of(WorkflowEventType.TASK_COMPLETED);
            }

            @Override
            public WorkflowCallbackResult handle(WorkflowEvent event) {
                assertSame(expectedEvent, event);
                calls.add(name);
                return result;
            }
        };
    }

    /**
     * 构造完整的审批完成事件。
     *
     * @return 测试事件
     */
    private static WorkflowEvent event() {
        return new WorkflowEvent("event-1", WorkflowEventType.TASK_COMPLETED, 1,
                Instant.now(), 1, "1", "PURCHASE", "PO-1",
                "process-1", "task-1", "9", null, Map.of());
    }

    /**
     * 验证所有回调按注册顺序接收同一个完整事件。
     */
    @Test
    void shouldDeliverOriginalEventInCallbackOrder() {
        WorkflowEvent event = event();
        List<String> calls = new ArrayList<>();
        WorkflowCallback first = callback("first", 10, calls, event, WorkflowCallbackResult.success());
        WorkflowCallback second = callback("second", 20, calls, event, WorkflowCallbackResult.success());
        WorkflowExtensionRegistry registry = WorkflowExtensionRegistryFactory.create(
                Map.of(), Map.of("second", second, "first", first));
        WorkflowIntegrationService service = new WorkflowIntegrationService(
                registry, new WorkflowDataCollector(), List.of());

        assertEquals(WorkflowCallbackResultType.SUCCESS, service.handleCallback(event).type());
        assertEquals(List.of("first", "second"), calls);
    }

    /**
     * 验证失败结果会原样返回并停止后续回调。
     */
    @Test
    void shouldStopAfterFailedCallback() {
        WorkflowEvent event = event();
        List<String> calls = new ArrayList<>();
        WorkflowCallbackResult failure = WorkflowCallbackResult.nonRetryableFailure("业务单据不存在");
        WorkflowExtensionRegistry registry = WorkflowExtensionRegistryFactory.create(Map.of(), Map.of(
                "first", callback("first", 10, calls, event, failure),
                "second", callback("second", 20, calls, event, WorkflowCallbackResult.success())));
        WorkflowIntegrationService service = new WorkflowIntegrationService(
                registry, new WorkflowDataCollector(), List.of());

        assertSame(failure, service.handleCallback(event));
        assertEquals(List.of("first"), calls);
    }

    /**
     * 验证回调未返回结果时仍然标记为可重试失败。
     */
    @Test
    void shouldTreatMissingResultAsRetryableFailure() {
        WorkflowEvent event = event();
        WorkflowExtensionRegistry registry = WorkflowExtensionRegistryFactory.create(Map.of(), Map.of(
                "empty", callback("empty", 10, new ArrayList<>(), event, null)));
        WorkflowIntegrationService service = new WorkflowIntegrationService(
                registry, new WorkflowDataCollector(), List.of());

        assertEquals(WorkflowCallbackResult.retryableFailure("工作流回调未返回结果"), service.handleCallback(event));
    }

    /**
     * 验证回调异常仍然转换为可重试失败。
     */
    @Test
    void shouldTreatCallbackExceptionAsRetryableFailure() {
        WorkflowEvent event = event();
        WorkflowCallback callback = mock(WorkflowCallback.class);
        when(callback.businessTypes()).thenReturn(Set.of("PURCHASE"));
        when(callback.eventTypes()).thenReturn(Set.of(WorkflowEventType.TASK_COMPLETED));
        when(callback.handle(event)).thenThrow(new IllegalStateException("业务暂时不可用"));
        WorkflowExtensionRegistry registry = WorkflowExtensionRegistryFactory.create(Map.of(), Map.of("failure", callback));
        WorkflowIntegrationService service = new WorkflowIntegrationService(
                registry, new WorkflowDataCollector(), List.of());

        assertEquals(WorkflowCallbackResult.retryableFailure("业务暂时不可用"), service.handleCallback(event));
    }

    /**
     * 验证不完整事件不会进入业务回调。
     */
    @Test
    void shouldRejectIncompleteEvent() {
        WorkflowIntegrationService service = new WorkflowIntegrationService(
                WorkflowExtensionRegistryFactory.create(Map.of(), Map.of()), new WorkflowDataCollector(), List.of());

        assertEquals(WorkflowCallbackResult.nonRetryableFailure("工作流事件不完整"), service.handleCallback(null));
    }
}
