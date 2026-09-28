package com.hk.workflow.client.service;

import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.client.support.WorkflowContextFactory;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.context.WorkflowCallbackContext;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.context.WorkflowValidationContext;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.error.WorkflowValidationException;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.model.WorkflowValidationError;
import com.hk.workflow.core.model.WorkflowValidationResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.registry.WorkflowExtensionRegistryFactory;
import com.hk.workflow.core.spi.WorkflowCallback;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 业务服务工作流统一集成服务测试。
 *
 * @author hk
 * @date 2026-09-24 17:30:17
 */
class WorkflowIntegrationServiceTest {

    /**
     * 创建拒绝重复审批的业务校验器测试替身。
     *
     * @return 业务提交校验器
     */
    private static WorkflowSubmissionValidator duplicateApprovalValidator() {
        return new WorkflowSubmissionValidator() {
            @Override
            public Set<String> businessTypes() {
                return Set.of("PURCHASE");
            }

            @Override
            public WorkflowValidationResult validate(WorkflowValidationContext context) {
                return WorkflowValidationResult.failure(List.of(
                        new WorkflowValidationError(null, "DUPLICATE_APPROVAL", "当前业务不允许重复发起审批")));
            }
        };
    }

    /**
     * 创建记录执行顺序的回调处理器。
     *
     * @param name  处理器名称
     * @param order 执行顺序
     * @param calls 调用顺序记录
     * @return 回调处理器
     */
    private static WorkflowCallback callback(String name, int order, List<String> calls) {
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
            public WorkflowCallbackResult handle(WorkflowCallbackContext context) {
                calls.add(name);
                return WorkflowCallbackResult.success();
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
                Instant.now(), 1, "1", "1", "PURCHASE", "PO-1", "2",
                "process-1", "task-1", "9", null, Map.of());
    }
}
