package com.hk.system.service;

import java.util.List;

import com.hk.system.api.domain.SysSystem;
import com.hk.system.domain.vo.SysSystemResourceTree;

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

    SysSystemResourceTree selectSystemResourceTree(Long systemId);

    SysSystem selectSystemById(Long systemId);

    boolean checkSystemNameUnique(SysSystem system);

    boolean checkSystemCodeUnique(SysSystem system);

    int insertSystem(SysSystem system);

    int updateSystem(SysSystem system);

    int deleteSystemByIds(Long[] systemIds);
}
