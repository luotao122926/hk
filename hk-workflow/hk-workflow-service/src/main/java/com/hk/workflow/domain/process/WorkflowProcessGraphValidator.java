package com.hk.workflow.domain.process;

import com.hk.workflow.constant.WorkflowModelConstants;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowNodeType;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工作流模型图结构与可达性校验器。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
final class WorkflowProcessGraphValidator {

    /**
     * 校验所有节点的入出线约束以及起止节点可达性。
     *
     * @param nodeTypes   节点类型映射
     * @param gatewayRoles 分支编排角色映射
     * @param outgoing    节点出线映射
     * @param incoming    节点入线映射
     * @param startNodeId 开始节点编码
     */
    void validate(Map<String, WorkflowNodeType> nodeTypes,
                  Map<String, String> gatewayRoles,
                  Map<String, List<String>> outgoing,
                  Map<String, List<String>> incoming,
                  String startNodeId) {
        for (Map.Entry<String, WorkflowNodeType> entry : nodeTypes.entrySet()) {
            String nodeId = entry.getKey();
            WorkflowNodeType nodeType = entry.getValue();
            if (nodeType != WorkflowNodeType.START && incoming.get(nodeId).isEmpty()) {
                throw new ServiceException("流程节点缺少入线: " + nodeId);
            }
            if (nodeType != WorkflowNodeType.END && outgoing.get(nodeId).isEmpty()) {
                throw new ServiceException("流程节点缺少出线: " + nodeId);
            }
            String role = gatewayRoles.get(nodeId);
            boolean gateway = Set.of(WorkflowNodeType.CONDITION, WorkflowNodeType.PARALLEL).contains(nodeType);
            if (role != null && (!gateway || !Set.of(WorkflowModelConstants.GATEWAY_SPLIT, WorkflowModelConstants.GATEWAY_JOIN, WorkflowModelConstants.GATEWAY_ROUTE).contains(role))) {
                throw new ServiceException("分支编排角色非法: " + nodeId);
            }
            if (gateway) {
                int inCount = incoming.get(nodeId).size();
                int outCount = outgoing.get(nodeId).size();
                if (WorkflowModelConstants.GATEWAY_ROUTE.equals(role) && (inCount != 1 || outCount != 1)) {
                    throw new ServiceException("条件路径节点必须为单入单出: " + nodeId);
                }
                if (WorkflowModelConstants.GATEWAY_JOIN.equals(role) && (inCount < 2 || outCount != 1)) {
                    throw new ServiceException("汇合节点至少需要两条入线且只能有一条出线: " + nodeId);
                }
                if ((role == null || WorkflowModelConstants.GATEWAY_SPLIT.equals(role)) && outCount < 2) {
                    throw new ServiceException("分支节点至少需要两条出线: " + nodeId);
                }
            }
        }
        Set<String> reachable = traverse(Set.of(startNodeId), outgoing);
        if (reachable.size() != nodeTypes.size()) {
            throw new ServiceException("流程存在从开始节点不可达的孤立节点");
        }
        Set<String> endNodes = new HashSet<>();
        nodeTypes.forEach((nodeId, nodeType) -> {
            if (nodeType == WorkflowNodeType.END) {
                endNodes.add(nodeId);
            }
        });
        if (traverse(endNodes, incoming).size() != nodeTypes.size()) {
            throw new ServiceException("流程存在无法到达结束节点的路径");
        }
    }

    /**
     * 按邻接表遍历节点集合。
     *
     * @param starts    起始节点集合
     * @param adjacency 邻接表
     * @return 可达节点集合
     */
    private Set<String> traverse(Set<String> starts, Map<String, List<String>> adjacency) {
        Set<String> visited = new HashSet<>();
        ArrayDeque<String> queue = new ArrayDeque<>(starts);
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            if (visited.add(current)) {
                queue.addAll(adjacency.getOrDefault(current, List.of()));
            }
        }
        return visited;
    }
}
