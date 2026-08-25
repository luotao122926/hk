package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.RoleSystem;

import java.util.List;

/**
 * 角色和系统关联表 数据层
 *
 * @author hk
 */
public interface RoleSystemMapper extends BatchMapper<RoleSystem> {
    int deleteRoleSystemByRoleId(Long roleId);

    int deleteRoleSystem(Long[] roleIds);

    int batchRoleSystem(List<RoleSystem> roleSystemList);
}
