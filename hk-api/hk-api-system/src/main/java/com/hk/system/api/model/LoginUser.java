package com.hk.system.api.model;

import com.hk.system.api.domain.vo.SysUserVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Set;

/**
 * 用户信息
 *
 * @author hk
 * @date 2026-07-23 14:30:00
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
     * Complete permission tree loaded at login and cached in Redis.
     */
    private PermissionResource permissionResource;

    /**
     * 用户信息
     */
    private SysUserVO sysUser;

}
