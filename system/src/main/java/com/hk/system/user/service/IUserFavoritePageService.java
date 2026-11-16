package com.hk.system.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.user.domain.UserFavoritePage;
import com.hk.system.user.domain.dto.UserFavoritePageDTO;
import com.hk.system.user.domain.vo.UserFavoritePageVO;

import java.util.List;

/**
 * 用户页面收藏服务。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
public interface IUserFavoritePageService extends IService<UserFavoritePage> {

    /**
     * 查询当前用户仍有权限访问的收藏页面。
     *
     * @param userId             用户标识
     * @param permissionResource 登录会话权限快照
     * @return 收藏页面列表
     */
    List<UserFavoritePageVO> selectAccessibleFavorites(Long userId, PermissionResource permissionResource);

    /**
     * 添加当前用户的页面收藏。
     *
     * @param userId             用户标识
     * @param permissionResource 登录会话权限快照
     * @param request            收藏页面请求
     * @return 完整的收藏页面数据
     */
    UserFavoritePageVO addFavorite(Long userId, PermissionResource permissionResource,
                                   UserFavoritePageDTO request);

    /**
     * 删除当前用户的页面收藏。
     *
     * @param userId     用户标识
     * @param favoriteId 收藏标识
     * @return 是否删除成功
     */
    boolean removeFavorite(Long userId, Long favoriteId);
}
