package com.hk.workflow.domain.process;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.workflow.constant.WorkflowAssigneeConstants;
import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.constant.WorkflowNotificationConstants;
import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.domain.enums.WorkflowFieldPermission;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowNodeType;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.support.WorkflowDataCodec;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 工作流设计模型发布门禁校验器。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component
public class WorkflowProcessModelValidator {

    /**
     * 需要配置核心人员规则的节点类型。
     */
    private static final Set<WorkflowNodeType> ASSIGNEE_NODE_TYPES = Set.of(
            WorkflowNodeType.APPROVAL, WorkflowNodeType.COUNTERSIGN, WorkflowNodeType.CC);

    /**
     * 节点允许使用的字段权限。
     */
    private static final Set<String> FIELD_PERMISSIONS = Set.of(WorkflowFieldPermission.VISIBLE.name(), WorkflowFieldPermission.HIDDEN.name());

    /**
     * 节点允许配置的通知通道。
     */
    private static final Set<String> NOTIFICATION_CHANNELS = Set.of(WorkflowNotificationConstants.IN_APP_CHANNEL, MessageChannelType.MAIL.name(), MessageChannelType.SMS.name());

    private final ApprovalAssigneeRuleRegistry approvalRuleRegistry;
    private final WorkflowProcessGraphValidator graphValidator;

    /**
     * 创建流程设计模型校验器。
     *
     * @param approvalRuleRegistry 核心审批人规则注册中心
     */
    public WorkflowProcessModelValidator(ApprovalAssigneeRuleRegistry approvalRuleRegistry) {
        this.approvalRuleRegistry = approvalRuleRegistry;
        this.graphValidator = new WorkflowProcessGraphValidator();
    }

    /**
     * 校验流程草稿的结构、连线和审批规则配置。
     *
     * @param modelJson 流程设计模型 JSON
     */
    public void validate(String modelJson) {
        validateModel(modelJson);
    }

    /**
     * 在流程版本发布时校验流程对发布字段契约的引用。
     *
     * @param modelJson      流程设计模型 JSON
     * @param businessType   稳定业务类型编码
     */
    public void validateForPublish(String modelJson, String businessType) {
        JSONObject model = validateModel(modelJson);
        String modelBusinessType = model.getString(WorkflowModelConstants.BUSINESS_TYPE);
        if (modelBusinessType != null && !businessType.equalsIgnoreCase(modelBusinessType.trim())) {
            throw new ServiceException("流程模型业务类型与发布业务类型不一致");
        }
        List<WorkflowFieldDefinition> definitions = model.getList(WorkflowModelConstants.FIELDS, WorkflowFieldDefinition.class);
        try {
            WorkflowDataCodec.validateDefinitions(definitions == null ? List.of() : definitions);
        } catch (IllegalArgumentException exception) {
            throw new ServiceException(exception.getMessage());
        }
        Map<String, JSONObject> fieldMetadata = new HashMap<>();
        indexFields(model.getJSONArray(WorkflowModelConstants.FIELDS), "", fieldMetadata);
        Map<String, String> formFields = new HashMap<>();
        fieldMetadata.forEach((key, field) -> formFields.put(key, field.getString(WorkflowModelConstants.DATA_TYPE)));
        JSONArray nodes = model.getJSONArray(WorkflowModelConstants.NODES);
        for (int index = 0; index < nodes.size(); index++) {
            validateFormReferences(nodes.getJSONObject(index), formFields);
        }
        for (Object value : model.getJSONArray(WorkflowModelConstants.EDGES)) {
            JSONObject edge = value instanceof JSONObject object ? object : JSONObject.from(value);
            JSONObject condition = edge.getJSONObject(WorkflowModelConstants.CONDITION);
            if (condition != null) {
                WorkflowBranchConditionSupport.validateField(condition, fieldMetadata.get(condition.getString(WorkflowModelConstants.FIELD)));
            }
        }
    }

