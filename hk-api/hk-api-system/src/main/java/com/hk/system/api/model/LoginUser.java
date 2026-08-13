package com.hk.system.api.model;

import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.system.api.domain.vo.SysUserVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户信息
 *
 * @author hk
 * @date 2026-08-13 00:00:00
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
     * 登录时加载并缓存到 Redis 的完整资源权限树。
     */
    private PermissionResource permissionResource;

    /**
     * 用户信息
     */
    private SysUserVO sysUser;

    /**
     * 登录后默认使用的租户标识。
     */
    private Long defaultTenantId;

    /**
     * 当前登录账号可访问租户与数据源键映射。
     */
    private Map<String, String> tenantDataSourceKeys;

    /**
     * 登录时从系统库计算的数据权限快照。
     */
    private DataScopeSnapshot dataScope;

    /**
     * 从租户数据源映射中获取当前登录账号可访问的租户标识集合。
     *
     * @return 可访问租户标识集合
     */
    public List<Long> getTenantIds() {
        if (tenantDataSourceKeys == null || tenantDataSourceKeys.isEmpty()) {
            return List.of();
        }
        List<Long> tenantIds = new ArrayList<>();
        for (String tenantId : tenantDataSourceKeys.keySet()) {
            tenantIds.add(Long.valueOf(tenantId));
        }
        tenantIds.sort(Comparator.naturalOrder());
        return tenantIds;
    }

}
