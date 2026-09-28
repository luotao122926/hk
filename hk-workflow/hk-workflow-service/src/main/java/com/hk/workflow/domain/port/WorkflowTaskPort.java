package com.hk.workflow.domain.port;

import java.util.Map;

/**
 * 工作流任务状态变更端口。
 *
 * @author hk
 */
public interface WorkflowTaskPort {

    /** @param taskId 任务标识 @param variables 最小流程变量 */
    void approve(String taskId, Map<String, Object> variables);

    /** @param processInstanceId 流程实例标识 @param targetNodeCode 目标节点编码 */
    void returnTo(String processInstanceId, String targetNodeCode);

    /** @param taskId 任务标识 @param targetUserId 目标用户标识 */
    void transfer(String taskId, String targetUserId);

    /** @param taskId 任务标识 @param targetUserId 目标用户标识 */
    void delegate(String taskId, String targetUserId);

    /** @param taskId 任务标识 @param variables 最小流程变量 */
    void resolveDelegation(String taskId, Map<String, Object> variables);
}
