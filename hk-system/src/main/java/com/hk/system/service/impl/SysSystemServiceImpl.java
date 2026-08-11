package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.convert.SysSystemConvert;
import com.hk.system.api.domain.dto.SysSystemDTO;
import com.hk.system.domain.SysBtn;
import com.hk.system.domain.SysMenu;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysSystemMenu;
import com.hk.system.domain.vo.SysSystemResourceTree;
import com.hk.system.domain.vo.SysSystemResourceTreeNode;
import com.hk.system.mapper.*;
import com.hk.system.service.ISysSystemService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 系统模块管理服务实现。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
@Service
public class SysSystemServiceImpl extends ServiceImpl<SysSystemMapper, SysSystem> implements ISysSystemService {
    private static final String SYSTEM_MANAGEMENT_TYPE = "0";
    private static final String BUSINESS_PLATFORM_TYPE = "1";
    @Resource
    private SysSystemMapper systemMapper;

    @Resource
    private SysSystemMenuMapper systemMenuMapper;

    @Resource
    private SysMenuMapper menuMapper;

    @Resource
    private SysPageMapper pageMapper;

    @Resource
    private SysBtnMapper btnMapper;

    @Resource
    private SysMenuPageMapper menuPageMapper;

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysRolePageMapper rolePageMapper;

    @Resource
    private SysRoleBtnMapper roleBtnMapper;

    @Resource
    private SysRoleColumnMapper roleColumnMapper;

    @Resource
    private SysSystemConvert systemConvert;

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
    public SysSystemResourceTree selectSystemResourceTree(Long systemId) {
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        List<SysPage> pages = pageMapper.selectPageAll();
        List<SysBtn> buttons = btnMapper.selectBtnAll();
        List<Long> checkedMenuIds = systemId == null || systemId <= 0
                ? List.of()
                : systemMenuMapper.selectMenuListBySystemId(systemId);

        Map<String, SysSystemResourceTreeNode> nodeMap = new LinkedHashMap<>();
        Map<String, List<SysSystemResourceTreeNode>> childrenByParent = new HashMap<>();

        for (SysMenu menu : menus) {
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    menuKey(menu.getMenuId()), menu.getMenuName(), "M", false);
            nodeMap.put(node.getId(), node);
            childrenByParent.computeIfAbsent(menuKey(menu.getParentId()), key -> new ArrayList<>()).add(node);
        }
        Map<Long, SysPage> pageById = pages.stream().collect(java.util.stream.Collectors.toMap(
                SysPage::getPageId, page -> page, (left, right) -> left));
        List<SysMenuPage> menuPages = menuPageMapper.selectMenuPageList(new SysMenuPage()).stream()
                .filter(relation -> Objects.equals(systemId, relation.getSystemId()))
                .toList();
        for (SysMenuPage relation : menuPages) {
            SysPage page = pageById.get(relation.getPageId());
            if (page == null) {
                continue;
            }
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    pageKey(page.getPageId()), page.getPageName(), "C", true);
            nodeMap.put(node.getId(), node);
            String parentKey = page.getParentId() == null || page.getParentId() == 0
                    ? menuKey(relation.getMenuId())
                    : pageKey(page.getParentId());
            childrenByParent.computeIfAbsent(parentKey, key -> new ArrayList<>()).add(node);
        }
        for (SysBtn button : buttons) {
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    btnKey(button.getBtnId()), button.getBtnName(), "F", true);
            childrenByParent.computeIfAbsent(pageKey(button.getPageId()), key -> new ArrayList<>()).add(node);
        }
        for (Map.Entry<String, List<SysSystemResourceTreeNode>> entry : childrenByParent.entrySet()) {
            SysSystemResourceTreeNode parent = nodeMap.get(entry.getKey());
            if (parent != null) {
                parent.getChildren().addAll(entry.getValue());
            }
        }

        List<SysSystemResourceTreeNode> roots = childrenByParent.getOrDefault(menuKey(0L), List.of());
        List<String> checkedKeys = new ArrayList<>();
        for (Long menuId : checkedMenuIds) {
            SysSystemResourceTreeNode node = nodeMap.get(menuKey(menuId));
            if (node != null) {
                collectCheckedKeys(node, checkedKeys);
            }
        }
        return new SysSystemResourceTree(roots, checkedKeys);
    }

    @Override
    public SysSystem selectSystemById(Long systemId) {
        return systemMapper.selectSystemById(systemId);
    }

    @Override
    public SysSystemDTO selectSystemDetailById(Long systemId) {
        SysSystemDTO system = systemConvert.toDto(systemMapper.selectSystemById(systemId));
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
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    public boolean checkSystemCodeUnique(SysSystem system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        SysSystem info = systemMapper.checkSystemCodeUnique(system.getSystemCode());
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSystem(SysSystemDTO system) {
        normalizeAndValidateSystemType(system);
        SysSystem entity = systemConvert.toEntity(system);
        int rows = systemMapper.insertSystem(entity);
        system.setSystemId(entity.getSystemId());
        insertSystemMenu(system.getSystemId(), resolveValidMenuIds(system));
        return rows;
    }

    @Override
    public int batchInsert(List<SysSystem> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        long managementCount = 0;
        for (SysSystem system : list) {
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
    public int updateSystem(SysSystemDTO system) {
        normalizeAndValidateSystemType(system);
        List<Long> previousMenuIds = systemMenuMapper.selectMenuListBySystemId(system.getSystemId());
        List<Long> currentMenuIds = resolveValidMenuIds(system);
        int rows = systemMapper.updateSystem(systemConvert.toEntity(system));
        deleteRoleResourcesForRemovedMenus(system.getSystemId(), previousMenuIds, currentMenuIds);
        systemMenuMapper.deleteSystemMenuBySystemId(system.getSystemId());
        insertSystemMenu(system.getSystemId(), currentMenuIds);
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
        return systemMapper.deleteSystemByIds(systemIds);
    }

    /**
     * 解析并校验系统需要绑定的菜单标识。
     *
     * @param system 系统信息
     * @return 已去重且有效的菜单标识集合
     */
    private List<Long> resolveValidMenuIds(SysSystemDTO system) {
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
     * @param menuIds 菜单标识集合
     * @return 新增数量
     */
    private int insertSystemMenu(Long systemId, List<Long> menuIds) {
        if (menuIds == null || menuIds.isEmpty()) {
            return 0;
        }
        List<SysSystemMenu> list = new ArrayList<>();
        for (Long menuId : menuIds) {
            SysSystemMenu systemMenu = new SysSystemMenu();
            systemMenu.setSystemId(systemId);
            systemMenu.setMenuId(menuId);
            list.add(systemMenu);
        }
        return systemMenuMapper.batchSystemMenu(list);
    }

    /**
     * 清理系统已解绑菜单及其下级资源的角色权限。
     *
     * @param systemId 系统标识
     * @param previousMenuIds 原菜单标识集合
     * @param currentMenuIds 当前菜单标识集合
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
    private void normalizeAndValidateSystemType(SysSystemDTO system) {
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

    private String menuKey(Long id) {
        return "menu:" + (id == null ? 0L : id);
    }

    private String pageKey(Long id) {
        return "page:" + (id == null ? 0L : id);
    }

    private String btnKey(Long id) {
        return "btn:" + (id == null ? 0L : id);
    }

    private void collectCheckedKeys(SysSystemResourceTreeNode node, List<String> checkedKeys) {
        checkedKeys.add(node.getId());
        for (SysSystemResourceTreeNode child : node.getChildren()) {
            collectCheckedKeys(child, checkedKeys);
        }
    }
}
