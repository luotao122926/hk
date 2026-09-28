package com.hk.workflow.core.event;

import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowEventType;

import java.time.Instant;
import java.util.Map;

/**
 * 跨服务工作流标准事件。
 *
 * @param eventId           事件幂等标识
 * @param eventType         事件类型
 * @param eventVersion      事件协议版本
 * @param occurredAt        发生时间
 * @param sequence          申请内事件顺序号
 * @param applicationId     申请标识
 * @param rootApplicationId 根申请标识
 * @param businessType      业务类型
 * @param businessId        全局业务标识
 * @param formVersionId     表单版本标识
 * @param processInstanceId 流程实例标识
 * @param taskId            任务标识
 * @param operatorId        操作人标识
 * @param action            动作
 * @param payload           扩展载荷
 * @author hk
 */
public record WorkflowEvent(
        String eventId,
        WorkflowEventType eventType,
        int eventVersion,
        Instant occurredAt,
        long sequence,
        String applicationId,
        String rootApplicationId,
        String businessType,
        String businessId,
        String formVersionId,
        String processInstanceId,
        String taskId,
        String operatorId,
        WorkflowAction action,
        Map<String, Object> payload) {

    /**
     * 冻结事件载荷。
     */
    public WorkflowEvent {
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }
}
