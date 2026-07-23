package com.hk.system.api.model;

import com.hk.system.api.domain.SysUser;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

/**
 * 用户信息
 *
 * @author hk
 */
@Setter
@Getter
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户唯一标识
     */
    private String token;

    /**
     * 用户名id
     */
    private Long userid;

    /**
     * 用户名
     */
    private String username;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;

    /**
     * 登录IP地址
     */
    private String ipaddr;

    /**
     * 角色列表
     */
    private Set<String> roles;

    /**
     * Column permissions keyed by systemId:menuId:pageId.
     */
    private Map<String, Set<String>> columnPermissionScopes;

    /**
     * 用户信息
     */
    private SysUser sysUser;

}
