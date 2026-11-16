package com.hk.common.security.auth.model;


/**
 * 安全组件需要的最小用户身份契约。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public interface UserIdentity {

    /**
     * 获取用户标识。
     *
     * @return 用户标识
     */
    Long getId();

    /**
     * 获取用户账号。
     *
     * @return 用户账号
     */
    String getUserName();

    /**
     * 获取部门标识。
     *
     * @return 部门标识
     */
    Long getDeptId();

    /**
     * 获取用户类型。
     *
     * @return 用户类型
     */
    String getUserType();
}
