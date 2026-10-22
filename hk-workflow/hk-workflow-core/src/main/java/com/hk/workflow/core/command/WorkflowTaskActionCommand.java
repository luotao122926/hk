package com.hk.workflow.core.command;

import com.hk.workflow.core.enums.WorkflowAction;

import java.util.List;

/**
 * 对外统一任务动作命令。
 *
 * @param applicationId   申请标识
 * @param taskId          任务标识
 * @param action          动作
 * @param actionId        动作幂等标识
 * @param expectedVersion 申请期望版本
 * @param comment         审批意见
 * @param targetNodeCode  目标节点编码
 * @param targetUserIds   目标用户标识
 * @param reason          操作原因
 * @author hk
 */
public record WorkflowTaskActionCommand(
        String applicationId,
        String taskId,
        WorkflowAction action,
        String actionId,
        Integer expectedVersion,
        String comment,
        String targetNodeCode,
        List<String> targetUserIds,
        String reason) {

    /**
     * 复制可变集合，避免命令在运行期被外部修改。
     */
    public WorkflowTaskActionCommand {
        targetUserIds = targetUserIds == null ? List.of() : List.copyOf(targetUserIds);
    }
}
