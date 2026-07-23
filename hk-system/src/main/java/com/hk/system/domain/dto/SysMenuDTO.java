package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单权限表 sys_menu
 *
 * @author hk
 */
@Getter
@Setter
public class SysMenuDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /** Creator account. */
    private String createBy;

    /** Last updater account. */
    private String updateBy;

    /** Additional description. */
    private String remark;

    /**
     * 菜单ID
     */
    private Long menuId;

    /** System context used when binding a menu. */
    private Long systemId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 父菜单名称
     */
    private String parentName;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 路由参数
     */
    private String query;

    /**
     * 路由名称
     */
    private String routeName;

    /**
     * 是否为外链
     */
    private String isFrame;

    /**
     * 是否缓存
     */
    private String isCache;

    /**
     * 类型
     */
    private String menuType;

    /**
     * 显示状态
     */
    private String visible;

    /**
     * 菜单状态
     */
    private String status;

    /**
     * 权限字符
     */

    /**
     * 菜单图标
     */
    private String icon;

}