    /**
     * 校验并返回流程设计对象。
     *
     * @param modelJson 流程设计模型 JSON
     * @return 已通过基础解析的流程设计对象
     */
    private JSONObject validateModel(String modelJson) {
        JSONObject model = WorkflowProcessModelSupport.parse(modelJson);
        JSONArray nodes = model.getJSONArray(WorkflowModelConstants.NODES);
        JSONArray edges = model.getJSONArray(WorkflowModelConstants.EDGES);
        if (nodes.isEmpty()) {
            throw new ServiceException("流程模型至少需要一个节点");
        }
        Map<String, WorkflowNodeType> nodeTypes = new HashMap<>();
        Map<String, String> gatewayRoles = new HashMap<>();
        Map<String, List<String>> outgoing = new HashMap<>();
        Map<String, List<String>> incoming = new HashMap<>();
        Set<String> selectionKeys = new HashSet<>();
        String startNodeId = null;
        int endCount = 0;

        for (int index = 0; index < nodes.size(); index++) {
            JSONObject node = nodes.getJSONObject(index);
            String nodeId = WorkflowProcessModelSupport.nodeId(node);
            WorkflowNodeType nodeType = parseNodeType(node);
            if (nodeId == null || !nodeId.matches(WorkflowModelConstants.NODE_CODE_PATTERN)
                    || nodeTypes.putIfAbsent(nodeId, nodeType) != null) {
                throw new ServiceException("流程节点编码非法或重复: " + nodeId);
            }
            outgoing.put(nodeId, new ArrayList<>());
            if (node.getString(WorkflowModelConstants.GATEWAY_ROLE) != null) {
                gatewayRoles.put(nodeId, node.getString(WorkflowModelConstants.GATEWAY_ROLE));
            }
            incoming.put(nodeId, new ArrayList<>());
            if (nodeType == WorkflowNodeType.START) {
                if (startNodeId != null) {
                    throw new ServiceException("流程必须且只能有一个开始节点");
                }
                startNodeId = nodeId;
            } else if (nodeType == WorkflowNodeType.END) {
                endCount++;
            }
            validateNodePolicy(node, nodeId, nodeType, selectionKeys);
        }
        if (startNodeId == null || endCount == 0) {
            throw new ServiceException("流程必须且只能有一个开始节点，并至少有一个结束节点");
        }

        Set<String> edgeKeys = new HashSet<>();
        Set<String> defaultSources = new HashSet<>();
        for (int index = 0; index < edges.size(); index++) {
            JSONObject edge = edges.getJSONObject(index);
            String source = edge.getString(WorkflowModelConstants.SOURCE);
            String target = edge.getString(WorkflowModelConstants.TARGET);
            if (!nodeTypes.containsKey(source) || !nodeTypes.containsKey(target)) {
                throw new ServiceException("流程连线引用了不存在的节点");
            }
            if (source.equals(target) || !edgeKeys.add(source + "\u0000" + target)) {
                throw new ServiceException("流程连线不能自循环或重复: " + source + " -> " + target);
            }
            if (nodeTypes.get(source) == WorkflowNodeType.END || nodeTypes.get(target) == WorkflowNodeType.START) {
                throw new ServiceException("开始节点不能有入线，结束节点不能有出线");
            }
            String conditionExpression = edge.getString(WorkflowModelConstants.CONDITION_EXPRESSION);
            if (conditionExpression != null && !conditionExpression.isBlank()) {
                throw new ServiceException("流程连线不允许直接提交 UEL、SpEL 或 JavaScript 表达式");
            }
            JSONObject condition = edge.getJSONObject(WorkflowModelConstants.CONDITION);
            if (condition != null && !Set.of(WorkflowNodeType.CONDITION, WorkflowNodeType.PARALLEL).contains(nodeTypes.get(source))) {
                throw new ServiceException("只有条件分支和并行分支允许配置判断条件");
            }
            WorkflowBranchConditionSupport.validate(condition);
            if (Boolean.TRUE.equals(edge.getBoolean(WorkflowModelConstants.DEFAULT_FLOW))) {
                if (nodeTypes.get(source) != WorkflowNodeType.CONDITION || condition != null || !defaultSources.add(source)) {
                    throw new ServiceException("条件分支最多配置一条无条件的默认连线");
                }
            }
            outgoing.get(source).add(target);
            incoming.get(target).add(source);
        }
        graphValidator.validate(nodeTypes, gatewayRoles, outgoing, incoming, startNodeId);
        return model;
    }

