package com.hk.system.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.UserFavoritePage;
import com.hk.system.domain.dto.UserFavoritePageDTO;
import com.hk.system.domain.vo.UserFavoritePageVO;
import com.hk.system.mapper.UserFavoritePageMapper;
import com.hk.system.service.IUserFavoritePageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户页面收藏服务实现。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
@Service
public class UserFavoritePageServiceImpl
        extends BaseServiceImpl<UserFavoritePageMapper, UserFavoritePage, UserFavoritePageVO>
        implements IUserFavoritePageService {


    /**
     * 用户页面收藏数据访问接口。
     */
    @Resource
    private UserFavoritePageMapper userFavoritePageMapper;

    /**
     * 查询当前用户仍有权限访问的收藏页面。
     *
     * @param userId             用户标识
     * @param permissionResource 登录会话权限快照
     * @return 收藏页面列表
     */
    @Override
    public List<UserFavoritePageVO> selectAccessibleFavorites(Long userId,
                                                              PermissionResource permissionResource) {
        Set<String> accessibleKeys = collectAccessiblePageKeys(permissionResource);
        if (accessibleKeys.isEmpty()) {
            return List.of();
        }
        return userFavoritePageMapper.selectFavoritePageViews(userId).stream()
                .filter(item -> accessibleKeys.contains(pageKey(
                        item.getSystemId(), item.getMenuId(), item.getPageId())))
                .toList();
    }

    /**
     * 添加当前用户的页面收藏。
     *
     * @param userId             用户标识
     * @param permissionResource 登录会话权限快照
     * @param request            收藏页面请求
     * @return 完整的收藏页面数据
     */
    @Override
    public UserFavoritePageVO addFavorite(Long userId, PermissionResource permissionResource,
                                          UserFavoritePageDTO request) {
        if (permissionResource == null) {
            throw new ServiceException("权限缓存已失效，请刷新页面后重试");
        }
        String requestedKey = pageKey(request.getSystemId(), request.getMenuId(), request.getPageId());
        if (!collectAccessiblePageKeys(permissionResource).contains(requestedKey)) {
            throw new ServiceException("当前页面不存在或没有访问权限");
        }

        UserFavoritePage existing = lambdaQuery()
                .eq(UserFavoritePage::getUserId, userId)
                .eq(UserFavoritePage::getSystemId, request.getSystemId())
                .eq(UserFavoritePage::getMenuId, request.getMenuId())
                .eq(UserFavoritePage::getPageId, request.getPageId())
                .one();
        if (existing != null) {
            return selectFavoritePageView(userId, existing.getFavoriteId());
        }

        UserFavoritePage favorite = new UserFavoritePage();
        favorite.setUserId(userId);
        favorite.setSystemId(request.getSystemId());
        favorite.setMenuId(request.getMenuId());
        favorite.setPageId(request.getPageId());
        favorite.setOrderNum(userFavoritePageMapper.selectNextOrderNum(userId));
        save(favorite);
        return selectFavoritePageView(userId, favorite.getFavoriteId());
    }

    /**
     * 删除当前用户的页面收藏。
     *
     * @param userId     用户标识
     * @param favoriteId 收藏标识
     * @return 是否删除成功
     */
    @Override
    public boolean removeFavorite(Long userId, Long favoriteId) {
        return lambdaUpdate()
                .eq(UserFavoritePage::getFavoriteId, favoriteId)
                .eq(UserFavoritePage::getUserId, userId)
                .remove();
    }

    /**
     * 查询新增或已存在收藏对应的完整页面数据。
     *
     * @param userId     用户标识
     * @param favoriteId 收藏标识
     * @return 完整的收藏页面数据
     * @throws ServiceException 收藏资源关系失效时抛出
     */
    private UserFavoritePageVO selectFavoritePageView(Long userId, Long favoriteId) {
        UserFavoritePageVO favorite = userFavoritePageMapper.selectFavoritePageView(userId, favoriteId);
        if (favorite == null) {
            throw new ServiceException("收藏页面资源关系已失效");
        }
        return favorite;
    }

    /**
     * 收集当前用户可访问的页面上下文标识。
     *
     * @param permissionResource 登录会话权限快照
     * @return 页面上下文标识集合
     */
    private Set<String> collectAccessiblePageKeys(PermissionResource permissionResource) {
        Set<String> result = new HashSet<>();
        if (permissionResource == null) {
            return result;
        }
        for (PermissionResource.SystemResource system : permissionResource.getSystems()) {
            for (PermissionResource.MenuResource menu : system.getMenus()) {
                collectAccessiblePageKeys(result, system.getSystemId(), menu);
            }
        }
        return result;
    }

    /**
     * 递归收集菜单及其子菜单下的可访问页面。
     *
     * @param result   页面上下文标识集合
     * @param systemId 系统标识
     * @param menu     菜单资源
     */
    private void collectAccessiblePageKeys(Set<String> result, Long systemId,
                                           PermissionResource.MenuResource menu) {
        for (PermissionResource.PageResource page : menu.getPages()) {
            collectAccessiblePageKeys(result, systemId, menu.getMenuId(), page);
        }
        for (PermissionResource.MenuResource child : menu.getChildren()) {
            collectAccessiblePageKeys(result, systemId, child);
        }
    }

    /**
     * 递归收集页面及其子页面的访问上下文。
     *
     * @param result   页面上下文标识集合
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param page     页面资源
     */
    private void collectAccessiblePageKeys(Set<String> result, Long systemId, Long menuId,
                                           PermissionResource.PageResource page) {
        result.add(pageKey(systemId, menuId, page.getPageId()));
        for (PermissionResource.PageResource child : page.getChildren()) {
            collectAccessiblePageKeys(result, systemId, menuId, child);
        }
    }

    /**
     * 生成页面在系统和菜单下的唯一上下文标识。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param pageId   页面标识
     * @return 页面上下文标识
     */
    private String pageKey(Long systemId, Long menuId, Long pageId) {
        return systemId + ":" + menuId + ":" + pageId;
    }


}
