package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysRoleSystem;

import java.util.List;

/**
 * 角色和系统关联表 数据层
 *
 * @author hk
 */
public interface SysRoleSystemMapper extends BaseMapper<SysRoleSystem> {
    int deleteRoleSystemByRoleId(Long roleId);

    int deleteRoleSystem(Long[] roleIds);

    int batchRoleSystem(List<SysRoleSystem> roleSystemList);
}
