package com.hk.workflow.client.support;

/**
 * 业务服务注册的工作流数据对象类型，不依赖表单设计表。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public interface WorkflowDataDefinition {

    /**
     * 返回稳定业务类型。
     *
     * @return 业务类型枚举编码
     */
    String businessType();

    /**
     * 返回声明字段注解的提交对象类型。
     *
     * @return 提交对象类型
     */
    Class<?> dataClass();
}
