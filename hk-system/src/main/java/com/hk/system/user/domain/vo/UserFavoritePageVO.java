package com.hk.system.user.domain.vo;

import com.hk.system.resource.domain.vo.MenuVO;
import com.hk.system.resource.domain.vo.PageVO;

import com.hk.system.api.resource.domain.vo.SystemVO;
import com.hk.system.api.user.domain.vo.UserVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户页面收藏展示对象。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
@Getter
@Setter
public class UserFavoritePageVO {

    /**
     * 收藏标识。
     */
    private Long id;

    /**
     * 收藏用户标识。
     */
    private Long userId;

    /**
     * 用户账号快照。
     */
    private String userName;

    /**
     * 用户名称快照。
     */
    private String nickName;

    /**
     * 收藏用户。
     */
    private UserVO user;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 系统编码。
     */
    private String systemCode;

    /**
     * 系统名称。
     */
    private String systemName;

    /**
     * 系统类型。
     */
    private String systemType;

    /**
     * 收藏页面所属系统。
     */
    private SystemVO system;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 菜单名称。
     */
    private String menuName;

    /**
     * 菜单路径。
     */
    private String menuPath;

    /**
     * 菜单图标。
     */
    private String menuIcon;

    /**
     * 收藏页面所属菜单。
     */
    private MenuVO menu;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面名称。
     */
    private String pageName;

    /**
     * 页面路径。
     */
    private String pagePath;

    /**
     * 页面组件。
     */
    private String pageComponent;

    /**
     * 页面路由名称。
     */
    private String pageRouteName;

    /**
     * 页面图标。
     */
    private String pageIcon;

    /**
     * 收藏的页面。
     */
    private PageVO page;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

}
