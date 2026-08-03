package com.hk.system.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysUser;
import com.hk.system.service.IPermissionResourceService;
import com.hk.system.service.ISysUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前登录用户权限资源接口。
 *
 * @author hk
 * @date 2026-08-03 14:45:43
 */
@RestController
@RequestMapping("/permission")
public class PermissionResourceController {

    @Resource
    private ISysUserService userService;

    @Resource
    private IPermissionResourceService permissionResourceService;

    /**
     * 根据数据库中的当前用户和授权关系构建权限资源树。
     *
     * @return 当前用户可访问的系统、菜单、页面、按钮及列资源
     */
    @GetMapping("/resource")
    public AjaxResult resource() {
        SysUser user = userService.getById(SecurityUtils.getUserId());
        if (user == null) {
            return AjaxResult.error("当前登录用户不存在，请重新登录");
        }
        return AjaxResult.success(permissionResourceService.getResource(user));
    }
}
