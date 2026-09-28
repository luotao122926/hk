package com.hk.workflow.core.spi;

import com.hk.workflow.core.context.WorkflowCallbackContext;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.model.WorkflowCallbackResult;

import java.util.Set;

/**
 * 工作流标准事件业务回调。
 *
 * @author hk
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
     * @param context 回调上下文
     * @return 整体处理结果
     */
    WorkflowCallbackResult handle(WorkflowCallbackContext context);
}
