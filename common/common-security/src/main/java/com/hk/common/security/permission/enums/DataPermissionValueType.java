package com.hk.common.security.permission.enums;

import com.hk.common.core.exception.ServiceException;

/**
 * 数据权限过滤值来源，枚举名称与接口及数据库编码保持一致。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
public enum DataPermissionValueType {

    /**
     * 配置的固定值。
     */
    FIXED,

    /**
     * 当前登录用户标识。
     */
    CURRENT_USER,

    /**
     * 当前登录用户的部门标识。
     */
    CURRENT_DEPT;

    /**
     * 解析过滤值来源，未知来源拒绝执行。
     *
     * @param code 来源编码
     * @return 值来源
     * @throws ServiceException 编码为空或不受支持时抛出
     */
    public static DataPermissionValueType fromCode(String code) {
        if (code != null) {
            try {
                return valueOf(code);
            } catch (IllegalArgumentException exception) {
                throw new ServiceException("不支持的数据权限值来源：" + code);
            }
        }
        throw new ServiceException("数据权限值来源不能为空");
    }
}
