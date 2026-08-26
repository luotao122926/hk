package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.RoleSystem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色和系统关联表 数据层
 *
 * @author hk
 */
public interface RoleSystemMapper extends BatchMapper<RoleSystem> {

    /**
     * 批量查询指定角色的系统授权关系。
     *
     * @param roleIds 角色标识集合
     * @return 角色系统授权关系集合
     */
    List<RoleSystem> selectByRoleIds(@Param("roleIds") List<Long> roleIds);

    int deleteRoleSystemByRoleId(Long roleId);

    int deleteRoleSystem(Long[] roleIds);

    int batchRoleSystem(List<RoleSystem> roleSystemList);
}
