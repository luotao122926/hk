package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysRoleBtn;

import java.util.List;

public interface SysRoleBtnMapper extends BaseMapper<SysRoleBtn> {
    List<Long> selectBtnIdsByRoleId(Long roleId);

    List<SysRoleBtn> selectByRoleId(Long roleId);

    int deleteRoleBtnByRoleId(Long roleId);

    int deleteRoleBtn(Long[] roleIds);

    int batchRoleBtn(List<SysRoleBtn> roleBtnList);
}
