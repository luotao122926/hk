package com.hk.workflow.domain.port;

import java.util.Map;

/**
 * 工作流运行时端口。
 *
 * @author hk
 */
public interface WorkflowRuntimePort {

    /**
     * 启动流程实例。
     *
     * @param processDefinitionId 流程定义标识
     * @param applicationId       全局申请标识
     * @param title               申请标题
     * @param variables           最小流程变量
     * @return 流程实例标识
     */
    String start(String processDefinitionId, String applicationId, String title, Map<String, Object> variables);

}
