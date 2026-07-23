package com.hk.system.service;

import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;

public interface IPermissionResourceService {

    PermissionResource getResource(SysUser user);
}
