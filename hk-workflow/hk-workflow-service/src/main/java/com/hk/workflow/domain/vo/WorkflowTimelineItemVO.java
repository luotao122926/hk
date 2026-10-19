package com.hk.workflow.domain.vo;

import java.util.Date;

/**
 * 工作流审批时间线条目。
 *
 * @param action       动作
 * @param taskId       任务标识
 * @param nodeCode     节点编码
 * @param comment      审批意见
 * @param operatorId   操作人标识
 * @param operatorName 操作人名称
 * @param occurredAt   发生时间
 * @author hk
 */
public record WorkflowTimelineItemVO(
        String action, String taskId, String nodeCode, String comment,
        String operatorId, String operatorName, Date occurredAt) {
}
