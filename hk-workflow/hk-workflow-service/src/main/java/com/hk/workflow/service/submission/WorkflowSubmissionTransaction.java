package com.hk.workflow.service.submission;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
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
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

/**
 * 工作流提交中心数据库事务。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Service
public class WorkflowSubmissionTransaction {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final IWorkflowFormVersionService formVersionService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowApplicationService applicationService;
    private final IWorkflowOperationLogService operationLogService;
    private final WorkflowFormSchemaValidator schemaValidator;
    private final WorkflowRuntimePort runtimePort;

    /**
     * 创建工作流提交事务服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param formVersionService  表单版本持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param applicationService  申请持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param schemaValidator    表单校验器
     * @param runtimePort        工作流运行时端口
     */
    public WorkflowSubmissionTransaction(
            IWorkflowBusinessDefinitionService businessDefinitionService,
            IWorkflowFormVersionService formVersionService,
            IWorkflowProcessVersionService processVersionService,
            IWorkflowApplicationService applicationService,
            IWorkflowOperationLogService operationLogService,
            WorkflowFormSchemaValidator schemaValidator,
            WorkflowRuntimePort runtimePort) {
        this.businessDefinitionService = businessDefinitionService;
        this.formVersionService = formVersionService;
        this.processVersionService = processVersionService;
        this.applicationService = applicationService;
        this.operationLogService = operationLogService;
        this.schemaValidator = schemaValidator;
        this.runtimePort = runtimePort;
    }

    /**
     * 在一个中心事务内创建申请、引擎实例和时间线。
     *
     * @param request 提交请求
     * @return 提交最终结果
     */
    @Transactional(rollbackFor = Exception.class)
    public SubmissionResult execute(WorkflowSubmitRequest request) {
        return execute(request, true);
    }

    /**
     * 在一个中心事务内创建申请、引擎实例和时间线。
     *
     * @param request 提交请求
     * @param callbackToBusinessService 是否投递业务服务完成回调
     * @return 提交最终结果
     */
    @Transactional(rollbackFor = Exception.class)
    public SubmissionResult execute(WorkflowSubmitRequest request, boolean callbackToBusinessService) {
        if (request == null || request.processVersionId() == null || isBlank(request.businessId())
                || isBlank(request.requestId()) || isBlank(request.applicantId())) {
            throw new ServiceException("工作流提交请求缺少必要字段");
        }
        WorkflowProcessVersion processVersion = processVersionService.getById(request.processVersionId());
        if (processVersion == null || !WorkflowVersionStatus.PUBLISHED.name().equals(processVersion.getVersionStatus())
                || processVersion.getProcessDefinitionId() == null || processVersion.getFormVersionId() == null) {
            throw new ServiceException("流程版本不存在或尚未发布");
        }
        WorkflowBusinessDefinition definition = businessDefinitionService.getById(processVersion.getDefinitionId());
        if (definition == null || !"0".equals(definition.getStatus())) {
            throw new ServiceException("流程定义不存在或已停用");
        }
        if (callbackToBusinessService && isBlank(definition.getExtensionService())) {
            throw new ServiceException("流程定义未绑定业务扩展服务");
        }
        WorkflowFormVersion formVersion = formVersionService.getById(processVersion.getFormVersionId());
        if (formVersion == null || !WorkflowVersionStatus.PUBLISHED.name().equals(formVersion.getVersionStatus())
                || !processVersion.getDefinitionId().equals(formVersion.getDefinitionId())) {
            throw new ServiceException("流程版本绑定的表单版本无效");
        }
        Map<String, Object> displayData = schemaValidator.validateData(
                formVersion.getFormSchemaJson(), request.formData(), request.displayData());

        WorkflowApplication latest = applicationService.getLatestForUpdate(
                definition.getBusinessType(), request.businessId());
        int submitRound = latest == null ? 1 : latest.getSubmitRound() + 1;
        Date now = new Date();
        WorkflowApplication application = new WorkflowApplication();
        application.setId(IdWorker.getId());
        application.setRootApplicationId(latest == null ? application.getId() : latest.getRootApplicationId());
        application.setPreviousApplicationId(latest == null ? null : latest.getId());
        application.setSubmitRound(submitRound);
        application.setBusinessType(definition.getBusinessType());
        application.setBusinessId(request.businessId());
        String title = definition.getDefinitionName();
        if (request.title() != null && !request.title().isBlank()) {
            title = request.title().trim();
        } else if (definition.getTitleField() != null && !definition.getTitleField().isBlank()) {
            Object value = request.formData().get(definition.getTitleField());
            if (value != null && !String.valueOf(value).isBlank()) {
                title = String.valueOf(value);
            }
        }
        application.setTitle(title);
        application.setStatus(WorkflowApplicationStatus.APPROVING.name());
        application.setApplicantId(request.applicantId());
        application.setApplicantName(request.applicantName());
        application.setApplicantDeptId(request.applicantDeptId());
        application.setSubmittedAt(now);
        application.setReturnCount(0);
        application.setFormVersionId(formVersion.getId());
        application.setProcessVersionId(processVersion.getId());
        application.setProcessDefinitionId(processVersion.getProcessDefinitionId());
        application.setDataJson(JSON.toJSONString(request.formData()));
        application.setDisplayDataJson(JSON.toJSONString(displayData));
        application.setStarterSelectionsJson(JSON.toJSONString(request.starterSelections()));
        application.setRequestId(request.requestId());
        application.setExtensionService(callbackToBusinessService ? definition.getExtensionService() : null);
        application.setTraceId(request.traceId());
        application.setVersion(0);
        application.setCreateBy(request.applicantName());
        application.setCreateTime(now);
        applicationService.saveSubmission(application);

        String processInstanceId = runtimePort.start(
                processVersion.getProcessDefinitionId(), String.valueOf(application.getId()), application.getTitle(),
                Map.of("applicationId", String.valueOf(application.getId()),
                        "businessType", application.getBusinessType(),
                        "applicantId", application.getApplicantId()));
        applicationService.bindProcessInstance(application, processInstanceId);
        operationLogService.appendSubmissionLog(application, request);
        return new SubmissionResult(String.valueOf(application.getId()), processInstanceId,
                WorkflowApplicationStatus.APPROVING, false);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
