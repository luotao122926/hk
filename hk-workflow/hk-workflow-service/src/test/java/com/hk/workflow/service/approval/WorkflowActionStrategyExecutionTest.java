package com.hk.workflow.service.approval;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.flowable.FlowableQueryAdapter;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowTaskSnapshot;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionFactory;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 策略拆分后的事务编排、状态更新和审批拦截测试。
 *
 * @author hk
 * @date 2026-10-13 14:52:14
 */
class WorkflowActionStrategyExecutionTest {

    private IWorkflowApplicationService applications;
    private IWorkflowOperationLogService logs;
    private IWorkflowEventOutboxService outbox;
    private FlowableQueryAdapter queries;
    private WorkflowNodePolicyService policies;
    private WorkflowTaskActionStrategy strategy;
    private WorkflowActionExecutor executor;

    /**
     * 当前测试的已锁定申请记录。
     */
    private WorkflowApplication application;

    /**
     * 当前测试使用的审批操作人。
     */
    private WorkflowOperator operator;

    /**
     * 构造真实执行器和注册中心，模拟业务及引擎依赖。
     */
    @BeforeEach
    void setUp() {
        applications = mock(IWorkflowApplicationService.class);
        logs = mock(IWorkflowOperationLogService.class);
        outbox = mock(IWorkflowEventOutboxService.class);
        queries = mock(FlowableQueryAdapter.class);
        policies = mock(WorkflowNodePolicyService.class);
        strategy = mock(WorkflowTaskActionStrategy.class);
        when(strategy.supportedActions()).thenReturn(Set.of(WorkflowAction.values()));
        executor = new WorkflowActionExecutor(applications, logs, outbox,
                new WorkflowTaskActionFactory(List.of(strategy)), queries, policies);
        application = new WorkflowApplication();
        application.setId(1L);
        application.setProcessInstanceId("process-1");
        application.setVersion(0);
        application.setReturnCount(0);
        operator = new WorkflowOperator("9", "测试用户", null, "trace-1");
        when(applications.getByIdForUpdate(1L)).thenReturn(application);
        when(queries.findTask("task-1")).thenReturn(
                new WorkflowTaskSnapshot("task-1", "process-1", "approve", "9"));
        when(queries.canComplete("task-1", "9")).thenReturn(true);
        when(queries.isProcessRunning("process-1")).thenReturn(true);
        when(logs.insertActionBarrier(any(), any(), any(), any())).thenReturn(new WorkflowOperationLog());
    }

    /**
     * 验证所有动作通过注册策略执行，且屏障、策略、状态持久化顺序不变。
     *
     * @param action 当前任务动作
     */
    @ParameterizedTest
    @EnumSource(WorkflowAction.class)
    void shouldExecuteRegisteredStrategyInsideApprovalSequence(WorkflowAction action) {
        WorkflowTaskActionCommand command = command(action);
        WorkflowTaskResult result = executor.execute(command, operator);

        InOrder order = inOrder(strategy, applications, policies, logs);
        order.verify(strategy).validate(command);
        order.verify(applications).getByIdForUpdate(1L);
        order.verify(policies).validate(application, "approve", command);
        order.verify(logs).insertActionBarrier(application, command, operator, "approve");
        order.verify(strategy).execute(command, "process-1");
        order.verify(applications).updateApprovalState(application);
        order.verify(logs).updateActionResult(any(), eq(result));
        boolean returned = Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE,
                WorkflowAction.REJECT_RETURN).contains(action);
        assertEquals(returned ? WorkflowApplicationStatus.RETURNED : WorkflowApplicationStatus.APPROVING,
                result.status());
        assertEquals(returned ? 1 : 0, application.getReturnCount());
        if (returned) {
            assertEquals("starter", application.getReturnTargetNode());
        }
        verifyNoInteractions(outbox);
    }

    /**
     * 验证拒绝结束仍产生拒绝终态及对应业务回调。
     */
    @Test
    void shouldKeepRejectedCompletionEvent() {
        when(queries.isProcessRunning("process-1")).thenReturn(false);
        WorkflowTaskResult result = executor.execute(command(WorkflowAction.REJECT_END), operator);

        assertEquals(WorkflowApplicationStatus.REJECTED, result.status());
        verify(outbox).enqueueCompletion(eq(application), eq(WorkflowEventType.PROCESS_REJECTED),
                eq("task-1"), eq("9"), eq(WorkflowAction.REJECT_END), any());
    }

    /**
     * 验证已有幂等结果不会重复调用策略或更新申请。
     */
    @Test
    void shouldReturnCommittedResultWithoutExecutingStrategy() {
        WorkflowTaskActionCommand command = command(WorkflowAction.APPROVE);
        WorkflowTaskResult committed = new WorkflowTaskResult("1", "task-1", WorkflowApplicationStatus.APPROVED, 1, true);
        when(logs.findCommittedResult(command)).thenReturn(committed);

        assertSame(committed, executor.execute(command, operator));

        verify(strategy, never()).execute(any(), any());
        verify(applications, never()).updateApprovalState(any());
        verifyNoInteractions(queries, policies, outbox);
    }

    /**
     * 验证申请版本冲突在策略和屏障写入前拦截。
     */
    @Test
    void shouldRejectVersionConflictBeforeExecutingStrategy() {
        application.setVersion(1);

        assertThrows(ServiceException.class, () -> executor.execute(command(WorkflowAction.APPROVE), operator));

        verify(strategy, never()).execute(any(), any());
        verify(logs, never()).insertActionBarrier(any(), any(), any(), any());
        verifyNoInteractions(queries, policies, outbox);
    }

    /**
     * 验证无办理资格的用户不会调用策略或写入屏障。
     */
    @Test
    void shouldRejectUnauthorizedOperatorBeforeExecutingStrategy() {
        when(queries.canComplete("task-1", "9")).thenReturn(false);

        assertThrows(ServiceException.class, () -> executor.execute(command(WorkflowAction.APPROVE), operator));

        verify(strategy, never()).execute(any(), any());
        verify(logs, never()).insertActionBarrier(any(), any(), any(), any());
        verifyNoInteractions(policies, outbox);
    }

    /**
     * 验证动作参数错误在读取申请前拦截。
     */
    @Test
    void shouldValidateStrategyParametersBeforeReadingApplication() {
        WorkflowTaskActionCommand command = command(WorkflowAction.TRANSFER);
        doThrow(new ServiceException("目标用户错误")).when(strategy).validate(command);

        assertThrows(ServiceException.class, () -> executor.execute(command, operator));

        verify(strategy, never()).execute(any(), any());
        verifyNoInteractions(applications, logs, queries, policies, outbox);
    }

    /**
     * 验证策略异常向事务入口传播，不产生成功状态或成功结果。
     */
    @Test
    void shouldPropagateStrategyFailureWithoutSavingSuccess() {
        doThrow(new ServiceException("引擎执行失败")).when(strategy).execute(any(), any());

        assertThrows(ServiceException.class, () -> executor.execute(command(WorkflowAction.APPROVE), operator));

        verify(applications, never()).updateApprovalState(any());
        verify(logs, never()).updateActionResult(any(), any());
        verifyNoInteractions(outbox);
    }

    /**
     * 构造通过基础参数校验的任务命令。
     *
     * @param action 任务动作
     * @return 统一任务命令
     */
    private WorkflowTaskActionCommand command(WorkflowAction action) {
        return new WorkflowTaskActionCommand("1", "task-1", action, "action-1", 0,
                null, "starter", List.of("10"), null);
    }
}
