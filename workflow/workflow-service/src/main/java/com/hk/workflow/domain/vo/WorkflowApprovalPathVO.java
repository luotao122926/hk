package com.hk.workflow.domain.vo;

import java.util.List;

/**
 * 单据冻结版本的审批节点摘要，仅包含审批人和节点类型。
 *
 * @param nodes 审批节点列表，按冻结流程模型中的配置顺序返回
 * @author hk
 * @date 2026-10-13 18:00:00
 */
public record WorkflowApprovalPathVO(List<Node> nodes) {

    /**
     * 路径节点状态；已经过不代表审批结果为通过。
     *
     * @author hk
     * @date 2026-10-13 18:00:00
     */
    public enum NodeState {

        /**
         * 实例尚未经过该节点。
         */
        WAITING,

        /**
         * 实例当前正在该节点处理。
         */
        CURRENT,

        /**
         * 实例曾经经过该节点。
         */
        VISITED
    }

    /**
     * 审批节点摘要。
     *
     * @param nodeId       内部节点编码，用于连接和状态匹配
     * @param label        节点名称
     * @param approvalType 审批类型，例如审批、会签、或签
     * @param state        节点经过状态
     * @param participants 已经处理或当前处理该节点的人员名称
     * @author hk
     * @date 2026-10-13 18:00:00
     */
    public record Node(String nodeId, String label, String approvalType, NodeState state,
                       List<String> participants) {
    }
}
