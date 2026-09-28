package com.hk.workflow.service.approval;

import com.hk.workflow.service.notification.WorkflowNotificationPublisher;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * 冻结流程版本的节点动作策略校验服务。
 *
 * @author hk
 * @date 2026-09-24 10:39:25
 */
@Service
public class WorkflowNodePolicyService {

    private static final Set<WorkflowAction> DEFAULT_ACTIONS = Set.of(
            WorkflowAction.APPROVE, WorkflowAction.REJECT_RETURN,
            WorkflowAction.TRANSFER, WorkflowAction.DELEGATE);

    private final IWorkflowProcessVersionService processVersionService;

    /**
     * 创建节点动作策略服务。
     *
     * @param processVersionService 流程版本持久化服务
     */
    public WorkflowNodePolicyService(IWorkflowProcessVersionService processVersionService) {
        this.processVersionService = processVersionService;
    }

    /**
     * 校验任务动作是否由当前节点显式允许。
     *
     * @param application 申请投影
     * @param nodeCode 当前节点编码
     * @param command 任务动作命令
     */
    public void validate(WorkflowApplication application, String nodeCode, WorkflowTaskActionCommand command) {
        WorkflowProcessVersion version = processVersionService.getById(application.getProcessVersionId());
        if (version == null) {
            throw new ServiceException("申请冻结的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(version.getModelJson());
        JSONObject node = WorkflowProcessModelSupport.findNode(model, nodeCode);
        if (node == null) {
            throw new ServiceException("当前任务节点不在冻结流程版本中");
        }
        JSONArray configured = node.getJSONArray("allowedActions");
        List<WorkflowAction> allowed = configured == null || configured.isEmpty()
                ? List.copyOf(DEFAULT_ACTIONS)
                : configured.stream().map(String::valueOf).map(this::parseAction).toList();
        if (!allowed.contains(command.action())) {
            throw new ServiceException("当前节点不允许执行该动作: " + command.action());
        }
        if (command.targetNodeCode() != null
                && WorkflowProcessModelSupport.findNode(model, command.targetNodeCode()) == null) {
            throw new ServiceException("退回目标节点不在冻结流程版本中");
        }
    }

    /**
     * 解析节点进入时启用的站外通知通道；返回空 Optional 表示关闭节点进入通知。
     *
     * @param application 申请投影
     * @param nodeCode    节点编码
     * @return 启用时返回不可变站外通道集合，未配置通道时返回空集合
     */
    public Optional<Set<String>> resolveEnterNotificationChannels(WorkflowApplication application, String nodeCode) {
        WorkflowProcessVersion version = processVersionService.getById(application.getProcessVersionId());
        if (version == null) {
            throw new ServiceException("申请冻结的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(version.getModelJson());
        JSONObject node = WorkflowProcessModelSupport.findNode(model, nodeCode);
        if (node == null) {
            throw new ServiceException("通知节点不在冻结流程版本中");
        }
        JSONObject policy = node.getJSONObject("notificationPolicy");
        if (policy != null && Boolean.FALSE.equals(policy.getBoolean("onEnter"))) {
            return Optional.empty();
        }
        JSONArray configured = policy == null ? null : policy.getJSONArray("channels");
        if (configured == null || configured.isEmpty()) {
            return Optional.of(Set.of());
        }
        Set<String> channels = new LinkedHashSet<>();
        configured.stream()
                .map(String::valueOf)
                .map(this::normalizeNotificationChannel)
                .filter(channel -> !WorkflowNotificationPublisher.IN_APP_CHANNEL.equals(channel))
                .forEach(channels::add);
        return Optional.of(Set.copyOf(channels));
    }

    /**
     * 规范化通知通道编码，并保留可选的次级发送类型。
     *
     * @param channel 原始通道编码
     * @return 规范化通道编码
     */
    private String normalizeNotificationChannel(String channel) {
        String[] parts = channel.trim().split(":", 2);
        String channelType = parts[0].toUpperCase(Locale.ROOT);
        return parts.length == 1 ? channelType : channelType + ":" + parts[1].trim();
    }

    private WorkflowAction parseAction(String value) {
        try {
            return WorkflowAction.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("流程版本包含不支持的节点动作: " + value);
        }
    }
}
