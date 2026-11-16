package com.hk.system.permission.service;

import com.hk.common.core.exception.ServiceException;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;

import java.util.Map;
import java.util.Set;

/**
 * 统一加载角色、页面资源和数据权限的业务接口。
 *
 * @author hk
 * @date 2026-10-15 17:45:00
 */
public interface IPermissionService {

    /**
     * 复用一次角色查询，同步填充角色标识、页面资源树和数据权限快照。
     *
     * @param loginUser 已包含数据库最新用户信息的登录上下文
     * @throws ServiceException 当前用户信息缺失时抛出
     */
    void loadPermissions(LoginUser loginUser);

    /**
     * 获取页面列权限范围。
     *
     * @param resource 当前用户资源权限树
     * @return 页面资源键与列权限编码集合映射
     */
    Map<String, Set<String>> getColumnPermissionScopes(PermissionResource resource);
}
