package com.hk.workflow.client.service;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.client.support.WorkflowSubmitRequestFactory;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowValidationError;
import com.hk.workflow.core.model.WorkflowValidationResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistryFactory;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证提交校验器和远程接口直接复用同一个提交请求。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
class WorkflowSubmissionClientTest {

    /**
     * 验证认证、选人和字段契约随同一个请求经过本地校验并提交。
     */
    @Test
    void shouldValidateAndSubmitOriginalRequest() {
        WorkflowSubmitRequest request = request();
        WorkflowSubmitCommand<String> command = WorkflowSubmitCommand.<String>builder().data("采购数据").build();
        WorkflowSubmitRequestFactory factory = mock(WorkflowSubmitRequestFactory.class);
        WorkflowApi api = mock(WorkflowApi.class);
        WorkflowSubmissionValidator validator = validator();
        when(factory.create(command)).thenReturn(request);
        when(validator.validate(request)).thenReturn(WorkflowValidationResult.success());
        SubmissionResult result = new SubmissionResult("100", "process-1", WorkflowApplicationStatus.APPROVING, false);
        when(api.submit(request)).thenReturn(result);
        WorkflowSubmissionClient client = new WorkflowSubmissionClient(factory,
                WorkflowExtensionRegistryFactory.create(Map.of("validator", validator), Map.of()), api);

        assertSame(result, client.submit(command));
        verify(validator).validate(request);
        verify(api).submit(request);
    }

    /**
     * 验证校验失败后不会调用远程提交接口。
     */
    @Test
    void shouldRejectInvalidRequestBeforeRemoteSubmission() {
        WorkflowSubmitRequest request = request();
        WorkflowSubmitCommand<String> command = WorkflowSubmitCommand.<String>builder().data("采购数据").build();
        WorkflowSubmitRequestFactory factory = mock(WorkflowSubmitRequestFactory.class);
        WorkflowApi api = mock(WorkflowApi.class);
        WorkflowSubmissionValidator validator = validator();
        when(factory.create(command)).thenReturn(request);
        when(validator.validate(request)).thenReturn(WorkflowValidationResult.failure(List.of(
                new WorkflowValidationError(null, "DUPLICATE_APPROVAL", "当前业务不允许重复发起审批"))));
        WorkflowSubmissionClient client = new WorkflowSubmissionClient(factory,
                WorkflowExtensionRegistryFactory.create(Map.of("validator", validator), Map.of()), api);

        ServiceException exception = assertThrows(ServiceException.class, () -> client.submit(command));

        assertEquals("当前业务不允许重复发起审批", exception.getMessage());
        verify(api, never()).submit(any());
    }

    /**
     * 创建采购业务校验器测试替身。
     *
     * @return 提交校验器
     */
    private static WorkflowSubmissionValidator validator() {
        WorkflowSubmissionValidator validator = mock(WorkflowSubmissionValidator.class);
        when(validator.businessTypes()).thenReturn(Set.of("PURCHASE"));
        return validator;
    }

    /**
     * 创建具有选人快照的完整提交请求。
     *
     * @return 提交请求
     */
    private static WorkflowSubmitRequest request() {
        return new WorkflowSubmitRequest("PURCHASE", "PO-1", "采购申请", "{\"amount\":100}",
                Map.of(), Map.of("reviewers", List.of("7")), "request-1", "100", "测试用户", "10",
                "trace-1", List.of());
    }
}
