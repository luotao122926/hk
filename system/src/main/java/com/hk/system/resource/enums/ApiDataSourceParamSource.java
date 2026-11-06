package com.hk.system.resource.enums;

/**
 * 页面列接口参数来源，枚举名称与数据来源配置编码保持一致。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
public enum ApiDataSourceParamSource {

    /**
     * 配置的固定值。
     */
    FIXED,

    /**
     * 查询条件中的字段。
     */
    QUERY_FIELD,

    /**
     * 表单字段。
     */
    FORM_FIELD,

    /**
     * 页面权限上下文。
     */
    CONTEXT,

    /**
     * 路由参数。
     */
    ROUTE
}
