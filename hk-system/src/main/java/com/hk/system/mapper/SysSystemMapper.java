package com.hk.system.mapper;

import com.hk.system.api.domain.SysSystem;

import java.util.List;

/**
 * 系统管理 数据层
 *
 * @author hk
 */
public interface SysSystemMapper {
    List<SysSystem> selectSystemList(SysSystem system);

    List<SysSystem> selectSystemAll();

    List<SysSystem> selectSystemListByUserId(Long userId);

    List<Long> selectSystemListByRoleId(Long roleId);

    SysSystem selectSystemById(Long systemId);

    SysSystem checkSystemNameUnique(String systemName);

    SysSystem checkSystemCodeUnique(String systemCode);

    int insertSystem(SysSystem system);

    int updateSystem(SysSystem system);

    int deleteSystemById(Long systemId);

    int deleteSystemByIds(Long[] systemIds);

    int countRoleSystemBySystemId(Long systemId);
}
