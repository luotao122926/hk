package com.hk.basicdata.routing.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 标准工序关联资源池的主备优先级。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public enum StandardRoutingPoolPriority implements BaseCodeEnum {

    /**
     * 主用资源池。
     */
    MAIN("主"),

    /**
     * 备用资源池。
     */
    BACK("备");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    StandardRoutingPoolPriority(String value) {
        this.value = value;
    }

    /**
     * 获取存储编码。
     *
     * @return 英文编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取中文名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}
