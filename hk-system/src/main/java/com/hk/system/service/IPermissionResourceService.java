package com.hk.system.service;

import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.User;

/**
 * 为已认证用户提供权限资源树。
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface IPermissionResourceService {

    /**
     * 构建已认证用户的权限资源树。
     *
     * @param user 已认证的数据库用户
     * @return 按用户类型和角色授权过滤后的资源树
     */
    PermissionResource getResource(User user);
}
