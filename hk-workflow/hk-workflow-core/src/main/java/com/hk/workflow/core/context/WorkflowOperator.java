package com.hk.workflow.core.context;

/**
 * 工作流操作人上下文。
 *
 * @param userId        用户标识
 * @param userName      用户名称
 * @param departmentId  部门标识
 * @param traceId       链路追踪标识
 * @author hk
 * @date 2026-09-22 15:10:00
 */
public record WorkflowOperator(
        String userId,
        String userName,
        String departmentId,
        String traceId) {
}
