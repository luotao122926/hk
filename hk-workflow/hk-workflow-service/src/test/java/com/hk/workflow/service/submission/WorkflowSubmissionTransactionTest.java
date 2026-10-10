package com.hk.workflow.service.submission;

import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.port.WorkflowRuntimePort;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

/**
 * 工作流提交中心事务测试。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
class WorkflowSubmissionTransactionTest {

    /**
     * 验证同一业务存在任意状态的历史申请时仍创建新的审批轮次。
     *
     * @param latestStatus 上一轮申请状态
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "APPROVING", "RETURNED", "APPROVED", "REJECTED"
    })
    void shouldCreateNewRoundRegardlessOfLatestStatus(String latestStatus) {
        IWorkflowBusinessDefinitionService businessDefinitionService = mock(IWorkflowBusinessDefinitionService.class);
        IWorkflowFormVersionService formVersionService = mock(IWorkflowFormVersionService.class);
        IWorkflowProcessVersionService processVersionService = mock(IWorkflowProcessVersionService.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        WorkflowFormSchemaValidator schemaValidator = mock(WorkflowFormSchemaValidator.class);
        WorkflowRuntimePort runtimePort = mock(WorkflowRuntimePort.class);
        WorkflowSubmissionTransaction transaction = new WorkflowSubmissionTransaction(
                businessDefinitionService, formVersionService, processVersionService, applicationService,
                operationLogService, schemaValidator, runtimePort);

        WorkflowBusinessDefinition definition = publishedDefinition();
        WorkflowFormVersion formVersion = publishedFormVersion();
        WorkflowProcessVersion processVersion = publishedProcessVersion();
        WorkflowApplication latest = latestApplication(latestStatus);
        WorkflowSubmitRequest request = submitRequest();
        when(businessDefinitionService.getById(21L)).thenReturn(definition);
        when(formVersionService.getById(11L)).thenReturn(formVersion);
        when(processVersionService.getById(12L)).thenReturn(processVersion);
        when(schemaValidator.validateData(anyString(), anyMap(), anyMap()))
                .thenReturn(Map.of("amount", "100.00"));
        when(applicationService.getLatestForUpdate("PURCHASE", "PO-1001")).thenReturn(latest);
        when(runtimePort.start(eq("purchase:3:1"), anyString(), eq("采购审批"), anyMap()))
                .thenReturn("process-2001");

        SubmissionResult result = transaction.execute(request);

        ArgumentCaptor<WorkflowApplication> applicationCaptor = ArgumentCaptor.forClass(WorkflowApplication.class);
        verify(applicationService).saveSubmission(applicationCaptor.capture());
        WorkflowApplication created = applicationCaptor.getValue();
        assertNotEquals(latest.getId(), created.getId());
        assertEquals(100L, created.getRootApplicationId());
        assertEquals(104L, created.getPreviousApplicationId());
        assertEquals(5, created.getSubmitRound());
        assertEquals(WorkflowApplicationStatus.APPROVING.name(), created.getStatus());
        assertEquals("purchase-service", created.getExtensionService());
        assertEquals(String.valueOf(created.getId()), result.applicationId());
        assertEquals("process-2001", result.processInstanceId());
        assertEquals(WorkflowApplicationStatus.APPROVING, result.status());
    }

    /**
     * 验证工作流服务直接发起的申请不绑定外部业务回调服务。
     */
    @org.junit.jupiter.api.Test
    void shouldAllowDirectWorkflowSubmissionWithoutBusinessCallback() {
        IWorkflowBusinessDefinitionService businessDefinitionService = mock(IWorkflowBusinessDefinitionService.class);
        IWorkflowFormVersionService formVersionService = mock(IWorkflowFormVersionService.class);
        IWorkflowProcessVersionService processVersionService = mock(IWorkflowProcessVersionService.class);
        IWorkflowApplicationService applicationService = mock(IWorkflowApplicationService.class);
        IWorkflowOperationLogService operationLogService = mock(IWorkflowOperationLogService.class);
        WorkflowFormSchemaValidator schemaValidator = mock(WorkflowFormSchemaValidator.class);
        WorkflowRuntimePort runtimePort = mock(WorkflowRuntimePort.class);
        WorkflowSubmissionTransaction transaction = new WorkflowSubmissionTransaction(
                businessDefinitionService, formVersionService, processVersionService, applicationService,
                operationLogService, schemaValidator, runtimePort);

        when(businessDefinitionService.getById(21L)).thenReturn(publishedDefinition());
        when(formVersionService.getById(11L)).thenReturn(publishedFormVersion());
        when(processVersionService.getById(12L)).thenReturn(publishedProcessVersion());
        when(schemaValidator.validateData(anyString(), anyMap(), anyMap()))
                .thenReturn(Map.of("amount", "100.00"));
        when(runtimePort.start(eq("purchase:3:1"), anyString(), eq("采购审批"), anyMap()))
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
     * 创建已发布的表单版本测试数据。
     *
     * @return 表单版本
     */
    private static WorkflowFormVersion publishedFormVersion() {
        WorkflowFormVersion version = new WorkflowFormVersion();
        version.setId(11L);
        version.setDefinitionId(21L);
        version.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        version.setFormSchemaJson("{\"fields\":[]}");
        return version;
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
        version.setFormVersionId(11L);
        version.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        version.setProcessDefinitionId("purchase:3:1");
        return version;
    }

    /**
     * 创建上一轮申请测试数据。
     *
     * @param status 上一轮状态
     * @return 上一轮申请
     */
    private static WorkflowApplication latestApplication(String status) {
        WorkflowApplication application = new WorkflowApplication();
        application.setId(104L);
        application.setRootApplicationId(100L);
        application.setSubmitRound(4);
        application.setStatus(status);
        return application;
    }

    /**
     * 创建提交请求测试数据。
     *
     * @return 提交请求
     */
    private static WorkflowSubmitRequest submitRequest() {
        return new WorkflowSubmitRequest(
                12L, "PO-1001", null, Map.of("amount", 100), Map.of(), Map.of(),
                "request-2001", "9", "测试用户", "2", "trace-2001");
    }
}
