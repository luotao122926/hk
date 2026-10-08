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
        validateRequest(request);
        WorkflowProcessVersion processVersion = requirePublishedProcess(request.processVersionId());
        WorkflowBusinessDefinition definition = requireDefinition(processVersion);
        WorkflowFormVersion formVersion = requirePublishedForm(processVersion);
        Map<String, Object> displayData = schemaValidator.validateData(
                formVersion.getFormSchemaJson(), request.formData(), request.displayData());

        WorkflowApplication latest = applicationService.getLatestForUpdate(
                definition.getBusinessType(), request.businessId());
        int submitRound = resolveNextRound(latest);
        WorkflowApplication application = createApplication(
                request, definition, formVersion, processVersion, latest, submitRound, displayData);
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

    /**
     * 获取流程版本所属且已启用的流程定义。
     *
     * @param processVersion 已发布流程版本
     * @return 流程定义
     * @throws ServiceException 流程定义不存在、停用或扩展服务未配置时抛出
     */
    private WorkflowBusinessDefinition requireDefinition(WorkflowProcessVersion processVersion) {
        WorkflowBusinessDefinition definition = businessDefinitionService.getById(processVersion.getDefinitionId());
        if (definition == null || !"0".equals(definition.getStatus())) {
            throw new ServiceException("流程定义不存在或已停用");
        }
        if (isBlank(definition.getExtensionService())) {
            throw new ServiceException("流程定义未绑定业务扩展服务");
        }
        return definition;
    }

    /**
     * 获取流程版本冻结的已发布表单版本。
     *
     * @param processVersion 已发布流程版本
     * @return 已发布表单版本
     * @throws ServiceException 表单版本无效时抛出
     */
    private WorkflowFormVersion requirePublishedForm(WorkflowProcessVersion processVersion) {
        WorkflowFormVersion version = formVersionService.getById(processVersion.getFormVersionId());
        if (version == null || !WorkflowVersionStatus.PUBLISHED.name().equals(version.getVersionStatus())
                || !processVersion.getDefinitionId().equals(version.getDefinitionId())) {
            throw new ServiceException("流程版本绑定的表单版本无效");
        }
        return version;
    }

    /**
     * 获取可发起的已发布流程版本。
     *
     * @param processVersionId 流程版本标识
     * @return 已发布流程版本
     * @throws ServiceException 流程版本无效时抛出
     */
    private WorkflowProcessVersion requirePublishedProcess(Long processVersionId) {
        WorkflowProcessVersion version = processVersionService.getById(processVersionId);
        if (version == null || !WorkflowVersionStatus.PUBLISHED.name().equals(version.getVersionStatus())
                || version.getProcessDefinitionId() == null || version.getFormVersionId() == null) {
            throw new ServiceException("流程版本不存在或尚未发布");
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
            WorkflowSubmitRequest request, WorkflowBusinessDefinition definition,
            WorkflowFormVersion formVersion, WorkflowProcessVersion processVersion,
            WorkflowApplication latest, int submitRound, Map<String, Object> displayData) {
        Date now = new Date();
        WorkflowApplication application = new WorkflowApplication();
        application.setId(IdWorker.getId());
        application.setRootApplicationId(latest == null ? application.getId() : latest.getRootApplicationId());
        application.setPreviousApplicationId(latest == null ? null : latest.getId());
        application.setSubmitRound(submitRound);
        application.setBusinessType(definition.getBusinessType());
        application.setBusinessId(request.businessId());
        application.setTitle(resolveTitle(request, definition));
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
        application.setExtensionService(definition.getExtensionService());
        application.setTraceId(request.traceId());
        application.setVersion(0);
        application.setCreateBy(request.applicantName());
        application.setCreateTime(now);
        return application;
    }

    private void appendStartedEvent(WorkflowApplication application, WorkflowSubmitRequest request) {
    }

    private static String resolveTitle(WorkflowSubmitRequest request, WorkflowBusinessDefinition definition) {
        if (request.title() != null && !request.title().isBlank()) {
            return request.title().trim();
        }
        if (definition.getTitleField() != null && !definition.getTitleField().isBlank()) {
            Object value = request.formData().get(definition.getTitleField());
            if (value != null && !String.valueOf(value).isBlank()) {
                return String.valueOf(value);
            }
        }
        return definition.getDefinitionName();
    }

    private static void validateRequest(WorkflowSubmitRequest request) {
        if (request == null || request.processVersionId() == null || isBlank(request.businessId())
                || isBlank(request.requestId()) || isBlank(request.applicantId())) {
            throw new ServiceException("工作流提交请求缺少必要字段");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
