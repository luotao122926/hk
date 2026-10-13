package com.hk.workflow.service.submission;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.exception.DuplicateSubmissionRoundException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 工作流提交编排服务测试。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
class WorkflowSubmissionServiceTest {

    /**
     * 验证不同请求竞争相同轮次时使用新事务重新分配下一轮。
     */
    @Test
    void shouldRetryWithNewTransactionWhenSubmissionRoundConflicts() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applicationService);
        WorkflowSubmitRequest request = submitRequest();
        SubmissionResult expected = new SubmissionResult(
                "101", "process-101", WorkflowApplicationStatus.APPROVING, false);
        when(transaction.execute(request, true))
                .thenThrow(new DuplicateSubmissionRoundException(new IllegalStateException("duplicate")))
                .thenReturn(expected);

        SubmissionResult result = service.submit(request);

        assertSame(expected, result);
        verify(transaction, times(2)).execute(request, true);
    }

    /**
     * 验证轮次持续冲突时返回明确的可重试业务异常。
     */
    @Test
    void shouldFailAfterRoundAllocationRetryLimit() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applicationService);
        WorkflowSubmitRequest request = submitRequest();
        when(transaction.execute(request, true)).thenThrow(
                new DuplicateSubmissionRoundException(new IllegalStateException("duplicate")));

        assertThrows(ServiceException.class, () -> service.submit(request));

        verify(transaction, times(3)).execute(request, true);
    }

    /**
     * 创建提交请求测试数据。
     *
     * @return 提交请求
     */
    private static WorkflowSubmitRequest submitRequest() {
        return new WorkflowSubmitRequest(
                "PURCHASE", "PO-1001", null, "{\"amount\":100}", Map.of(), Map.of(),
                "request-2001", "9", "测试用户", "2", "trace-2001", java.util.List.of());
    }
}
