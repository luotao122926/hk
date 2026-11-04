package com.hk.system.permission.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.RoleTenant;

import java.util.List;

/**
 * 角色租户关系数据访问层。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public interface RoleTenantMapper extends BatchMapper<RoleTenant> {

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

}
