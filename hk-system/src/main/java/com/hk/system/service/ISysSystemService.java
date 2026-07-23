package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.domain.dto.SysSystemDTO;
import com.hk.system.domain.vo.SysSystemResourceTree;

import java.util.List;

/**
 * 系统管理 服务层
 *
 * @author hk
 */
public interface ISysSystemService extends IService<SysSystem> {
    List<SysSystem> selectSystemList(SysSystem system);

    List<SysSystem> selectSystemAll();

    List<SysSystem> selectSystemListByUserId(Long userId);

    List<Long> selectSystemListByRoleId(Long roleId);

    List<Long> selectMenuListBySystemId(Long systemId);

    SysSystemResourceTree selectSystemResourceTree(Long systemId);

    SysSystem selectSystemById(Long systemId);

    SysSystemDTO selectSystemDetailById(Long systemId);

    boolean checkSystemNameUnique(SysSystem system);

    boolean checkSystemCodeUnique(SysSystem system);

    int insertSystem(SysSystemDTO system);

    int batchInsert(List<SysSystem> list);

    int updateSystem(SysSystemDTO system);

    int deleteSystemByIds(Long[] systemIds);
}
