package com.hk.system.service.impl;

import java.util.List;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.mapper.SysSystemMapper;
import com.hk.system.service.ISysSystemService;

/**
 * 系统管理 服务实现
 *
 * @author hk
 */
@Service
public class SysSystemServiceImpl implements ISysSystemService {
    @Resource
    private SysSystemMapper systemMapper;

    @Override
    public List<SysSystem> selectSystemList(SysSystem system) {
        return systemMapper.selectSystemList(system);
    }

    @Override
    public List<SysSystem> selectSystemAll() {
        return systemMapper.selectSystemAll();
    }

    @Override
    public List<Long> selectSystemListByRoleId(Long roleId) {
        return systemMapper.selectSystemListByRoleId(roleId);
    }

    @Override
    public SysSystem selectSystemById(Long systemId) {
        return systemMapper.selectSystemById(systemId);
    }

    @Override
    public boolean checkSystemNameUnique(SysSystem system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        SysSystem info = systemMapper.checkSystemNameUnique(system.getSystemName());
        if (StringUtils.isNotNull(info) && info.getSystemId().longValue() != systemId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkSystemCodeUnique(SysSystem system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        SysSystem info = systemMapper.checkSystemCodeUnique(system.getSystemCode());
        if (StringUtils.isNotNull(info) && info.getSystemId().longValue() != systemId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public int insertSystem(SysSystem system) {
        return systemMapper.insertSystem(system);
    }

    @Override
    public int updateSystem(SysSystem system) {
        return systemMapper.updateSystem(system);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSystemByIds(Long[] systemIds) {
        for (Long systemId : systemIds) {
            SysSystem system = systemMapper.selectSystemById(systemId);
            if (StringUtils.isNull(system)) {
                continue;
            }
            if (systemMapper.countRoleSystemBySystemId(systemId) > 0) {
                throw new ServiceException(String.format("系统%s已分配角色，不能删除", system.getSystemName()));
            }
        }
        return systemMapper.deleteSystemByIds(systemIds);
    }
}
