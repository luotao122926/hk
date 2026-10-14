package com.hk.workflow.service.submission;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 工作流提交编排服务的独立申请和请求幂等测试。
 *
 * @author hk
 * @date 2026-10-14 12:00:00
 */
class WorkflowSubmissionServiceTest {

    /**
     * 验证正常提交只执行一次事务，不查询历史申请。
     */
    @Test
    void shouldExecuteSubmissionOnce() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applications);
        WorkflowSubmitRequest request = submitRequest();
        SubmissionResult expected = new SubmissionResult(
                "101", "process-101", WorkflowApplicationStatus.APPROVING, false);
        when(transaction.execute(request, true)).thenReturn(expected);

        assertSame(expected, service.submit(request));
        verify(transaction).execute(request, true);
        verifyNoInteractions(applications);
    }

    /**
     * 验证请求冲突在提交事务回滚之后读取原申请结果。
     */
    @Test
    void shouldReturnExistingResultForDuplicateRequest() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applications);
        WorkflowSubmitRequest request = submitRequest();
        WorkflowApplication application = new WorkflowApplication();
        application.setId(101L);
        application.setProcessInstanceId("process-101");
        application.setStatus(WorkflowApplicationStatus.APPROVING.name());
        when(transaction.execute(request, true)).thenThrow(
                new DuplicateRequestIdException(new IllegalStateException("duplicate")));
        when(applications.getByRequestId(request.requestId())).thenReturn(application);

        assertEquals(new SubmissionResult("101", "process-101", WorkflowApplicationStatus.APPROVING, true),
                service.submit(request));
        verify(transaction).execute(request, true);
        verify(applications).getByRequestId(request.requestId());
    }

    /**
     * 验证请求冲突但原结果不存在时明确报错，不重复提交事务。
     */
    @Test
    void shouldRejectDuplicateRequestWithoutCompletedSubmission() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applications);
        WorkflowSubmitRequest request = submitRequest();
        when(transaction.execute(request, true)).thenThrow(
                new DuplicateRequestIdException(new IllegalStateException("duplicate")));

        ServiceException error = assertThrows(ServiceException.class, () -> service.submit(request));

        assertEquals("重复请求对应的工作流结果不存在", error.getMessage());
        verify(transaction).execute(request, true);
    }

    /**
     * 验证非幂等异常原样抛出，不重试或回读其他申请。
     */
    @Test
    void shouldPropagateOtherFailuresWithoutRetry() {
        WorkflowSubmissionTransaction transaction = mock(WorkflowSubmissionTransaction.class);
        IWorkflowApplicationService applications = mock(IWorkflowApplicationService.class);
        WorkflowSubmissionService service = new WorkflowSubmissionService(transaction, applications);
        WorkflowSubmitRequest request = submitRequest();
        IllegalStateException failure = new IllegalStateException("failed");
        when(transaction.execute(request, true)).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.submit(request)));
        verify(transaction).execute(request, true);
        verifyNoInteractions(applications);
    }

    /**
     * 创建提交请求测试数据。
     *
     * @return 提交请求
     */
    private static WorkflowSubmitRequest submitRequest() {
        return new WorkflowSubmitRequest(
                "PURCHASE", "PO-1001", null, "{\"amount\":100}", Map.of(), Map.of(),
                "request-2001", "9", "测试用户", "2", "trace-2001", List.of());
    }
}
