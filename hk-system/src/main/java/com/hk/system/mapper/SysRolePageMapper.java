package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysRolePage;

import java.util.List;

public interface SysRolePageMapper extends BaseMapper<SysRolePage> {
    List<Long> selectPageIdsByRoleId(Long roleId);

    List<SysRolePage> selectByRoleId(Long roleId);

    int deleteRolePageByRoleId(Long roleId);

    int deleteRolePage(Long[] roleIds);

    int batchRolePage(List<SysRolePage> rolePageList);
}
