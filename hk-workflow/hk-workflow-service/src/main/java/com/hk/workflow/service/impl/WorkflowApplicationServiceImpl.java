package com.hk.workflow.service.impl;

import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.domain.enums.WorkflowOrganizationQueryType;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.support.WorkflowDataCodec;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import com.hk.workflow.domain.exception.DuplicateSubmissionRoundException;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;
import com.hk.workflow.domain.vo.WorkflowCurrentTaskVO;
import com.hk.workflow.domain.vo.WorkflowTimelineItemVO;
import com.hk.workflow.flowable.FlowableQueryAdapter;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowTaskSnapshot;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工作流申请业务实现，统一负责申请持久化和详情聚合查询。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowApplicationServiceImpl extends BatchServiceImpl<WorkflowApplicationMapper, WorkflowApplication>
        implements IWorkflowApplicationService {

    private final IWorkflowApplicationDataService dataService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowOperationLogService operationLogService;
    private final FlowableQueryAdapter queryAdapter;
    private final OrganizationDirectoryPort organizationDirectory;

    /**
     * 创建工作流申请业务服务。
     *
     * @param dataService 申请字段数据服务
     * @param processVersionService 流程版本业务服务
     * @param operationLogService 操作日志业务服务
     * @param queryAdapter Flowable 引擎查询适配器
     * @param organizationDirectory 用户组织目录端口
     */
    public WorkflowApplicationServiceImpl(IWorkflowApplicationDataService dataService,
                                          IWorkflowProcessVersionService processVersionService,
                                          IWorkflowOperationLogService operationLogService,
                                          FlowableQueryAdapter queryAdapter,
                                          OrganizationDirectoryPort organizationDirectory) {
        this.dataService = dataService;
        this.processVersionService = processVersionService;
        this.operationLogService = operationLogService;
        this.queryAdapter = queryAdapter;
        this.organizationDirectory = organizationDirectory;
    }

    /**
     * 聚合字段数据快照、当前任务和时间线，并校验当前用户查看资格。
     *
     * @param applicationId 申请标识
     * @param currentUserId 当前用户标识
     * @param administrator 是否为平台管理员
     * @param requestedTaskId 指定审批上下文的任务标识，为空时选择首个可办理任务
     * @return 申请详情
     * @throws ServiceException 申请不存在、无权查看或节点动作配置无效时抛出
     */
    @Override
    public WorkflowApplicationDetailVO detail(Long applicationId, String currentUserId, boolean administrator,
                                              String requestedTaskId) {
        WorkflowApplication application = getById(applicationId);
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        WorkflowProcessVersion process = processVersionService.getById(application.getProcessVersionId());
        List<WorkflowTaskSnapshot> tasks = application.getProcessInstanceId() == null
                ? List.of() : queryAdapter.findTasks(application.getProcessInstanceId());
        List<WorkflowTimelineItemVO> timeline = operationLogService.selectTimeline(applicationId).stream()
                .map(value -> new WorkflowTimelineItemVO(value.getAction(), value.getTaskId(), value.getNodeCode(),
                        value.getComment(), value.getOperatorId(), value.getOperatorName(), value.getOccurredAt())).toList();
        WorkflowTaskSnapshot authorizedTask = tasks.stream()
                .filter(task -> requestedTaskId == null || requestedTaskId.isBlank()
                        || requestedTaskId.equals(task.taskId()))
                .filter(task -> queryAdapter.canComplete(task.taskId(), currentUserId)).findFirst().orElse(null);
        boolean assignee = authorizedTask != null;
        boolean participant = currentUserId.equals(application.getApplicantId()) || assignee
                || timeline.stream().anyMatch(item -> currentUserId.equals(item.operatorId()));
        if (!participant && !administrator) {
            throw new ServiceException("当前用户无权查看该工作流申请");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(process.getModelJson());
        JSONObject currentNode = authorizedTask == null ? null
                : WorkflowProcessModelSupport.findNode(model, authorizedTask.nodeCode());
        List<WorkflowAction> actions = List.of();
        if (assignee) {
            JSONArray configured = currentNode == null ? null : currentNode.getJSONArray(WorkflowModelConstants.ALLOWED_ACTIONS);
            if (configured == null || configured.isEmpty()) {
                actions = List.of(WorkflowAction.APPROVE, WorkflowAction.REJECT_RETURN,
                        WorkflowAction.TRANSFER, WorkflowAction.DELEGATE);
            } else {
                try {
                    actions = configured.stream().map(String::valueOf).map(WorkflowAction::valueOf).toList();
                } catch (IllegalArgumentException exception) {
                    throw new ServiceException("流程版本包含不支持的节点动作");
                }
            }
        }
        JSONObject configuredPermissions = currentNode == null ? null : currentNode.getJSONObject(WorkflowModelConstants.FIELD_PERMISSIONS);
        Map<String, String> fieldPermissions = configuredPermissions == null || configuredPermissions.isEmpty()
                ? Map.of() : configuredPermissions.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey, value -> String.valueOf(value.getValue())));
        List<WorkflowDataNode> fields = dataService.readSnapshot(applicationId);
        List<String> assigneeIds = tasks.stream().map(WorkflowTaskSnapshot::assignee)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        Map<String, String> assigneeNames = new LinkedHashMap<>();
        if (!assigneeIds.isEmpty()) {
            List<OrganizationDirectoryPort.OrganizationUser> users = organizationDirectory.resolve(
                    new OrganizationDirectoryPort.OrganizationQuery(
                            WorkflowOrganizationQueryType.USERS.name(), assigneeIds, List.of(), List.of(), null, null, null, null));
            for (OrganizationDirectoryPort.OrganizationUser user : users) {
                if (user.userName() != null && !user.userName().isBlank()) {
                    assigneeNames.put(user.userId(), user.userName());
                }
            }
        }
        List<WorkflowCurrentTaskVO> currentTasks = tasks.stream()
                .map(task -> new WorkflowCurrentTaskVO(task.taskId(), task.processInstanceId(), task.nodeCode(),
                        task.assignee(), assigneeNames.get(task.assignee()))).toList();
        return new WorkflowApplicationDetailVO(
                String.valueOf(application.getId()), application.getBusinessType(), application.getBusinessId(),
                application.getTitle(), WorkflowApplicationStatus.valueOf(application.getStatus()),
                application.getApplicantId(), application.getApplicantName(), application.getApplicantDeptId(),
                process.getId(), process.getVersionNo(), model.getString(WorkflowModelConstants.DETAIL_PAGE_CODE), fields,
                WorkflowDataCodec.decode(fields, false), WorkflowDataCodec.decode(fields, true),
                fieldPermissions, currentTasks, timeline, actions,
                authorizedTask == null ? null : authorizedTask.taskId(), application.getVersion());
    }

    /**
     * 按条件查询当前申请人的工作流申请。
     *
     * @param query 申请查询条件，其中申请人标识不能为空
     * @return 工作流申请列表
     */
    @Override
    public List<WorkflowApplicationListItemVO> selectMyApplicationList(WorkflowApplicationDTO query) {
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            query.setBusinessType(query.getBusinessType().trim().toUpperCase(Locale.ROOT));
        }
        if (query.getBusinessId() != null && !query.getBusinessId().isBlank()) {
            query.setBusinessId(query.getBusinessId().trim());
        }
        return baseMapper.selectMyApplicationList(query);
    }

    /**
     * 按流程实例标识批量查询工作流申请。
     *
     * @param processInstanceIds 流程实例标识集合
     * @return 以流程实例标识为键的申请映射
     */
    @Override
    public Map<String, WorkflowApplication> selectByProcessInstanceIds(List<String> processInstanceIds) {
        if (processInstanceIds == null || processInstanceIds.isEmpty()) {
            return Map.of();
        }
        return list(new LambdaQueryWrapper<WorkflowApplication>()
                .in(WorkflowApplication::getProcessInstanceId, processInstanceIds))
                .stream().collect(Collectors.toMap(WorkflowApplication::getProcessInstanceId,
                        Function.identity(), (left, right) -> left));
    }

    /**
     * 保存新提交的工作流申请并识别唯一键冲突类型。
     *
     * @param application 待保存申请
     */
    @Override
    public void saveSubmission(WorkflowApplication application) {
        try {
            save(application);
        } catch (DuplicateKeyException exception) {
            if (getByRequestId(application.getRequestId()) != null) {
                throw new DuplicateRequestIdException(exception);
            }
            throw new DuplicateSubmissionRoundException(exception);
        }
    }

    /**
     * 绑定 Flowable 流程实例标识。
     *
     * @param application 工作流申请
     * @param processInstanceId 流程实例标识
     */
    @Override
    public void bindProcessInstance(WorkflowApplication application, String processInstanceId) {
        application.setProcessInstanceId(processInstanceId);
        if (!updateById(application)) {
            throw new ServiceException("工作流申请流程实例绑定失败");
        }
    }

    /**
     * 更新审批后的申请状态。
     *
     * @param application 工作流申请
     */
    @Override
    public void updateApprovalState(WorkflowApplication application) {
        if (!updateById(application)) {
            throw new ServiceException("工作流申请版本已变化，请刷新后重试");
        }
    }

    /**
     * 按申请标识锁定申请根记录。
     *
     * @param id 申请标识
     * @return 已锁定申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getByIdForUpdate(Long id) {
        return baseMapper.selectByIdForUpdate(id);
    }

    /**
     * 锁定同一业务单据的最新申请轮次。
     *
     * @param businessType 业务类型
     * @param businessId   全局业务标识
     * @return 最新申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getLatestForUpdate(String businessType, String businessId) {
        return baseMapper.selectLatestForUpdate(businessType, businessId);
    }

    /**
     * 按提交幂等标识查询申请。
     *
     * @param requestId 请求幂等标识
     * @return 已提交申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getByRequestId(String requestId) {
        return baseMapper.selectByRequestId(requestId);
    }
}
