package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysRoleColumn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRoleColumnMapper extends BaseMapper<SysRoleColumn> {
    List<Long> selectColumnIdsByRoleId(Long roleId);

    List<SysRoleColumn> selectByRoleId(Long roleId);

    int deleteRoleColumnByRoleId(Long roleId);

    int deleteRoleColumn(Long[] roleIds);

    int batchRoleColumn(@Param("list") List<SysRoleColumn> list);
}
