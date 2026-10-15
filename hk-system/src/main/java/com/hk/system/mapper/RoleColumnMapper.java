package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.RoleColumn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色列关系数据访问接口。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
public interface RoleColumnMapper extends BatchMapper<RoleColumn> {

    /**
     * 批量查询指定角色的列授权关系。
     *
     * @param roleIds 角色标识集合
     * @return 角色列授权关系集合
     */
    List<RoleColumn> selectByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 查询角色已授权的列标识。
     *
     * @param roleId 角色标识
     * @return 列标识集合
     */
    List<Long> selectColumnIdsByRoleId(Long roleId);

    /**
     * 查询与完整页面授权上下文一致的列标识。
     *
     * @param roleId 角色标识
     * @return 可用于配置数据权限的已授权列标识
     */
    List<Long> selectDataScopeColumnIds(@Param("roleId") Long roleId);

    /**
     * 查询角色列关系。
     *
     * @param roleId 角色标识
     * @return 角色列关系集合
     */
    List<RoleColumn> selectByRoleId(Long roleId);

    /**
     * 删除角色的全部列权限。
     *
     * @param roleId 角色标识
     * @return 删除数量
     */
    int deleteRoleColumnByRoleId(Long roleId);

    /**
     * 批量删除角色列权限。
     *
     * @param roleIds 角色标识数组
     * @return 删除数量
     */
    int deleteRoleColumn(Long[] roleIds);

    /**
     * 删除指定系统中已解绑菜单的角色列权限。
     *
     * @param systemId 系统标识
     * @param menuIds  菜单标识集合
     * @return 删除数量
     */
    int deleteBySystemAndMenuIds(@Param("systemId") Long systemId,
                                 @Param("menuIds") List<Long> menuIds);

    /**
     * 删除指定系统和页面的角色列权限。
     *
     * @param systemId 系统标识
     * @param pageId   页面标识
     * @return 删除数量
     */
    int deleteBySystemAndPage(@Param("systemId") Long systemId,
                              @Param("pageId") Long pageId);

    /**
     * 删除指定页面的全部角色列权限。
     *
     * @param pageIds 页面标识数组
     * @return 删除数量
     */
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    /**
     * 删除指定列的全部角色列权限。
     *
     * @param columnIds 列标识数组
     * @return 删除数量
     */
    int deleteByColumnIds(@Param("columnIds") Long[] columnIds);

    /**
     * 删除指定系统的全部角色列权限。
     *
     * @param systemIds 系统标识数组
     * @return 删除数量
     */
    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单下的全部角色列权限。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);

    /**
     * 批量新增角色列权限。
     *
     * @param list 角色列关系集合
     * @return 新增数量
     */
    int batchRoleColumn(@Param("list") List<RoleColumn> list);
}
