package com.hk.system.permission.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.RoleBtn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色按钮关系数据访问接口。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
public interface RoleBtnMapper extends BatchMapper<RoleBtn> {

    /**
     * 批量查询指定角色在当前有效系统内的按钮授权关系。
     *
     * @param roleIds 角色标识集合
     * @param systemIds 当前平台的有效系统标识集合，不可为空
     * @return 角色按钮授权关系集合
     */
    List<RoleBtn> selectByRoleIds(@Param("roleIds") List<Long> roleIds,
                                  @Param("systemIds") List<Long> systemIds);

    /**
     * 查询角色已授权的按钮标识。
     *
     * @param roleId 角色标识
     * @return 按钮标识集合
     */
    List<Long> selectBtnIdsByRoleId(Long roleId);

    /**
     * 查询角色按钮关系。
     *
     * @param roleId 角色标识
     * @return 角色按钮关系集合
     */
    List<RoleBtn> selectByRoleId(Long roleId);

    /**
     * 删除角色的全部按钮权限。
     *
     * @param roleId 角色标识
     * @return 删除数量
     */
    int deleteRoleBtnByRoleId(Long roleId);

    /**
     * 批量删除角色按钮权限。
     *
     * @param roleIds 角色标识数组
     * @return 删除数量
     */
    int deleteRoleBtn(Long[] roleIds);

    /**
     * 删除指定系统中已解绑菜单的角色按钮权限。
     *
     * @param systemId 系统标识
     * @param menuIds  菜单标识集合
     * @return 删除数量
     */
    int deleteBySystemAndMenuIds(@Param("systemId") Long systemId,
                                 @Param("menuIds") List<Long> menuIds);

    /**
     * 删除指定系统和页面的角色按钮权限。
     *
     * @param systemId 系统标识
     * @param pageId   页面标识
     * @return 删除数量
     */
    int deleteBySystemAndPage(@Param("systemId") Long systemId,
                              @Param("pageId") Long pageId);

    /**
     * 删除指定页面的全部角色按钮权限。
     *
     * @param pageIds 页面标识数组
     * @return 删除数量
     */
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    /**
     * 删除指定按钮的全部角色权限。
     *
     * @param btnIds 按钮标识数组
     * @return 删除数量
     */
    int deleteByBtnIds(@Param("btnIds") Long[] btnIds);

    /**
     * 删除指定系统的全部角色按钮权限。
     *
     * @param systemIds 系统标识数组
     * @return 删除数量
     */
    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单下的全部角色按钮权限。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);

    /**
     * 批量新增角色按钮权限。
     *
     * @param roleBtnList 角色按钮关系集合
     * @return 新增数量
     */
    int batchRoleBtn(List<RoleBtn> roleBtnList);
}
