package com.hk.workflow.service.query;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.vo.WorkflowOperationLogVO;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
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

    /**
     * 创建申请详情服务。
     *
     * @param applicationService 申请持久化服务
     * @param formVersionService 表单版本持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param queryPort 引擎查询端口
     */
    public WorkflowApplicationDetailService(
            IWorkflowApplicationService applicationService,
            IWorkflowFormVersionService formVersionService,
            IWorkflowProcessVersionService processVersionService,
            IWorkflowOperationLogService operationLogService,
            WorkflowEngineQueryPort queryPort) {
        this.applicationService = applicationService;
        this.formVersionService = formVersionService;
        this.processVersionService = processVersionService;
        this.operationLogService = operationLogService;
        this.queryPort = queryPort;
    }

    /**
     * 聚合冻结表单、数据快照、当前任务和时间线。
     *
     * @param applicationId 申请标识
     * @param currentUserId 当前用户标识
     * @param administrator 是否为平台管理员
     * @return 申请详情
     */
    public WorkflowApplicationDetailVO detail(Long applicationId, String currentUserId, boolean administrator) {
        WorkflowApplication application = applicationService.getById(applicationId);
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        WorkflowFormVersion form = formVersionService.getById(application.getFormVersionId());
        WorkflowProcessVersion process = processVersionService.getById(application.getProcessVersionId());
        List<WorkflowEngineQueryPort.WorkflowTaskSnapshot> tasks = application.getProcessInstanceId() == null
                ? List.of() : queryPort.findTasks(application.getProcessInstanceId());
        List<WorkflowTimelineItemVO> timeline = operationLogService.selectTimeline(applicationId).stream()
                .map(WorkflowApplicationDetailService::toTimeline).toList();
        WorkflowEngineQueryPort.WorkflowTaskSnapshot authorizedTask = tasks.stream()
                .filter(task -> queryPort.canComplete(task.taskId(), currentUserId)).findFirst().orElse(null);
        boolean assignee = authorizedTask != null;
        boolean participant = currentUserId.equals(application.getApplicantId()) || assignee
                || timeline.stream().anyMatch(item -> currentUserId.equals(item.operatorId()));
        if (!participant && !administrator) {
            throw new ServiceException("当前用户无权查看该工作流申请");
        }
        com.alibaba.fastjson2.JSONObject currentNode = authorizedTask == null ? null
                : WorkflowProcessModelSupport.findNode(
                        WorkflowProcessModelSupport.parse(process.getModelJson()), authorizedTask.nodeCode());
        List<WorkflowAction> actions = assignee ? resolveActions(currentNode) : List.of();
        Map<String, String> fieldPermissions = resolveFieldPermissions(currentNode);
        Map<String, Object> layout = parseMap(form.getLayoutJson());
        Object detail = layout.get("detail");
        Map<String, Object> detailLayout = detail instanceof Map<?, ?> map ? toStringObjectMap(map) : Map.of();
        return new WorkflowApplicationDetailVO(
                String.valueOf(application.getId()), application.getBusinessType(), application.getBusinessId(),
                application.getTitle(), WorkflowApplicationStatus.valueOf(application.getStatus()),
                application.getApplicantId(), application.getApplicantName(), application.getApplicantDeptId(),
                form.getId(), form.getVersionNo(), process.getId(), process.getVersionNo(),
                parseMap(form.getFormSchemaJson()), detailLayout, parseMap(application.getDataJson()),
                parseMap(application.getDisplayDataJson()), fieldPermissions, tasks, timeline, actions,
                application.getVersion());
    }

    private static List<WorkflowAction> resolveActions(com.alibaba.fastjson2.JSONObject node) {
        com.alibaba.fastjson2.JSONArray configured = node == null ? null : node.getJSONArray("allowedActions");
        if (configured == null || configured.isEmpty()) {
            return List.of(WorkflowAction.APPROVE, WorkflowAction.REJECT_RETURN,
                    WorkflowAction.TRANSFER, WorkflowAction.DELEGATE);
        }
        try {
            return configured.stream().map(String::valueOf).map(WorkflowAction::valueOf).toList();
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("流程版本包含不支持的节点动作");
        }
    }

    /**
     * 将操作日志响应转换为审批时间线条目。
     *
     * @param value 操作日志响应
     * @return 时间线条目
     */
    private static WorkflowTimelineItemVO toTimeline(WorkflowOperationLogVO value) {
        return new WorkflowTimelineItemVO(value.getAction(), value.getTaskId(), value.getNodeCode(),
                value.getComment(), value.getOperatorId(), value.getOperatorName(), value.getOccurredAt());
    }

    private static Map<String, String> resolveFieldPermissions(com.alibaba.fastjson2.JSONObject node) {
        com.alibaba.fastjson2.JSONObject configured = node == null ? null : node.getJSONObject("fieldPermissions");
        if (configured == null || configured.isEmpty()) {
            return Map.of();
        }
        return configured.entrySet().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(
                Map.Entry::getKey, value -> String.valueOf(value.getValue())));
    }

    private static Map<String, Object> parseMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        return JSON.parseObject(json, new TypeReference<Map<String, Object>>() { });
    }

    /**
     * 将未知泛型映射转换为字符串键映射。
     *
     * @param source 原始映射
     * @return 字符串键映射
     */
    private static Map<String, Object> toStringObjectMap(Map<?, ?> source) {
        java.util.LinkedHashMap<String, Object> result = new java.util.LinkedHashMap<>();
        source.forEach((key, value) -> result.put(String.valueOf(key), value));
        return Map.copyOf(result);
    }
}
