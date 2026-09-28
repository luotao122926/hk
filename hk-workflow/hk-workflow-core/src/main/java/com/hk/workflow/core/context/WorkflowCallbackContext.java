package com.hk.workflow.core.context;

import com.hk.workflow.core.event.WorkflowEvent;

/**
 * 工作流业务回调上下文。
 *
 * @param event 标准流程事件
 * @author hk
 */
public record WorkflowCallbackContext(WorkflowEvent event) {
}
