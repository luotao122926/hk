package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.dto.UserFavoritePageDTO;
import com.hk.system.service.IUserFavoritePageService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前用户页面收藏接口。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
@RestController
@RequestMapping("/favorite")
public class UserFavoritePageController extends BaseController {

    /**
     * 用户页面收藏服务。
     */
    @Resource
    private IUserFavoritePageService userFavoritePageService;

    /**
     * 查询当前用户仍可访问的收藏页面。
     *
     * @return 收藏页面列表
     */
    @GetMapping("/pages")
    public AjaxResult pages() {
        return success(userFavoritePageService.selectAccessibleFavorites(
                SecurityUtils.getUserId(), SecurityUtils.getPermissionResource()));
    }

    /**
     * 添加当前用户的页面收藏。
     *
     * @param request 收藏页面请求
     * @return 收藏记录
     */
    @Log(title = "页面收藏", businessType = BusinessType.INSERT)
    @PostMapping("/pages")
    public AjaxResult add(@Validated @RequestBody UserFavoritePageDTO request) {
        return success(userFavoritePageService.addFavorite(
                SecurityUtils.getUserId(), SecurityUtils.getPermissionResource(), request));
    }

    /**
     * 删除当前用户的页面收藏。
     *
     * @param favoriteId 收藏标识
     * @return 操作结果
     */
    @Log(title = "页面收藏", businessType = BusinessType.DELETE)
    @DeleteMapping("/pages/{favoriteId}")
    public AjaxResult remove(@PathVariable Long favoriteId) {
        return toAjax(userFavoritePageService.removeFavorite(SecurityUtils.getUserId(), favoriteId));
    }

}
