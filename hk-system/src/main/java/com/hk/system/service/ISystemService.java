package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.domain.System;
import com.hk.system.api.domain.dto.SystemDTO;
import com.hk.system.domain.vo.SystemResourceTree;

import java.util.List;

/**
 * 系统管理 服务层
 *
 * @author hk
 */
public interface ISystemService extends IService<System> {
    List<System> selectSystemList(System system);

    List<System> selectSystemAll();

    List<System> selectSystemListByUserId(Long userId);

    List<Long> selectSystemListByRoleId(Long roleId);

    List<Long> selectMenuListBySystemId(Long systemId);

    SystemResourceTree selectSystemResourceTree(Long systemId);

    System selectSystemById(Long systemId);

    SystemDTO selectSystemDetailById(Long systemId);

    boolean checkSystemNameUnique(System system);

    boolean checkSystemCodeUnique(System system);

    int insertSystem(SystemDTO system);

    int batchInsert(List<System> list);

    int updateSystem(SystemDTO system);

    int deleteSystemByIds(Long[] systemIds);
}
