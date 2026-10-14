package com.hk.workflow.service.submission;

import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.enums.WorkflowDataType;
import com.alibaba.fastjson2.JSON;
import java.util.List;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.flowable.FlowableEngineAdapter;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

/**
 * 工作流提交中心事务测试。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
class WorkflowSubmissionTransactionTest {

    /**
     * 验证同一业务使用不同请求标识时创建相互独立的申请。
     *
     */
    @Test
    void shouldCreateIndependentApplicationsForSameBusiness() {
        IWorkflowBusinessDefinitionService businessDefinitionService = mock(IWorkflowBusinessDefinitionService.class);
        IWorkflowApplicationDataService dataService = mock(IWorkflowApplicationDataService.class);
        IWorkflowProcessVersionService processVersionService = mock(IWorkflowProcessVersionService.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        FlowableEngineAdapter engineAdapter = mock(FlowableEngineAdapter.class);
        WorkflowSubmissionTransaction transaction = new WorkflowSubmissionTransaction(
                businessDefinitionService, processVersionService, applicationService,
                operationLogService, dataService, engineAdapter);

        WorkflowBusinessDefinition definition = publishedDefinition();
        WorkflowProcessVersion processVersion = publishedProcessVersion();
        WorkflowSubmitRequest request = submitRequest();
        WorkflowSubmitRequest secondRequest = new WorkflowSubmitRequest(
                request.businessType(), request.businessId(), request.title(), request.dataJson(),
                request.displayData(), request.starterSelections(), "request-2002", request.applicantId(),
                request.applicantName(), request.applicantDeptId(), request.traceId(), request.fields());
        when(businessDefinitionService.getById(21L)).thenReturn(definition);
        when(processVersionService.selectCurrentPublishedByBusinessType("PURCHASE")).thenReturn(processVersion);
        when(engineAdapter.start(eq("purchase:3:1"), anyString(), eq("采购审批"), anyMap()))
                .thenReturn("process-2001", "process-2002");

        SubmissionResult result = transaction.execute(request);
        SubmissionResult secondResult = transaction.execute(secondRequest);

        ArgumentCaptor<WorkflowApplication> applicationCaptor = ArgumentCaptor.forClass(WorkflowApplication.class);
        verify(applicationService, times(2)).saveSubmission(applicationCaptor.capture());
        WorkflowApplication created = applicationCaptor.getAllValues().get(0);
        WorkflowApplication second = applicationCaptor.getAllValues().get(1);
        assertNotEquals(created.getId(), second.getId());
        assertNotEquals(result.applicationId(), secondResult.applicationId());
        assertEquals("PO-1001", second.getBusinessId());
        assertEquals("request-2002", second.getRequestId());
        assertEquals("process-2002", secondResult.processInstanceId());
        assertEquals("PURCHASE", created.getBusinessType());
        assertEquals("PO-1001", created.getBusinessId());
        assertEquals(request.requestId(), created.getRequestId());
        assertEquals("9", created.getApplicantId());
        assertEquals(12L, created.getProcessVersionId());
        assertEquals(WorkflowApplicationStatus.APPROVING.name(), created.getStatus());
        assertEquals("purchase-service", created.getExtensionService());
        assertEquals(String.valueOf(created.getId()), result.applicationId());
        assertEquals("process-2001", result.processInstanceId());
        var order = org.mockito.Mockito.inOrder(applicationService, dataService, engineAdapter);
        order.verify(applicationService).saveSubmission(created);
        order.verify(dataService).saveSnapshot(eq(created.getId()), org.mockito.ArgumentMatchers.argThat(nodes ->
                nodes.size() == 1 && nodes.get(0).field().key().equals("amount")), eq("测试用户"));
        order.verify(engineAdapter).start(eq("purchase:3:1"), anyString(), eq("采购审批"), anyMap());
        assertEquals(WorkflowApplicationStatus.APPROVING, result.status());
    }

    /**
     * 验证工作流服务直接发起的申请不绑定外部业务回调服务。
     */
    @org.junit.jupiter.api.Test
    void shouldAllowDirectWorkflowSubmissionWithoutBusinessCallback() {
        IWorkflowBusinessDefinitionService businessDefinitionService = mock(IWorkflowBusinessDefinitionService.class);
        IWorkflowApplicationDataService dataService = mock(IWorkflowApplicationDataService.class);
        IWorkflowProcessVersionService processVersionService = mock(IWorkflowProcessVersionService.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        FlowableEngineAdapter engineAdapter = mock(FlowableEngineAdapter.class);
        WorkflowSubmissionTransaction transaction = new WorkflowSubmissionTransaction(
                businessDefinitionService, processVersionService, applicationService,
                operationLogService, dataService, engineAdapter);

        when(processVersionService.selectCurrentPublishedByBusinessType("PURCHASE")).thenReturn(publishedProcessVersion());
        when(businessDefinitionService.getById(21L)).thenReturn(publishedDefinition());
        when(engineAdapter.start(eq("purchase:3:1"), anyString(), eq("采购审批"), anyMap()))
                .thenReturn("process-2002");

        SubmissionResult result = transaction.execute(submitRequest(), false);

        ArgumentCaptor<WorkflowApplication> applicationCaptor = ArgumentCaptor.forClass(WorkflowApplication.class);
        verify(applicationService).saveSubmission(applicationCaptor.capture());
        assertNull(applicationCaptor.getValue().getExtensionService());
        assertEquals("process-2002", result.processInstanceId());
    }

    /**
     * 创建已发布的业务类型测试数据。
     *
     * @return 业务类型
     */
    private static WorkflowBusinessDefinition publishedDefinition() {
        WorkflowBusinessDefinition definition = new WorkflowBusinessDefinition();
        definition.setId(21L);
        definition.setBusinessType("PURCHASE");
        definition.setDefinitionName("采购审批");
        definition.setExtensionService("purchase-service");
        definition.setStatus("0");
        return definition;
    }

    /**
     * 创建已发布的流程版本测试数据。
     *
     * @return 流程版本
     */
    private static WorkflowProcessVersion publishedProcessVersion() {
        WorkflowProcessVersion version = new WorkflowProcessVersion();
        version.setId(12L);
        version.setDefinitionId(21L);
        version.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        version.setProcessDefinitionId("purchase:3:1");
        WorkflowFieldDefinition amount = new WorkflowFieldDefinition("amount", "金额", WorkflowDataType.NUMBER,
                null, null, null, false, true, true, null, 0, List.of(), List.of());
        version.setModelJson(JSON.toJSONString(Map.of("fields", List.of(amount))));
        return version;
    }

    /**
     * 创建提交请求测试数据。
     *
     * @return 提交请求
     */
    private static WorkflowSubmitRequest submitRequest() {
        return new WorkflowSubmitRequest(
                "PURCHASE", "PO-1001", null, "{\"amount\":100}", Map.of(), Map.of(),
                "request-2001", "9", "测试用户", "2", "trace-2001",
                publishedFields());
    }

    /**
     * 创建采购流程的发布字段契约。
     *
     * @return 字段契约
     */
    private static List<WorkflowFieldDefinition> publishedFields() {
        return List.of(new WorkflowFieldDefinition("amount", "金额", WorkflowDataType.NUMBER,
                null, null, null, false, true, true, null, 0, List.of(), List.of()));
    }
}
