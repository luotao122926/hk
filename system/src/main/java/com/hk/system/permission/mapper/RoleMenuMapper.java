package com.hk.system.permission.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.RoleMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色与菜单关联表 数据层
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
public interface RoleMenuMapper extends BatchMapper<RoleMenu> {

    /**
     * 批量查询指定角色在当前有效系统内的菜单授权关系。
     *
     * @param roleIds 角色标识集合
     * @param systemIds 当前平台的有效系统标识集合，不可为空
     * @return 角色菜单授权关系集合
     */
    List<RoleMenu> selectByRoleIds(@Param("roleIds") List<Long> roleIds,
                                   @Param("systemIds") List<Long> systemIds);

    /**
     * 查询角色已授权的菜单标识。
     *
     * @param roleId 角色标识
     * @return 菜单标识集合
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);

    /**
     * 查询角色菜单关系。
     *
     * @param roleId 角色标识
     * @return 角色菜单关系集合
     */
    List<RoleMenu> selectByRoleId(Long roleId);

    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int checkMenuExistRole(Long menuId);

    /**
     * 通过角色ID删除角色和菜单关联
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int deleteRoleMenuByRoleId(Long roleId);

    /**
     * 批量删除角色菜单关联信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteRoleMenu(Long[] ids);

    /**
     * 删除指定系统中已解绑菜单的角色权限。
     *
     * @param systemId 系统标识
     * @param menuIds  菜单标识集合
     * @return 删除数量
     */
    int deleteBySystemAndMenuIds(@Param("systemId") Long systemId,
                                 @Param("menuIds") List<Long> menuIds);

    /**
     * 删除指定系统的全部角色菜单权限。
     *
     * @param systemIds 系统标识数组
     * @return 删除数量
     */
    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单的全部角色菜单权限。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuList 角色菜单列表
     * @return 结果
     */
    int batchRoleMenu(List<RoleMenu> roleMenuList);
}
