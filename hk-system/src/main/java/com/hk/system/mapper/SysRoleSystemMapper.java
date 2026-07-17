package com.hk.system.mapper;

import java.util.List;

import com.hk.system.domain.SysRoleSystem;

/**
 * 角色和系统关联表 数据层
 *
 * @author hk
 */
public interface SysRoleSystemMapper {
    int deleteRoleSystemByRoleId(Long roleId);

    int deleteRoleSystem(Long[] roleIds);

    int batchRoleSystem(List<SysRoleSystem> roleSystemList);
}
