package com.hk.workflow.service.submission;

import com.hk.common.core.enums.CommonStatus;
import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.constant.WorkflowRuntimeConstants;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.support.WorkflowDataCodec;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.flowable.FlowableEngineAdapter;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 工作流提交中心数据库事务。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowSubmissionTransaction {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowApplicationService applicationService;
    private final IWorkflowOperationLogService operationLogService;
    private final IWorkflowApplicationDataService dataService;
    private final FlowableEngineAdapter engineAdapter;

    /**
     * 创建工作流提交事务服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param processVersionService 流程版本持久化服务
     * @param applicationService  申请持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param dataService        申请字段数据服务
     * @param engineAdapter      Flowable 引擎适配器
     */
    public WorkflowSubmissionTransaction(
            IWorkflowBusinessDefinitionService businessDefinitionService,
            IWorkflowProcessVersionService processVersionService,
            IWorkflowApplicationService applicationService,
            IWorkflowOperationLogService operationLogService,
            IWorkflowApplicationDataService dataService,
            FlowableEngineAdapter engineAdapter) {
        this.businessDefinitionService = businessDefinitionService;
        this.processVersionService = processVersionService;
        this.applicationService = applicationService;
        this.operationLogService = operationLogService;
        this.dataService = dataService;
        this.engineAdapter = engineAdapter;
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
        if (request == null || isBlank(request.businessType()) || isBlank(request.dataJson())
                || isBlank(request.businessId())
                || isBlank(request.requestId()) || isBlank(request.applicantId())) {
            throw new ServiceException("工作流提交请求缺少必要字段");
        }
        String businessType = request.businessType().trim().toUpperCase(Locale.ROOT);
        WorkflowProcessVersion processVersion = processVersionService.selectCurrentPublishedByBusinessType(businessType);
        if (processVersion == null || !WorkflowVersionStatus.PUBLISHED.name().equals(processVersion.getVersionStatus())
                || processVersion.getProcessDefinitionId() == null) {
            throw new ServiceException("该业务类型没有已发布的流程画布");
        }
        WorkflowBusinessDefinition definition = businessDefinitionService.getById(processVersion.getDefinitionId());
        if (definition == null || !CommonStatus.ENABLED.getCode().equals(definition.getStatus())) {
            throw new ServiceException("流程定义不存在或已停用");
        }
        if (!businessType.equals(definition.getBusinessType())) {
            throw new ServiceException("已发布流程的业务类型与请求不一致");
        }
        if (callbackToBusinessService && isBlank(definition.getExtensionService())) {
            throw new ServiceException("流程定义未绑定业务扩展服务");
        }
        List<WorkflowFieldDefinition> fields = JSON.parseObject(processVersion.getModelJson())
                .getList(WorkflowModelConstants.FIELDS, WorkflowFieldDefinition.class);
        if (fields == null) {
            fields = List.of();
        }
        if (request.fields().isEmpty() || !request.fields().equals(fields)) {
            throw new ServiceException("业务对象字段与当前已发布流程画布不一致，请先更新流程设计");
        }
        Map<String, Object> formData;
        try {
            formData = JSON.parseObject(request.dataJson(), new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (RuntimeException exception) {
            throw new ServiceException("业务数据不是有效的 JSON 对象");
        }
        if (formData == null) {
            throw new ServiceException("业务数据不能为空");
        }
        List<WorkflowDataNode> nodes;
        try {
            nodes = WorkflowDataCodec.encode(fields, formData, request.displayData());
        } catch (IllegalArgumentException exception) {
            throw new ServiceException(exception.getMessage());
        }

        WorkflowApplication latest = applicationService.getLatestForUpdate(
                definition.getBusinessType(), request.businessId());
        int submitRound = latest == null ? WorkflowPersistenceConstants.INITIAL_SUBMISSION_ROUND : latest.getSubmitRound() + 1;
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
            Object value = formData.get(definition.getTitleField());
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
        application.setProcessVersionId(processVersion.getId());
        application.setProcessDefinitionId(processVersion.getProcessDefinitionId());
        application.setStarterSelectionsJson(JSON.toJSONString(request.starterSelections()));
        application.setRequestId(request.requestId());
        application.setExtensionService(callbackToBusinessService ? definition.getExtensionService() : null);
        application.setTraceId(request.traceId());
        application.setVersion(WorkflowPersistenceConstants.INITIAL_OPTIMISTIC_VERSION);
        application.setCreateBy(request.applicantName());
        application.setCreateTime(now);
        applicationService.saveSubmission(application);
        dataService.saveSnapshot(application.getId(), nodes, request.applicantName());

        String processInstanceId = engineAdapter.start(
                processVersion.getProcessDefinitionId(), String.valueOf(application.getId()), application.getTitle(),
                Map.of(WorkflowRuntimeConstants.APPLICATION_ID, String.valueOf(application.getId()),
                        WorkflowRuntimeConstants.BUSINESS_TYPE, application.getBusinessType(),
                        WorkflowRuntimeConstants.APPLICANT_ID, application.getApplicantId()));
        applicationService.bindProcessInstance(application, processInstanceId);
        operationLogService.appendSubmissionLog(application, request);
        return new SubmissionResult(String.valueOf(application.getId()), processInstanceId,
                WorkflowApplicationStatus.APPROVING, false);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
