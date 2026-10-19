package com.hk.workflow.domain.dto;

import com.hk.workflow.core.enums.WorkflowAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 统一任务动作浏览器请求。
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
public record WorkflowTaskActionDTO(
        @NotBlank String applicationId,
        @NotBlank String taskId,
        @NotNull WorkflowAction action,
        @NotBlank String actionId,
        @NotNull Integer expectedVersion,
        String comment,
        String targetNodeCode,
        List<String> targetUserIds,
        String reason) {
}
