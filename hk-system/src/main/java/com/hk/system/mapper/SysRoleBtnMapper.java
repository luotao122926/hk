package com.hk.system.mapper;

import com.hk.system.domain.SysRoleBtn;

import java.util.List;

public interface SysRoleBtnMapper {
    List<Long> selectBtnIdsByRoleId(Long roleId);

    int deleteRoleBtnByRoleId(Long roleId);

    int deleteRoleBtn(Long[] roleIds);

    int batchRoleBtn(List<SysRoleBtn> roleBtnList);
}
