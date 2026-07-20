package com.hk.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.mapper.SysSystemMapper;
import com.hk.system.domain.SysSystemMenu;
import com.hk.system.mapper.SysSystemMenuMapper;
import com.hk.system.mapper.SysMenuPageMapper;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.mapper.SysPageColumnMapper;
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

    @Resource
    private SysSystemMenuMapper systemMenuMapper;

    @Resource private SysMenuPageMapper menuPageMapper;
    @Resource private SysPageBtnMapper pageBtnMapper;
    @Resource private SysPageColumnMapper pageColumnMapper;

    @Override
    public List<SysSystem> selectSystemList(SysSystem system) {
        return systemMapper.selectSystemList(system);
    }

    @Override
    public List<SysSystem> selectSystemAll() {
        return systemMapper.selectSystemAll();
    }

    @Override
    public List<SysSystem> selectSystemListByUserId(Long userId) {
        if (SecurityUtils.isAdmin(userId)) {
            return systemMapper.selectSystemAll();
        }
        return systemMapper.selectSystemListByUserId(userId);
    }

    @Override
    public List<Long> selectSystemListByRoleId(Long roleId) {
        return systemMapper.selectSystemListByRoleId(roleId);
    }

    @Override
    public List<Long> selectMenuListBySystemId(Long systemId) {
        return systemMenuMapper.selectMenuListBySystemId(systemId);
    }

    @Override
    public SysSystem selectSystemById(Long systemId) {
        SysSystem system = systemMapper.selectSystemById(systemId);
        if (StringUtils.isNotNull(system)) {
            List<Long> menuIds = systemMenuMapper.selectMenuListBySystemId(systemId);
            system.setMenuIds(menuIds.toArray(new Long[0]));
        }
        return system;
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
    @Transactional(rollbackFor = Exception.class)
    public int insertSystem(SysSystem system) {
        int rows = systemMapper.insertSystem(system);
        insertSystemMenu(system);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSystem(SysSystem system) {
        int rows = systemMapper.updateSystem(system);
        systemMenuMapper.deleteSystemMenuBySystemId(system.getSystemId());
        insertSystemMenu(system);
        return rows;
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
        systemMenuMapper.deleteSystemMenuBySystemIds(systemIds);
        menuPageMapper.deleteBySystemIds(systemIds);
        pageBtnMapper.deleteBySystemIds(systemIds);
        pageColumnMapper.deleteBySystemIds(systemIds);
        return systemMapper.deleteSystemByIds(systemIds);
    }

    private int insertSystemMenu(SysSystem system) {
        if (system.getMenuIds() == null || system.getMenuIds().length == 0) {
            return 0;
        }
        List<Long> menuIds = Arrays.stream(system.getMenuIds())
                .filter(StringUtils::isNotNull)
                .distinct()
                .toList();
        if (menuIds.isEmpty()) {
            return 0;
        }
        List<Long> directoryIds = systemMenuMapper.selectPageIdsByMenuIds(menuIds);
        if (directoryIds.size() != menuIds.size()) {
            throw new ServiceException("系统只能关联有效的菜单目录");
        }
        List<SysSystemMenu> list = new ArrayList<>();
        for (Long menuId : directoryIds) {
            SysSystemMenu systemMenu = new SysSystemMenu();
            systemMenu.setSystemId(system.getSystemId());
            systemMenu.setMenuId(menuId);
            list.add(systemMenu);
        }
        return systemMenuMapper.batchSystemMenu(list);
    }
}
