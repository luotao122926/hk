package com.hk.workflow.api.constant;

/**
 * 工作流服务间接口路径常量。
 *
 * @author hk
 * @date 2026-09-28 10:49:13
 */
public final class WorkflowApiPaths {

    /**
     * 流程提交接口路径。
     */
    public static final String SUBMIT = "/internal/workflow/submit";

    /**
     * 流程回调接口路径。
     */
    public static final String CALLBACK = "/internal/workflow/callback";

    /**
     * 禁止创建接口路径常量实例。
     */
    private WorkflowApiPaths() {
    }
}
