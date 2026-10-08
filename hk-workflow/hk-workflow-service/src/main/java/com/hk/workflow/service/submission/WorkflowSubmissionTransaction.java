package com.hk.workflow.service.submission;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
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
 * @date 2026-09-28 12:08:12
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
        validateRequest(request);
        WorkflowBusinessDefinitionVO businessType = requireBinding(request);
        WorkflowFormVersion formVersion = requirePublishedForm(businessType);
        WorkflowProcessVersion processVersion = requirePublishedProcess(businessType);
        Map<String, Object> displayData = schemaValidator.validateData(
                formVersion.getFormSchemaJson(), request.formData(), request.displayData());

        WorkflowApplication latest = applicationService.getLatestForUpdate(
                request.businessType(), request.businessId());
        int submitRound = resolveNextRound(latest);
        WorkflowApplication application = createApplication(
                request, businessType, formVersion, processVersion, latest, submitRound, displayData);
        applicationService.saveSubmission(application);

        String processInstanceId = runtimePort.start(
                processVersion.getProcessDefinitionId(), String.valueOf(application.getId()), application.getTitle(),
                Map.of("applicationId", String.valueOf(application.getId()),
                        "businessType", application.getBusinessType(),
                        "applicantId", application.getApplicantId()));
        applicationService.bindProcessInstance(application, processInstanceId);
        operationLogService.appendSubmissionLog(application, request);
        appendStartedEvent(application, request);
        return new SubmissionResult(String.valueOf(application.getId()), processInstanceId,
                WorkflowApplicationStatus.APPROVING, false);
    }

    private WorkflowBusinessDefinitionVO requireBinding(WorkflowSubmitRequest request) {
        WorkflowBusinessDefinitionVO binding = businessDefinitionService.selectByBusinessType(request.businessType());
        if (binding == null || !"0".equals(binding.getStatus())) {
            throw new ServiceException("工作流业务类型不存在或已停用");
        }
        if (isBlank(binding.getExtensionService())) {
            throw new ServiceException("工作流业务类型未绑定业务扩展服务");
        }
        if (binding.getCurrentFormVersionId() == null || binding.getCurrentProcessVersionId() == null) {
            throw new ServiceException("业务类型尚未联合发布表单和流程版本");
        }
        return binding;
    }

    private WorkflowFormVersion requirePublishedForm(WorkflowBusinessDefinitionVO binding) {
        WorkflowFormVersion version = formVersionService.getById(binding.getCurrentFormVersionId());
        if (version == null || !WorkflowVersionStatus.PUBLISHED.name().equals(version.getVersionStatus())
                || !binding.getBusinessType().equals(version.getBusinessType())) {
            throw new ServiceException("当前表单版本无效");
        }
        return version;
    }

    private WorkflowProcessVersion requirePublishedProcess(WorkflowBusinessDefinitionVO binding) {
        WorkflowProcessVersion version = processVersionService.getById(binding.getCurrentProcessVersionId());
        if (version == null || !WorkflowVersionStatus.PUBLISHED.name().equals(version.getVersionStatus())
                || version.getProcessDefinitionId() == null
                || !binding.getBusinessType().equals(version.getBusinessType())) {
            throw new ServiceException("当前流程版本无效");
        }
        return version;
    }

    /**
     * 根据同一业务的最新申请计算下一次独立审批轮次。
     *
     * @param latest 最新申请，不存在时为空
     * @return 下一轮次
     */
    private static int resolveNextRound(WorkflowApplication latest) {
        if (latest == null) {
            return 1;
        }
        return latest.getSubmitRound() + 1;
    }

    private static WorkflowApplication createApplication(
            WorkflowSubmitRequest request, WorkflowBusinessDefinitionVO binding,
            WorkflowFormVersion formVersion, WorkflowProcessVersion processVersion,
            WorkflowApplication latest, int submitRound, Map<String, Object> displayData) {
        Date now = new Date();
        WorkflowApplication application = new WorkflowApplication();
        application.setId(IdWorker.getId());
        application.setRootApplicationId(latest == null ? application.getId() : latest.getRootApplicationId());
        application.setPreviousApplicationId(latest == null ? null : latest.getId());
        application.setSubmitRound(submitRound);
        application.setBusinessType(request.businessType());
        application.setBusinessId(request.businessId());
        application.setTitle(resolveTitle(request, binding));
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
        application.setExtensionService(binding.getExtensionService());
        application.setTraceId(request.traceId());
        application.setVersion(0);
        application.setCreateBy(request.applicantName());
        application.setCreateTime(now);
        return application;
    }

    private void appendStartedEvent(WorkflowApplication application, WorkflowSubmitRequest request) {
    }

    private static String resolveTitle(WorkflowSubmitRequest request, WorkflowBusinessDefinitionVO binding) {
        if (request.title() != null && !request.title().isBlank()) {
            return request.title().trim();
        }
        if (binding.getTitleField() != null && !binding.getTitleField().isBlank()) {
            Object value = request.formData().get(binding.getTitleField());
            if (value != null && !String.valueOf(value).isBlank()) {
                return String.valueOf(value);
            }
        }
        return binding.getBusinessName();
    }

    private static void validateRequest(WorkflowSubmitRequest request) {
        if (request == null || isBlank(request.businessType()) || isBlank(request.businessId())
                || isBlank(request.requestId()) || isBlank(request.applicantId())) {
            throw new ServiceException("工作流提交请求缺少必要字段");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
