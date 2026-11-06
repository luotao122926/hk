package com.hk.workflow.domain.port;

import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;

/**
 * 业务服务工作流回调远程调用端口。
 *
 * @author hk
 * @date 2026-09-24 17:07:39
 */
public interface WorkflowCallbackInvoker {

    /**
     * 向业务服务投递工作流回调事件。
     *
     * @param targetService 目标服务
     * @param event         工作流事件
     * @return 业务回调处理结果
     */
    WorkflowCallbackResult handleCallback(String targetService, WorkflowEvent event);
}
