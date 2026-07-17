package com.hk.system.service;

import java.util.List;

import com.hk.system.api.domain.SysSystem;

/**
 * 系统管理 服务层
 *
 * @author hk
 */
public interface ISysSystemService {
    List<SysSystem> selectSystemList(SysSystem system);

    List<SysSystem> selectSystemAll();

    List<SysSystem> selectSystemListByUserId(Long userId);

    List<Long> selectSystemListByRoleId(Long roleId);

    List<Long> selectMenuListBySystemId(Long systemId);

    SysSystem selectSystemById(Long systemId);

    boolean checkSystemNameUnique(SysSystem system);

    boolean checkSystemCodeUnique(SysSystem system);

    int insertSystem(SysSystem system);

    int updateSystem(SysSystem system);

    int deleteSystemByIds(Long[] systemIds);
}
