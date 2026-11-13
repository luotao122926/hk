package com.hk.system.resource.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.resource.domain.dto.SystemDTO;
import com.hk.system.api.resource.domain.vo.SystemVO;
import com.hk.system.resource.convert.SystemConvert;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.System;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.permission.domain.vo.SystemResourceTree;
import com.hk.system.permission.domain.vo.SystemResourceTreeNode;
import com.hk.system.resource.mapper.MenuMapper;
import com.hk.system.resource.mapper.PageBtnMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.mapper.RoleSystemMapper;
import com.hk.system.resource.mapper.SystemMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.resource.service.ISystemService;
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
public class SystemServiceImpl extends BaseServiceImpl<SystemMapper, System, SystemVO> implements ISystemService {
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
    public List<System> selectSystemList(SystemDTO system) {
        return queryWithDataPermission(system != null && system.isSkipDataPermission(), "selectSystemList",
                () -> systemMapper.selectSystemList(system));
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
        List<Menu> menus = menuMapper.selectMenuList(new com.hk.system.resource.domain.dto.MenuDTO()).stream()
                .sorted(Comparator.comparing(Menu::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Menu::getId))
                .toList();
        List<Long> checkedMenuIds = systemId == null || systemId <= 0
                ? List.of()
                : systemMenuMapper.selectMenuListBySystemId(systemId);

        Map<String, SystemResourceTreeNode> nodeMap = new LinkedHashMap<>();
        Map<String, List<SystemResourceTreeNode>> childrenByParent = new HashMap<>();

        for (Menu menu : menus) {
            SystemResourceTreeNode node = new SystemResourceTreeNode(
                    menuKey(menu.getId()), menu.getMenuName(), "M", false);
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

    /**
     * 仅根据系统名称校验唯一性，不排除当前记录。
     *
     * @param systemName 系统名称
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkSystemNameUnique(String systemName) {
        return systemMapper.checkSystemNameUnique(systemName) == null;
    }

    /**
     * 仅根据系统编码校验唯一性，不排除当前记录。
     *
     * @param systemCode 系统编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkSystemCodeUnique(String systemCode) {
        return systemMapper.checkSystemCodeUnique(systemCode) == null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSystem(SystemDTO system) {
        normalizeAndValidateSystemType(system, null);
        System entity = systemConvert.toEntity(system);
        int rows = systemMapper.insert(entity);
        system.setId(entity.getId());
        insertSystemMenu(system.getId(), resolveValidMenuIds(system));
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
                && systemMapper.countSystemByType(SYSTEM_MANAGEMENT_TYPE) > 0) {
            throw new ServiceException("Only one system-management system is allowed");
        }
        return systemMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSystem(SystemDTO system) {
        System original = system.getId() == null ? null : getById(system.getId());
        if (original == null) {
            throw new ServiceException("待修改的系统不存在");
        }
        normalizeAndValidateSystemType(system, original.getSystemType());
        List<Long> previousMenuIds = systemMenuMapper.selectMenuListBySystemId(system.getId());
        List<Long> currentMenuIds = resolveValidMenuIds(system);
        int rows = systemMapper.updateById(systemConvert.toEntity(system));
        if (previousMenuIds != null && !previousMenuIds.isEmpty()) {
            Set<Long> currentMenuSet = currentMenuIds == null ? Set.of() : new HashSet<>(currentMenuIds);
            List<Long> removedMenuIds = previousMenuIds.stream()
                    .filter(menuId -> !currentMenuSet.contains(menuId)).distinct().toList();
            if (!removedMenuIds.isEmpty()) {
                roleColumnMapper.deleteBySystemAndMenuIds(system.getId(), removedMenuIds);
                roleBtnMapper.deleteBySystemAndMenuIds(system.getId(), removedMenuIds);
                rolePageMapper.deleteBySystemAndMenuIds(system.getId(), removedMenuIds);
                roleMenuMapper.deleteBySystemAndMenuIds(system.getId(), removedMenuIds);
            }
        }
        systemMenuMapper.deleteSystemMenuBySystemId(system.getId());
        insertSystemMenu(system.getId(), currentMenuIds);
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
        List<Long> validMenuIds = systemMenuMapper.selectExistingMenuIds(menuIds);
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
     * 补充系统类型默认值并校验系统管理平台唯一性。
     *
     * @param system       待新增或修改的系统信息
     * @param originalType 原系统类型，新增时为空
     */
    private void normalizeAndValidateSystemType(SystemDTO system, String originalType) {
        if (StringUtils.isEmpty(system.getSystemType())) {
            system.setSystemType(BUSINESS_PLATFORM_TYPE);
        }
        if (!SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())
                && !BUSINESS_PLATFORM_TYPE.equals(system.getSystemType())) {
            throw new ServiceException("不支持的系统类型");
        }
        if (SYSTEM_MANAGEMENT_TYPE.equals(system.getSystemType())
                && !SYSTEM_MANAGEMENT_TYPE.equals(originalType)
                && systemMapper.countSystemByType(system.getSystemType()) > 0) {
            throw new ServiceException("只能存在一个系统管理平台");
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
