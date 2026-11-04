package com.hk.system.permission.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.RolePage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色页面关系数据访问接口。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
public interface RolePageMapper extends BatchMapper<RolePage> {

    /**
     * 批量查询指定角色在当前有效系统内的页面授权关系。
     *
     * @param roleIds 角色标识集合
     * @param systemIds 当前平台的有效系统标识集合，不可为空
     * @return 角色页面授权关系集合
     */
    List<RolePage> selectByRoleIds(@Param("roleIds") List<Long> roleIds,
                                   @Param("systemIds") List<Long> systemIds);

    /**
     * 查询角色已授权的页面标识。
     *
     * @param roleId 角色标识
     * @return 页面标识集合
     */
    List<Long> selectPageIdsByRoleId(Long roleId);

    /**
     * 查询完整系统、菜单及页面授权上下文有效的页面标识。
     *
     * @param roleId 角色标识
     * @return 可用于配置数据权限的已授权页面标识
     */
    List<Long> selectDataScopePageIds(@Param("roleId") Long roleId);

    /**
     * 查询角色页面关系。
     *
     * @param roleId 角色标识
     * @return 角色页面关系集合
     */
    List<RolePage> selectByRoleId(Long roleId);

    /**
     * 删除角色的全部页面权限。
     *
     * @param roleId 角色标识
     * @return 删除数量
     */
    int deleteRolePageByRoleId(Long roleId);

    /**
     * 批量删除角色页面权限。
     *
     * @param roleIds 角色标识数组
     * @return 删除数量
     */
    int deleteRolePage(Long[] roleIds);

    /**
     * 删除指定系统中已解绑菜单的角色页面权限。
     *
     * @param systemId 系统标识
     * @param menuIds  菜单标识集合
     * @return 删除数量
     */
    int deleteBySystemAndMenuIds(@Param("systemId") Long systemId,
                                 @Param("menuIds") List<Long> menuIds);

    /**
     * 删除指定系统和页面的角色页面权限。
     *
     * @param systemId 系统标识
     * @param pageId   页面标识
     * @return 删除数量
     */
    int deleteBySystemAndPage(@Param("systemId") Long systemId,
                              @Param("pageId") Long pageId);

    /**
     * 删除指定页面的全部角色页面权限。
     *
     * @param pageIds 页面标识数组
     * @return 删除数量
     */
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    /**
     * 删除指定系统的全部角色页面权限。
     *
     * @param systemIds 系统标识数组
     * @return 删除数量
     */
    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单下的全部角色页面权限。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);

    /**
     * 批量新增角色页面权限。
     *
     * @param rolePageList 角色页面关系集合
     * @return 新增数量
     */
    int batchRolePage(List<RolePage> rolePageList);
}
