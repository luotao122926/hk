package com.hk.workflow.service.approval;

import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.service.IWorkflowOperationLogService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 工作流审批事务外编排测试。
 *
 * @author hk
 * @date 2026-09-22 15:10:00
 */
class WorkflowApprovalServiceTest {

    /**
     * 验证已提交的重复动作在任务消失后仍直接返回原结果。
     */
    @Test
    void shouldReturnCommittedIdempotentResultBeforeTaskLookup() {
        WorkflowActionExecutor actionExecutor = mock(WorkflowActionExecutor.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        WorkflowTaskActionCommand command = new WorkflowTaskActionCommand(
                "1", "task-1", WorkflowAction.APPROVE, "action-1", 0, null, null, List.of(), null);
        WorkflowTaskResult committed = new WorkflowTaskResult(
                "1", "task-1", WorkflowApplicationStatus.APPROVED, 1, true);
        when(operationLogService.findCommittedResult(command)).thenReturn(committed);
        WorkflowApprovalService service = new WorkflowApprovalService(actionExecutor, operationLogService);

        WorkflowTaskResult result = service.execute(command,
                new WorkflowOperator("9", "测试用户", null, "trace-1"));

        assertSame(committed, result);
        verify(operationLogService).findCommittedResult(command);
    }

    /**
     * 验证审批动作只执行工作流中心通用校验。
     */
    @Test
    void shouldExecuteCentralValidation() {
        ApprovalFixture fixture = approvalFixture();

        WorkflowTaskResult result = fixture.service().execute(fixture.command(), fixture.operator());

        assertSame(fixture.expected(), result);
        verify(fixture.actionExecutor()).execute(fixture.command(), fixture.operator());
    }

    /**
     * 创建审批服务测试夹具。
     *
     * @return 审批测试夹具
     */
    private static ApprovalFixture approvalFixture() {
        WorkflowActionExecutor actionExecutor = mock(WorkflowActionExecutor.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        WorkflowTaskActionCommand command = new WorkflowTaskActionCommand(
                "1", "task-1", WorkflowAction.APPROVE, "action-1", 0, null, null, List.of(), null);
        WorkflowOperator operator = new WorkflowOperator("9", "测试用户", null, "trace-1");
        WorkflowTaskResult expected = new WorkflowTaskResult(
                "1", "task-1", WorkflowApplicationStatus.APPROVED, 1, false);
        when(actionExecutor.execute(command, operator)).thenReturn(expected);
        WorkflowApprovalService service = new WorkflowApprovalService(actionExecutor, operationLogService);
        return new ApprovalFixture(service, actionExecutor, command, operator, expected);
    }

    /**
     * 审批服务测试夹具。
     *
     * @param service          审批服务
     * @param actionExecutor    动作执行器
     * @param command          任务动作命令
     * @param operator         当前操作人
     * @param expected         预期结果
     * @author hk
     * @date 2026-09-22 15:10:00
     */
    private record ApprovalFixture(WorkflowApprovalService service,
                                   WorkflowActionExecutor actionExecutor,
                                   WorkflowTaskActionCommand command,
                                   WorkflowOperator operator,
                                   WorkflowTaskResult expected) {
    }
}
