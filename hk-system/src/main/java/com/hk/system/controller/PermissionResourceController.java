package com.hk.system.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysUser;
import com.hk.system.domain.vo.PermissionResource;
import com.hk.system.service.IPermissionResourceService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/permission")
public class PermissionResourceController {
    @Resource
    private IPermissionResourceService permissionResourceService;

    @GetMapping("/resource")
    public AjaxResult resource() {
        SysUser user = SecurityUtils.getLoginUser().getSysUser();
        PermissionResource resource = permissionResourceService.getResource(user);
        return AjaxResult.success(resource);
    }
}
