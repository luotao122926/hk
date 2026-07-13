package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限表 sys_menu
 *
 * @author hk
 */
@Getter
@Setter
public class SysMenuVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    /**
     * 菜单ID
     */
    private Long menuId;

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
    private String perms;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 子菜单
     */
    private List<SysMenuVO> children = new ArrayList<SysMenuVO>();

}
