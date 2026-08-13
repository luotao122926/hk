package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysRoleTenant;

import java.util.List;

/**
 * 角色租户关系数据访问层。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public interface SysRoleTenantMapper extends BaseMapper<SysRoleTenant> {

    /**
     * 查询角色已授权租户标识。
     *
     * @param roleId 角色标识
     * @return 租户标识列表
     */
    List<Long> selectTenantIdsByRoleId(Long roleId);

    /**
     * 删除角色的全部租户授权。
     *
     * @param roleId 角色标识
     * @return 删除行数
     */
    int deleteByRoleId(Long roleId);

    /**
     * 批量删除角色租户授权。
     *
     * @param roleIds 角色标识数组
     * @return 删除行数
     */
    int deleteByRoleIds(Long[] roleIds);

    /**
     * 批量新增角色租户授权。
     *
     * @param relations 角色租户关系
     * @return 新增行数
     */
    int batchInsert(List<SysRoleTenant> relations);
}
