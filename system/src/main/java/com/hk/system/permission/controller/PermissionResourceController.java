package com.hk.system.permission.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.permission.service.IPermissionService;
import com.hk.system.user.service.IUserService;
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
    private IUserService userService;

    @Resource
    private IPermissionService permissionService;

    @Resource
    private UserConvert userConvert;

    @Resource
    private TokenService tokenService;

    /**
     * 同步加载页面资源和数据权限，更新登录缓存并返回页面资源树。
     *
     * @return 当前用户可访问的系统、菜单、页面、按钮及列资源
     */
    @GetMapping("/resource")
    public AjaxResult<PermissionResource> resource() {
        User user = userService.getById(SecurityUtils.getUserId());
        if (user == null) {
            return AjaxResult.error("当前登录用户不存在，请重新登录");
        }
        LoginUser loginUser = SecurityUtils.getLoginUser(LoginUser.class);
        loginUser.setSysUser(userConvert.toVo(user));
        permissionService.loadPermissions(loginUser);
        tokenService.setLoginUser(loginUser);
        return AjaxResult.success(loginUser.getPermissionResource());
    }
}
