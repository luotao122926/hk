package com.hk.system.service;

import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;

/**
 * Provides permission resource trees for authenticated users.
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
public interface IPermissionResourceService {

    /**
     * Builds the resource tree for the authenticated user.
     *
     * @param user authenticated database user
     * @return resource tree filtered by user type and role grants
     */
    PermissionResource getResource(SysUser user);
}
