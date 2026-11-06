package com.hk.system.resource.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.resource.domain.MenuPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统、菜单和页面关联数据访问接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface MenuPageMapper extends BatchMapper<MenuPage> {
    /**
     * 查询菜单页面关系列表。
     *
     * @param query 查询条件
     * @return 菜单页面关系列表
     */
    List<MenuPage> selectMenuPageList(@Param("query") MenuPage query);

    /**
     * 查询页面的一条菜单关系。
     *
     * @param pageId 页面标识
     * @return 菜单页面关系
     */
    MenuPage selectByPageId(@Param("pageId") Long pageId);

    /**
     * 查询指定菜单集合关联的页面。
     *
     * @param menuIds 菜单标识集合
     * @return 菜单页面关联集合
     */
    List<MenuPage> selectByMenuIds(@Param("menuIds") List<Long> menuIds);

    /**
     * 查询页面关联的菜单标识。
     *
     * @param pageId 页面标识
     * @return 菜单标识集合
     */
    List<Long> selectMenuIds(@Param("pageId") Long pageId);

    /**
     * 按页面标识批量删除菜单页面关系。
     *
     * @param pageIds 页面标识数组
     * @return 删除记录数
     */
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    /**
     * 删除菜单的全部页面关系。
     *
     * @param menuId 菜单标识
     * @return 删除记录数
     */
    int deleteByMenuId(@Param("menuId") Long menuId);

    /**
     * 统计菜单关联的页面数量。
     *
     * @param menuId 菜单标识
     * @return 页面数量
     */
    int countByMenuId(@Param("menuId") Long menuId);
}
