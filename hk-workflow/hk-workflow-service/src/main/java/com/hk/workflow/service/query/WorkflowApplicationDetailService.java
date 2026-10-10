package com.hk.workflow.service.query;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import com.alibaba.fastjson2.TypeReference;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.workflow.domain.vo.WorkflowCurrentTaskVO;
import com.hk.workflow.domain.vo.WorkflowTimelineItemVO;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 工作流申请详情聚合查询服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowApplicationDetailService {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowFormVersionService formVersionService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowOperationLogService operationLogService;
    private final WorkflowEngineQueryPort queryPort;
    private final OrganizationDirectoryPort organizationDirectory;

    /**
     * 创建申请详情服务。
     *
     * @param applicationService 申请持久化服务
     * @param formVersionService 表单版本持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param queryPort 引擎查询端口
     * @param organizationDirectory 用户组织目录端口
     */
    public WorkflowApplicationDetailService(
            IWorkflowApplicationService applicationService,
            IWorkflowFormVersionService formVersionService,
            IWorkflowProcessVersionService processVersionService,
            IWorkflowOperationLogService operationLogService,
            WorkflowEngineQueryPort queryPort,
            OrganizationDirectoryPort organizationDirectory) {
        this.applicationService = applicationService;
        this.formVersionService = formVersionService;
        this.processVersionService = processVersionService;
        this.operationLogService = operationLogService;
        this.queryPort = queryPort;
        this.organizationDirectory = organizationDirectory;
    }

    /**
     * 聚合冻结表单、数据快照、当前任务和时间线。
     *
     * @param applicationId 申请标识
     * @param currentUserId 当前用户标识
     * @param administrator 是否为平台管理员
     * @param requestedTaskId 指定审批上下文的任务标识，为空时选择首个可办理任务
     * @return 申请详情
     */
    public WorkflowApplicationDetailVO detail(Long applicationId, String currentUserId, boolean administrator,
                                              String requestedTaskId) {
        WorkflowApplication application = applicationService.getById(applicationId);
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        WorkflowFormVersion form = formVersionService.getById(application.getFormVersionId());
        WorkflowProcessVersion process = processVersionService.getById(application.getProcessVersionId());
        List<WorkflowEngineQueryPort.WorkflowTaskSnapshot> tasks = application.getProcessInstanceId() == null
                ? List.of() : queryPort.findTasks(application.getProcessInstanceId());
        List<WorkflowTimelineItemVO> timeline = operationLogService.selectTimeline(applicationId).stream()
                .map(value -> new WorkflowTimelineItemVO(value.getAction(), value.getTaskId(), value.getNodeCode(),
                        value.getComment(), value.getOperatorId(), value.getOperatorName(), value.getOccurredAt())).toList();
        WorkflowEngineQueryPort.WorkflowTaskSnapshot authorizedTask = tasks.stream()
                .filter(task -> requestedTaskId == null || requestedTaskId.isBlank()
                        || requestedTaskId.equals(task.taskId()))
                .filter(task -> queryPort.canComplete(task.taskId(), currentUserId)).findFirst().orElse(null);
        boolean assignee = authorizedTask != null;
        boolean participant = currentUserId.equals(application.getApplicantId()) || assignee
                || timeline.stream().anyMatch(item -> currentUserId.equals(item.operatorId()));
        if (!participant && !administrator) {
            throw new ServiceException("当前用户无权查看该工作流申请");
        }
        JSONObject currentNode = authorizedTask == null ? null
                : WorkflowProcessModelSupport.findNode(
                        WorkflowProcessModelSupport.parse(process.getModelJson()), authorizedTask.nodeCode());
        List<WorkflowAction> actions = List.of();
        if (assignee) {
            JSONArray configured = currentNode == null ? null : currentNode.getJSONArray("allowedActions");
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
        JSONObject configuredPermissions = currentNode == null ? null : currentNode.getJSONObject("fieldPermissions");
        Map<String, String> fieldPermissions = configuredPermissions == null || configuredPermissions.isEmpty()
                ? Map.of() : configuredPermissions.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey, value -> String.valueOf(value.getValue())));
        Map<String, Object> layout = parseMap(form.getLayoutJson());
        Object detail = layout.get("detail");
        Map<String, Object> detailLayout = Map.of();
        if (detail instanceof Map<?, ?> map) {
            LinkedHashMap<String, Object> converted = new LinkedHashMap<>();
            map.forEach((key, value) -> converted.put(String.valueOf(key), value));
            detailLayout = Map.copyOf(converted);
        }
        List<String> assigneeIds = tasks.stream().map(WorkflowEngineQueryPort.WorkflowTaskSnapshot::assignee)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        Map<String, String> assigneeNames = new LinkedHashMap<>();
        if (!assigneeIds.isEmpty()) {
            List<OrganizationDirectoryPort.OrganizationUser> users = organizationDirectory.resolve(
                    new OrganizationDirectoryPort.OrganizationQuery(
                            "USERS", assigneeIds, List.of(), List.of(), null, null, null, null));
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
                form.getId(), form.getVersionNo(), process.getId(), process.getVersionNo(),
                parseMap(form.getFormSchemaJson()), detailLayout, parseMap(application.getDataJson()),
                parseMap(application.getDisplayDataJson()), fieldPermissions, currentTasks, timeline, actions,
                authorizedTask == null ? null : authorizedTask.taskId(), application.getVersion());
    }

    private static Map<String, Object> parseMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        return JSON.parseObject(json, new TypeReference<Map<String, Object>>() { });
    }

}
