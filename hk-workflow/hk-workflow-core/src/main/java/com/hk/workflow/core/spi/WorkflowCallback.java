package com.hk.workflow.core.spi;

import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;

import java.util.Set;

/**
 * 工作流标准事件业务回调。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
public interface WorkflowCallback extends WorkflowExtensionHandler {

    /**
     * 返回需要处理的事件类型。
     *
     * @return 事件类型集合
     */
    Set<WorkflowEventType> eventTypes();

    /**
     * 处理完整流程事件。
     *
     * @param event 完整工作流事件
     * @return 整体处理结果
     */
    WorkflowCallbackResult handle(WorkflowEvent event);
}
