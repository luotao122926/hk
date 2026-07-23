package com.hk.system.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.utils.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/permission")
public class PermissionResourceController {
    @GetMapping("/resource")
    public AjaxResult resource() {
        return AjaxResult.success(SecurityUtils.getPermissionResource());
    }
}
