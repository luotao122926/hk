package com.hk.common.security.auth.model;

import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.security.permission.model.PermissionResource;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 认证、权限与租户路由共用的登录身份契约。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public interface LoginIdentity extends Serializable {

    /**
     * 获取会话标识。
     *
     * @return 会话标识
     */
    String getToken();

    /**
     * 设置会话标识。
     *
     * @param value 会话标识
     */
    void setToken(String value);

    /**
     * 获取登录用户标识。
     *
     * @return 登录用户标识
     */
    Long getUserid();

    /**
     * 设置登录用户标识。
     *
     * @param value 登录用户标识
     */
    void setUserid(Long value);

    /**
     * 获取登录账号。
     *
     * @return 登录账号
     */
    String getUsername();

    /**
     * 设置登录账号。
     *
     * @param value 登录账号
     */
    void setUsername(String value);

    /**
     * 获取登录时间戳。
     *
     * @return 登录时间戳
     */
    Long getLoginTime();

    /**
     * 设置登录时间戳。
     *
     * @param value 登录时间戳
     */
    void setLoginTime(Long value);

    /**
     * 获取过期时间戳。
     *
     * @return 过期时间戳
     */
    Long getExpireTime();

    /**
     * 设置过期时间戳。
     *
     * @param value 过期时间戳
     */
    void setExpireTime(Long value);

    /**
     * 获取登录来源地址。
     *
     * @return 登录来源地址
     */
    String getIpaddr();

    /**
     * 设置登录来源地址。
     *
     * @param value 登录来源地址
     */
    void setIpaddr(String value);

    /**
     * 获取角色编码集合。
     *
     * @return 角色编码集合
     */
    Set<String> getRoles();

    /**
     * 获取基础用户身份。
     *
     * @return 基础用户身份
     */
    UserIdentity getSysUser();

    /**
     * 获取权限资源树。
     *
     * @return 权限资源树
     */
    PermissionResource getPermissionResource();

    /**
     * 获取数据权限快照。
     *
     * @return 数据权限快照
     */
    DataScopePermission getDataPermission();

    /**
     * 获取默认租户标识。
     *
     * @return 默认租户标识
     */
    Long getDefaultTenantId();

    /**
     * 获取授权租户与数据源映射。
     *
     * @return 授权租户与数据源映射
     */
    Map<String, String> getTenantDataSourceKeys();

    /**
     * 获取授权租户标识集合。
     *
     * @return 授权租户标识集合
     */
    List<Long> getTenantIds();
}
