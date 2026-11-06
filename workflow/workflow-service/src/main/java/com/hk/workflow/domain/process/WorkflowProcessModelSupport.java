package com.hk.workflow.domain.process;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.constant.WorkflowModelConstants;

import java.util.Locale;

/**
 * 工作流设计模型字段兼容与读取工具。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowProcessModelSupport {

    private WorkflowProcessModelSupport() {
    }

    /**
     * 解析流程设计模型。
     *
     * @param modelJson 流程设计 JSON
     * @return 流程设计对象
     */
    public static JSONObject parse(String modelJson) {
        try {
            JSONObject model = JSONObject.parseObject(modelJson);
            if (model == null || model.getJSONArray(WorkflowModelConstants.NODES) == null || model.getJSONArray(WorkflowModelConstants.EDGES) == null) {
                throw new ServiceException("流程模型必须包含 nodes 和 edges");
            }
            return model;
        } catch (ServiceException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ServiceException("流程模型不是有效 JSON");
        }
    }

    /**
     * 读取节点稳定编码。
     *
     * @param node 节点对象
     * @return 节点编码
     */
    public static String nodeId(JSONObject node) {
        return firstText(node, WorkflowModelConstants.NODE_ID, WorkflowModelConstants.ID);
    }

    /**
     * 读取节点类型并统一为大写。
     *
     * @param node 节点对象
     * @return 节点类型
     */
    public static String nodeType(JSONObject node) {
        String value = firstText(node, WorkflowModelConstants.NODE_TYPE, WorkflowModelConstants.TYPE);
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * 读取节点审批规则参数。
     *
     * @param node 节点对象
     * @return 规则参数
     */
    public static JSONObject ruleParams(JSONObject node) {
        JSONObject parameters = node.getJSONObject(WorkflowModelConstants.ASSIGNEE_RULE_PARAMS);
        return parameters == null ? node.getJSONObject(WorkflowModelConstants.RULE_PARAMS) : parameters;
    }

    /**
     * 读取节点显示名称。
     *
     * @param node 节点对象
     * @return 显示名称
     */
    public static String label(JSONObject node) {
        String label = firstText(node, WorkflowModelConstants.LABEL, WorkflowModelConstants.NAME);
        return label == null || label.isBlank() ? nodeId(node) : label.trim();
    }

    /**
     * 按稳定编码查找节点。
     *
     * @param model  流程设计模型
     * @param nodeId 节点编码
     * @return 节点对象，不存在时返回空
     */
    public static JSONObject findNode(JSONObject model, String nodeId) {
        JSONArray nodes = model.getJSONArray(WorkflowModelConstants.NODES);
        for (int index = 0; index < nodes.size(); index++) {
            JSONObject node = nodes.getJSONObject(index);
            if (nodeId.equals(nodeId(node))) {
                return node;
            }
        }
        return null;
    }

    /**
     * 按优先顺序读取当前协议键或兼容协议键。
     *
     * @param value      待读取对象
     * @param primaryKey 当前协议键
     * @param legacyKey  兼容协议键
     * @return 配置的文本值
     */
    private static String firstText(JSONObject value, String primaryKey, String legacyKey) {
        String text = value.getString(primaryKey);
        return text == null || text.isBlank() ? value.getString(legacyKey) : text;
    }
}
