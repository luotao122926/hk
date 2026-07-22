package com.hk.system.mapper;

import com.hk.system.domain.SysRolePage;

import java.util.List;

public interface SysRolePageMapper {
    List<Long> selectPageIdsByRoleId(Long roleId);

    int deleteRolePageByRoleId(Long roleId);

    int deleteRolePage(Long[] roleIds);

    int batchRolePage(List<SysRolePage> rolePageList);
}
