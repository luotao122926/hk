package com.hk.system.service.impl;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.dto.SystemDTO;
import com.hk.system.convert.SystemConvert;
import com.hk.system.domain.Menu;
import com.hk.system.domain.System;
import com.hk.system.domain.SystemMenu;
import com.hk.system.domain.vo.SystemResourceTree;
import com.hk.system.domain.vo.SystemResourceTreeNode;
import com.hk.system.mapper.*;
import com.hk.system.service.ISystemService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 系统模块管理服务实现。
 *
 * @author hk
 * @date 2026-08-21 14:09:47
 */
@Service
public class SystemServiceImpl extends BatchServiceImpl<SystemMapper, System> implements ISystemService {
    private static final String SYSTEM_MANAGEMENT_TYPE = "0";
    private static final String BUSINESS_PLATFORM_TYPE = "1";
    @Resource
    private SystemMapper systemMapper;

    @Resource
    private SystemMenuMapper systemMenuMapper;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private RolePageMapper rolePageMapper;

    @Resource
    private RoleBtnMapper roleBtnMapper;

    @Resource
    private RoleColumnMapper roleColumnMapper;

    @Resource
    private RoleSystemMapper roleSystemMapper;

    @Resource
    private PageBtnMapper pageBtnMapper;

    @Resource
    private SystemConvert systemConvert;

    @Override
    public List<System> selectSystemList(System system) {
        return systemMapper.selectSystemList(system);
    }

    @Override
    public List<System> selectSystemAll() {
        return systemMapper.selectSystemAll();
    }

