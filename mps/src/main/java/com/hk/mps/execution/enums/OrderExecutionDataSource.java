package com.hk.mps.execution.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 订单行执行数据的回传渠道，一期手工、二期客户接口。
 *
 * @author hk
 * @date 2026-11-09 14:14:42
 */
public enum OrderExecutionDataSource implements BaseCodeEnum {

    /**
     * 通过客户接口回传。
     */
    CUSTOMER_INTERFACE("客户接口"),

    /**
     * 通过手工维护或导入回传。
     */
    MANUAL("手工");

    /**
     * 渠道中文展示值。
     */
    private final String value;

    /**
     * 创建回传渠道。
     *
     * @param value 中文展示值
     */
    OrderExecutionDataSource(String value) {
        this.value = value;
    }

    /**
     * 获取稳定渠道编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取渠道展示值。
     *
     * @return 中文渠道名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
