package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.Menu;
import com.hk.system.domain.dto.MenuDTO;
import com.hk.system.domain.vo.RouteNode;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单表 数据层
 *
 * @author hk
 */
public interface MenuMapper extends BatchMapper<Menu> {
    /**
     * 查询系统菜单列表
     *
     * @param menu 菜单信息
     * @return 菜单列表
     */
    List<Menu> selectMenuList(MenuDTO query);

    /**
     * 查询指定系统关联的菜单。
     *
     * @param systemId 系统标识
     * @return 菜单列表
     */
    List<Menu> selectMenuListBySystemId(@Param("systemId") Long systemId);

    /**
     * 查询指定系统的全部组合路由节点。
     *
     * @param systemId 系统标识
     * @return 路由节点列表
     */
    List<RouteNode> selectRouteTreeAll(@Param("systemId") Long systemId);

    /**
     * 查询用户在指定系统中可访问的组合路由节点。
     *
     * @param userId   用户ID
     * @param systemId 系统标识
     * @return 路由节点列表
     */
    List<RouteNode> selectRouteTreeByUserId(@Param("userId") Long userId, @Param("systemId") Long systemId);

    /**
     * 根据角色ID查询菜单树信息
     *
     * @param roleId            角色ID
     * @param menuCheckStrictly 菜单树选择项是否关联显示
     * @return 选中菜单列表
     */
    List<Long> selectMenuListByRoleId(@Param("roleId") Long roleId, @Param("menuCheckStrictly") boolean menuCheckStrictly);

    /**
     * 根据菜单ID查询信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    /**
     * 是否存在菜单子节点
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int hasChildByMenuId(Long menuId);

    /**
     * 新增菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    /**
     * 保存菜单排序
     *
     * @param menu 菜单信息
     */
    void updateMenuSort(Menu menu);

    /**
     * 删除菜单管理信息
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    /**
     * 校验菜单名称是否唯一
     *
     * @param menuName 菜单名称
     * @param parentId 父菜单ID
     * @return 结果
     */
    Menu checkMenuNameUnique(@Param("menuName") String menuName, @Param("parentId") Long parentId);

    /**
     * 根据路由路径查询菜单信息。
     *
     * @param path 路由地址
     * @return 匹配的菜单列表
     */
    List<Menu> selectMenusByPath(@Param("path") String path);
}
