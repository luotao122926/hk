package com.hk.system.resource.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限表 sys_menu
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class MenuVO extends BaseVO {

    /**
     * 菜单ID
     */
    private Long id;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 上级菜单名称快照。
     */
    private String parentMenuName;

    /**
     * 上级菜单。
     */
    private MenuVO parent;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 是否为外链
     */
    private String isFrame;

    /**
     * 是否缓存
     */
    private String isCache;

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

    /**
     * 子菜单
     */
    private List<MenuVO> children = new ArrayList<>();

}