    /**
     * 校验单个节点的规则和动作配置。
     *
     * @param node          节点对象
     * @param nodeId        节点编码
     * @param nodeType      节点类型
     * @param selectionKeys 已使用的发起人选人键
     */
    private void validateNodePolicy(JSONObject node, String nodeId, WorkflowNodeType nodeType,
                                    Set<String> selectionKeys) {
        if (ASSIGNEE_NODE_TYPES.contains(nodeType)) {
            String ruleCode = node.getString(WorkflowModelConstants.ASSIGNEE_RULE_CODE);
            if (ruleCode == null || ruleCode.isBlank()) {
                throw new ServiceException("人员节点必须选择审批人规则: " + nodeId);
            }
            ApprovalRuleCode code;
            try {
                code = ApprovalRuleCode.valueOf(ruleCode.trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                throw new ServiceException("流程模型包含不支持的审批人规则: " + ruleCode);
            }
            JSONObject ruleParams = WorkflowProcessModelSupport.ruleParams(node);
            if (ruleParams == null) {
                throw new ServiceException("人员节点必须配置审批人规则参数: " + nodeId);
            }
            try {
                approvalRuleRegistry.validate(code, nodeType, ruleParams);
            } catch (IllegalArgumentException exception) {
                throw new ServiceException(exception.getMessage());
            }
            if (code == ApprovalRuleCode.SPECIFIED_USERS && nodeType == WorkflowNodeType.APPROVAL
                    && ruleParams.getJSONArray(WorkflowAssigneeConstants.USER_IDS).size() != 1) {
                throw new ServiceException("审批节点指定人员必须且只能选择一人: " + nodeId);
            }
            if (code == ApprovalRuleCode.STARTER_SELECTED) {
                String selectionKey = ruleParams.getString(WorkflowAssigneeConstants.SELECTION_KEY);
                if (selectionKey == null || selectionKey.isBlank() || !selectionKeys.add(selectionKey.trim())) {
                    throw new ServiceException("发起人选人 selectionKey 不能为空或重复: " + selectionKey);
                }
            }
        }
        JSONArray allowedActions = node.getJSONArray(WorkflowModelConstants.ALLOWED_ACTIONS);
        if (allowedActions != null) {
            for (int index = 0; index < allowedActions.size(); index++) {
                try {
                    WorkflowAction.valueOf(allowedActions.getString(index));
                } catch (IllegalArgumentException exception) {
                    throw new ServiceException("节点包含不支持的审批动作: " + allowedActions.getString(index));
                }
            }
        }
        JSONObject permissions = node.getJSONObject(WorkflowModelConstants.FIELD_PERMISSIONS);
        if (permissions != null) {
            permissions.forEach((field, value) -> {
                String permission = String.valueOf(value).toUpperCase();
                if (!FIELD_PERMISSIONS.contains(permission)) {
                    throw new ServiceException("节点字段权限不受支持: " + field + "=" + value);
                }
                permissions.put(field, permission);
            });
        }
        validateNotificationPolicy(node.getJSONObject(WorkflowModelConstants.NOTIFICATION_POLICY), nodeId);
    }

    /**
     * 校验节点通知策略只包含受控布尔开关和渠道数组。
     *
     * @param policy 通知策略
     * @param nodeId 节点编码
     */
    private static void validateNotificationPolicy(JSONObject policy, String nodeId) {
        if (policy == null) {
            return;
        }
        Set<String> fields = Set.of(WorkflowModelConstants.ON_ENTER, WorkflowModelConstants.CHANNELS);
        for (String field : policy.keySet()) {
            if (!fields.contains(field)) {
                throw new ServiceException("节点通知策略包含未知属性: " + nodeId + "." + field);
            }
        }
        Object onEnter = policy.get(WorkflowModelConstants.ON_ENTER);
        if (onEnter != null && !(onEnter instanceof Boolean)) {
            throw new ServiceException("节点通知开关必须为布尔值: " + nodeId + ".onEnter");
        }
        JSONArray channels = policy.getJSONArray(WorkflowModelConstants.CHANNELS);
        if (channels == null) {
            return;
        }
        for (Object value : channels) {
            if (!(value instanceof String channel) || channel.isBlank()) {
                throw new ServiceException("节点通知渠道必须为非空字符串数组: " + nodeId);
            }
            String[] parts = channel.trim().split(":", 2);
            String channelType = parts[0].toUpperCase(Locale.ROOT);
            if (!NOTIFICATION_CHANNELS.contains(channelType)
                    || (WorkflowNotificationConstants.IN_APP_CHANNEL.equals(channelType) && parts.length > 1)) {
                throw new ServiceException("节点包含不支持的通知渠道: " + nodeId + "." + channel);
            }
        }
    }

    /**
     * 解析节点类型并转换为稳定枚举。
     *
     * @param node 节点对象
     * @return 节点类型
     */
    private static WorkflowNodeType parseNodeType(JSONObject node) {
        String nodeType = WorkflowProcessModelSupport.nodeType(node);
        try {
            return WorkflowNodeType.valueOf(nodeType);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new ServiceException("流程模型包含不支持的节点类型: " + nodeType);
        }
    }

    /**
     * 递归索引对象字段，子数据集保留结构用于展示。
     *
     * @param fields 当前字段定义
     * @param prefix 上级字段路径
     * @param result 字段索引
     */
    private static void indexFields(JSONArray fields, String prefix, Map<String, JSONObject> result) {
        if (fields == null) {
            return;
        }
        for (Object value : fields) {
            JSONObject field = value instanceof JSONObject object ? object : JSONObject.from(value);
            String path = prefix + field.getString(WorkflowModelConstants.KEY);
            result.put(path, field);
            if (WorkflowDataType.OBJECT.name().equals(field.getString(WorkflowModelConstants.DATA_TYPE))) {
                indexFields(field.getJSONArray(WorkflowModelConstants.CHILDREN), path + ".", result);
            }
        }
    }

    /**
     * 校验节点引用的业务字段都存在于待发布字段契约。
     *
     * @param node       节点对象
     * @param formFields 业务字段映射
     */
    private static void validateFormReferences(JSONObject node, Map<String, String> formFields) {
        JSONArray bindings = node.getJSONArray(WorkflowModelConstants.FORM_FIELD_BINDINGS);
        if (bindings != null) {
            for (int index = 0; index < bindings.size(); index++) {
                requireFormField(formFields, bindings.getString(index));
            }
        }
        JSONObject permissions = node.getJSONObject(WorkflowModelConstants.FIELD_PERMISSIONS);
        if (permissions != null) {
            permissions.keySet().forEach(fieldKey -> requireFormField(formFields, fieldKey));
        }
        if (ApprovalRuleCode.FORM_FIELD_USERS.name().equals(node.getString(WorkflowModelConstants.ASSIGNEE_RULE_CODE))) {
            JSONObject parameters = WorkflowProcessModelSupport.ruleParams(node);
            String fieldKey = parameters == null ? null : parameters.getString(WorkflowAssigneeConstants.FIELD_KEY);
            String dataType = requireFormField(formFields, fieldKey);
            if (!Set.of(WorkflowModelConstants.LEGACY_API_DATA_TYPE, WorkflowModelConstants.LEGACY_ARRAY_DATA_TYPE, WorkflowDataType.STRING.name()).contains(dataType)) {
                throw new ServiceException("业务字段人员规则引用了不兼容的字段: " + fieldKey);
            }
        }
    }

    /**
     * 断言业务字段存在并返回其数据类型。
     *
     * @param formFields 业务字段映射
     * @param fieldKey   字段编码
     * @return 字段数据类型
     */
    private static String requireFormField(Map<String, String> formFields, String fieldKey) {
        String dataType = fieldKey == null ? null : formFields.get(fieldKey);
        if (dataType == null) {
            throw new ServiceException("流程节点引用了不存在的业务字段: " + fieldKey);
        }
        return dataType;
    }
}
