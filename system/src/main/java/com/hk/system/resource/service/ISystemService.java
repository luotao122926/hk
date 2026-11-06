package com.hk.system.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.resource.domain.dto.SystemDTO;
import com.hk.system.resource.domain.System;
import com.hk.system.permission.domain.vo.SystemResourceTree;

import java.util.List;

/**
 * 系统管理 服务层
 *
 * @author hk
 */
public interface ISystemService extends IService<System> {
    List<System> selectSystemList(SystemDTO system);

    List<System> selectSystemAll();

    List<System> selectSystemListByUserId(Long userId);

    List<Long> selectSystemListByRoleId(Long roleId);

    List<Long> selectMenuListBySystemId(Long systemId);

    SystemResourceTree selectSystemResourceTree(Long systemId);

    System selectSystemById(Long systemId);

    SystemDTO selectSystemDetailById(Long systemId);

    /**
     * 仅根据系统名称校验唯一性，不排除当前记录。
     *
     * @param systemName 系统名称
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkSystemNameUnique(String systemName);

    /**
     * 仅根据系统编码校验唯一性，不排除当前记录。
     *
     * @param systemCode 系统编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkSystemCodeUnique(String systemCode);

    int insertSystem(SystemDTO system);

    int batchInsert(List<System> list);

    int updateSystem(SystemDTO system);

    int deleteSystemByIds(Long[] systemIds);
}
