package com.hk.common.security.permission.enums;

import com.hk.common.core.exception.ServiceException;

/**
 * 数据权限过滤运算符，枚举名称保持与接口和数据库中的编码一致。
 *
 * @author hk
 * @date 2026-10-15 09:55:00
 */
public enum DataPermissionOperator {

    /**
     * 等于。
     */
    EQ,

    /**
     * 不等于。
     */
    NE,

    /**
     * 大于。
     */
    GT,

    /**
     * 大于等于。
     */
    GE,

    /**
     * 小于。
     */
    LT,

    /**
     * 小于等于。
     */
    LE,

    /**
     * 包含于指定集合。
     */
    IN,

    /**
     * 不包含于指定集合。
     */
    NOT_IN,

    /**
     * 位于闭区间内。
     */
    BETWEEN,

    /**
     * 文本模糊匹配。
     */
    LIKE,

    /**
     * 值为空。
     */
    IS_NULL,

    /**
     * 值不为空。
     */
    IS_NOT_NULL;

    /**
     * 按稳定编码解析运算符，不接受空值或未知编码。
     *
     * @param code 接口或数据库中的运算符编码
     * @return 对应运算符
     * @throws ServiceException 运算符编码不受支持时抛出
     */
    public static DataPermissionOperator fromCode(String code) {
        if (code != null) {
            try {
                return valueOf(code);
            } catch (IllegalArgumentException ex) {
                throw new ServiceException("不支持的数据权限运算符：" + code);
            }
        }
        throw new ServiceException("数据权限运算符不能为空");
    }
}
