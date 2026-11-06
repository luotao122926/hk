package com.hk.workflow.core.registry;

import com.hk.workflow.core.enums.WorkflowEventType;

/**
 * 工作流回调注册键。
 *
 * @param businessType 业务类型
 * @param eventType    事件类型
 * @author hk
 */
public record WorkflowCallbackKey(String businessType, WorkflowEventType eventType) {
}