    @Override
    public List<System> selectSystemListByUserId(Long userId) {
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

    /**
     * 查询统一的系统菜单树，并标记指定系统已关联的菜单。
     *
     * @param systemId 系统标识，非正数表示不标记关联资源
     * @return 统一菜单树及当前系统关联节点标识
     */
    @Override
    public SystemResourceTree selectSystemResourceTree(Long systemId) {
        List<Menu> menus = menuMapper.selectMenuList(new com.hk.system.domain.dto.MenuDTO());
        List<Long> checkedMenuIds = systemId == null || systemId <= 0
                ? List.of()
                : systemMenuMapper.selectMenuListBySystemId(systemId);

        Map<String, SystemResourceTreeNode> nodeMap = new LinkedHashMap<>();
        Map<String, List<SystemResourceTreeNode>> childrenByParent = new HashMap<>();

        for (Menu menu : menus) {
            SystemResourceTreeNode node = new SystemResourceTreeNode(
                    menuKey(menu.getMenuId()), menu.getMenuName(), "M", false);
            nodeMap.put(node.getId(), node);
            childrenByParent.computeIfAbsent(menuKey(menu.getParentId()), key -> new ArrayList<>()).add(node);
        }
        for (Map.Entry<String, List<SystemResourceTreeNode>> entry : childrenByParent.entrySet()) {
            SystemResourceTreeNode parent = nodeMap.get(entry.getKey());
            if (parent != null) {
                parent.getChildren().addAll(entry.getValue());
            }
        }

        List<SystemResourceTreeNode> roots = childrenByParent.getOrDefault(menuKey(0L), List.of());
        List<String> checkedKeys = new ArrayList<>();
        for (Long menuId : checkedMenuIds) {
            SystemResourceTreeNode node = nodeMap.get(menuKey(menuId));
            if (node != null) {
                checkedKeys.add(node.getId());
            }
        }
        return new SystemResourceTree(roots, checkedKeys);
    }

    @Override
    public System selectSystemById(Long systemId) {
        return systemMapper.selectById(systemId);
    }

    @Override
    public SystemDTO selectSystemDetailById(Long systemId) {
        SystemDTO system = systemConvert.toDto(systemMapper.selectById(systemId));
        if (StringUtils.isNotNull(system)) {
            List<Long> menuIds = systemMenuMapper.selectMenuListBySystemId(systemId);
            system.setMenuIds(menuIds.toArray(new Long[0]));
        }
        return system;
    }

    @Override
    public boolean checkSystemNameUnique(System system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        System info = systemMapper.checkSystemNameUnique(system.getSystemName());
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    public boolean checkSystemCodeUnique(System system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        System info = systemMapper.checkSystemCodeUnique(system.getSystemCode());
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSystem(SystemDTO system) {
        normalizeAndValidateSystemType(system);
        System entity = systemConvert.toEntity(system);
        int rows = systemMapper.insert(entity);
        system.setSystemId(entity.getSystemId());
        insertSystemMenu(system.getSystemId(), resolveValidMenuIds(system));
        return rows;
    }

    @Override
    public int batchInsert(List<System> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        long managementCount = 0;
        for (System system : list) {
            if (StringUtils.isEmpty(system.getSystemType())) {
                system.setSystemType(BUSINESS_PLATFORM_TYPE);
            }
            if (!SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())
                    && !BUSINESS_PLATFORM_TYPE.equals(system.getSystemType())) {
                throw new ServiceException("Unsupported system type");
            }
            if (SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())) {
                managementCount++;
            }
        }
        if (managementCount > 1 || managementCount == 1
                && systemMapper.countSystemByTypeExcludingId(SYSTEM_MANAGEMENT_TYPE, null) > 0) {
            throw new ServiceException("Only one system-management system is allowed");
        }
        return systemMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSystem(SystemDTO system) {
        normalizeAndValidateSystemType(system);
        List<Long> previousMenuIds = systemMenuMapper.selectMenuListBySystemId(system.getSystemId());
        List<Long> currentMenuIds = resolveValidMenuIds(system);
        int rows = systemMapper.updateById(systemConvert.toEntity(system));
        deleteRoleResourcesForRemovedMenus(system.getSystemId(), previousMenuIds, currentMenuIds);
        systemMenuMapper.deleteSystemMenuBySystemId(system.getSystemId());
        insertSystemMenu(system.getSystemId(), currentMenuIds);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSystemByIds(Long[] systemIds) {
        if (systemIds == null || systemIds.length == 0) {
            return 0;
        }
        roleColumnMapper.deleteBySystemIds(systemIds);
        roleBtnMapper.deleteBySystemIds(systemIds);
        rolePageMapper.deleteBySystemIds(systemIds);
        roleMenuMapper.deleteBySystemIds(systemIds);
        roleSystemMapper.deleteBySystemIds(systemIds);
        pageBtnMapper.deleteBySystemIds(systemIds);
        systemMenuMapper.deleteSystemMenuBySystemIds(systemIds);
        return systemMapper.deleteByIds(Arrays.asList(systemIds));
    }

    /**
     * 解析并校验系统需要绑定的菜单标识。
     *
     * @param system 系统信息
     * @return 已去重且有效的菜单标识集合
     */
    private List<Long> resolveValidMenuIds(SystemDTO system) {
        if (system.getMenuIds() == null || system.getMenuIds().length == 0) {
            return List.of();
        }
        List<Long> menuIds = Arrays.stream(system.getMenuIds())
                .filter(StringUtils::isNotNull)
                .distinct()
                .toList();
        if (menuIds.isEmpty()) {
            return List.of();
        }
        List<Long> validMenuIds = systemMenuMapper.selectPageIdsByMenuIds(menuIds);
        if (validMenuIds.size() != menuIds.size()) {
            throw new ServiceException("系统只能关联有效的菜单目录");
        }
        return validMenuIds;
    }

    /**
     * 批量保存系统菜单关系。
     *
     * @param systemId 系统标识
     * @param menuIds  菜单标识集合
     * @return 新增数量
     */
    private int insertSystemMenu(Long systemId, List<Long> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return 0;
        }
        List<SystemMenu> list = new ArrayList<>();
        for (Long menuId : menuIds) {
            SystemMenu systemMenu = new SystemMenu();
            systemMenu.setSystemId(systemId);
            systemMenu.setMenuId(menuId);
            list.add(systemMenu);
        }
        return systemMenuMapper.batchSystemMenu(list);
    }

    /**
     * 清理系统已解绑菜单及其下级资源的角色权限。
     *
     * @param systemId        系统标识
     * @param previousMenuIds 原菜单标识集合
     * @param currentMenuIds  当前菜单标识集合
     */
    private void deleteRoleResourcesForRemovedMenus(Long systemId, List<Long> previousMenuIds,
                                                    List<Long> currentMenuIds) {
        if (previousMenuIds == null || previousMenuIds.isEmpty()) {
            return;
        }
        Set<Long> currentMenuSet = currentMenuIds == null ? Set.of() : new HashSet<>(currentMenuIds);
        List<Long> removedMenuIds = previousMenuIds.stream()
                .filter(menuId -> !currentMenuSet.contains(menuId))
                .distinct()
                .toList();
        if (removedMenuIds.isEmpty()) {
            return;
        }
        roleColumnMapper.deleteBySystemAndMenuIds(systemId, removedMenuIds);
        roleBtnMapper.deleteBySystemAndMenuIds(systemId, removedMenuIds);
        rolePageMapper.deleteBySystemAndMenuIds(systemId, removedMenuIds);
        roleMenuMapper.deleteBySystemAndMenuIds(systemId, removedMenuIds);
    }

    /**
     * 补充系统类型默认值并校验系统管理平台唯一性。
     *
     * @param system 待新增或修改的系统信息
     */
    private void normalizeAndValidateSystemType(SystemDTO system) {
        if (StringUtils.isEmpty(system.getSystemType())) {
            system.setSystemType(BUSINESS_PLATFORM_TYPE);
        }
        if (!SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())
                && !BUSINESS_PLATFORM_TYPE.equals(system.getSystemType())) {
            throw new ServiceException("Unsupported system type");
        }
        if (SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())
                && systemMapper.countSystemByTypeExcludingId(system.getSystemType(), system.getSystemId()) > 0) {
            throw new ServiceException("Only one system-management system is allowed");
        }
    }

    /**
     * 生成菜单节点标识。
     *
     * @param id 菜单标识
     * @return 菜单节点标识
     */
    private String menuKey(Long id) {
        return "menu:" + (id == null ? 0L : id);
    }

}
