package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.convert.SysRoleConvert;
import com.hk.system.api.domain.dto.SysRoleDTO;
import com.hk.system.domain.*;
import com.hk.system.domain.vo.SysRoleResourceTree;
import com.hk.system.domain.vo.SysSystemResourceTreeNode;
import com.hk.system.mapper.*;
import com.hk.system.service.ISysRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色业务层处理
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {
    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Resource
    private SysRoleDeptMapper roleDeptMapper;

    @Resource
    private SysRoleSystemMapper roleSystemMapper;

    @Resource
    private SysRolePageMapper rolePageMapper;

    @Resource
    private SysRoleBtnMapper roleBtnMapper;

    @Resource
    private SysRoleColumnMapper roleColumnMapper;

    /**
     * 角色租户关系数据访问层。
     */
    @Resource
    private SysRoleTenantMapper roleTenantMapper;

    /**
     * 租户数据访问层。
     */
    @Resource
    private SysTenantMapper tenantMapper;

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
    private SysColumnMapper columnMapper;

    @Resource
    private SysMenuPageMapper menuPageMapper;

    @Resource
    private SysRoleConvert roleConvert;

    @Override
    public List<SysRole> selectRoleList(SysRole role) {
        return roleMapper.selectRoleList(role);
    }

    @Override
    public List<SysRoleDTO> selectRolesByUserId(Long userId) {
        List<SysRole> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<SysRoleDTO> roles = roleConvert.toDtoList(selectRoleAll());
        for (SysRoleDTO role : roles) {
            for (SysRole userRole : userRoles) {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue()) {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }

    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {
        List<SysRole> roles = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> roleKeys = new HashSet<>();
        for (SysRole role : roles) {
            if (StringUtils.isNotNull(role)) {
                roleKeys.addAll(Arrays.asList(role.getRoleKey().trim().split(",")));
            }
        }
        return roleKeys;
    }

    @Override
    public List<SysRole> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new SysRole());
    }

    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    @Override
    public SysRole selectRoleById(Long roleId) {
        return roleMapper.selectRoleById(roleId);
    }

    @Override
    public SysRoleDTO selectRoleDetailById(Long roleId) {
        SysRoleDTO role = roleConvert.toDto(roleMapper.selectRoleById(roleId));
        if (StringUtils.isNotNull(role)) {
            List<Long> systemIds = systemMapper.selectSystemListByRoleId(roleId);
            role.setSystemIds(systemIds.toArray(new Long[0]));
            role.setMenuIds(roleMenuMapper.selectMenuIdsByRoleId(roleId).toArray(new Long[0]));
            role.setPageIds(rolePageMapper.selectPageIdsByRoleId(roleId).toArray(new Long[0]));
            role.setBtnIds(roleBtnMapper.selectBtnIdsByRoleId(roleId).toArray(new Long[0]));
            role.setColumnIds(roleColumnMapper.selectColumnIdsByRoleId(roleId).toArray(new Long[0]));
            role.setTenantIds(roleTenantMapper.selectTenantIdsByRoleId(roleId).toArray(new Long[0]));
        }
        return role;
    }

    @Override
    public SysRoleResourceTree selectRoleResourceTree(Long roleId) {
        List<SysSystem> systems = systemMapper.selectSystemAll();
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        List<SysPage> pages = pageMapper.selectPageAll();
        List<SysBtn> buttons = btnMapper.selectBtnAll();
        List<SysColumn> columns = columnMapper.selectColumnAll();
        List<SysSystemMenu> systemMenus = systemMenuMapper.selectSystemMenuAll();
        List<SysMenuPage> menuPages = menuPageMapper.selectMenuPageList(new SysMenuPage());

        Map<Long, SysMenu> menuById = menus.stream()
                .collect(Collectors.toMap(SysMenu::getMenuId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, List<Long>> menuIdsBySystem = systemMenus.stream().collect(Collectors.groupingBy(
                SysSystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(SysSystemMenu::getMenuId, Collectors.toList())));
        Map<Long, List<SysBtn>> buttonsByPage = buttons.stream()
                .filter(item -> item.getPageId() != null && UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.groupingBy(SysBtn::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<SysColumn>> columnsByPage = columns.stream()
                .filter(item -> item.getPageId() != null)
                .collect(Collectors.groupingBy(SysColumn::getPageId, LinkedHashMap::new, Collectors.toList()));

        List<SysSystemResourceTreeNode> roots = new ArrayList<>();
        for (SysSystem system : systems) {
            SysSystemResourceTreeNode systemNode = resourceNode("system", system.getSystemId(),
                    system.getSystemName(), "SYSTEM");
            Map<Long, SysSystemResourceTreeNode> menuNodes = new LinkedHashMap<>();
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                SysMenu menu = menuById.get(menuId);
                if (menu != null) {
                    menuNodes.put(menuId, new SysSystemResourceTreeNode(
                            scopeKey(system.getSystemId(), menuId), menu.getMenuName(), "MENU", false));
                }
            }
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                SysMenu menu = menuById.get(menuId);
                SysSystemResourceTreeNode menuNode = menuNodes.get(menuId);
                if (menu == null || menuNode == null) {
                    continue;
                }
                List<SysPage> scopedPages = menuPages.stream()
                        .filter(item -> Objects.equals(item.getSystemId(), system.getSystemId()) && Objects.equals(item.getMenuId(), menuId))
                        .map(item -> pages.stream().filter(page -> Objects.equals(page.getPageId(), item.getPageId())).findFirst().orElse(null))
                        .filter(Objects::nonNull).toList();
                attachPages(menuNode, system.getSystemId(), menuId, scopedPages, buttonsByPage, columnsByPage);
                SysSystemResourceTreeNode parent = menuNodes.get(menu.getParentId());
                Objects.requireNonNullElse(parent, systemNode).getChildren().add(menuNode);
            }
            roots.add(systemNode);
        }

        Set<String> validMenuKeys = systemMenus.stream()
                .map(item -> scopeKey(item.getSystemId(), item.getMenuId()))
                .collect(Collectors.toSet());
        Set<String> validPageKeys = menuPages.stream()
                .filter(item -> validMenuKeys.contains(scopeKey(item.getSystemId(), item.getMenuId())))
                .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId()))
                .collect(Collectors.toSet());
        Set<String> validButtonKeys = menuPages.stream()
                .filter(item -> validPageKeys.contains(scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId())))
                .flatMap(item -> buttonsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                        .map(button -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(),
                                "btn", button.getBtnId())))
                .collect(Collectors.toSet());
        Set<String> validColumnKeys = menuPages.stream()
                .filter(item -> validPageKeys.contains(scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId())))
                .flatMap(item -> columnsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                        .map(column -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(),
                                "column", column.getColumnId())))
                .collect(Collectors.toSet());
        Set<Long> validSystemIds = systems.stream().map(SysSystem::getSystemId).collect(Collectors.toSet());

        List<String> checkedKeys = new ArrayList<>();
        if (roleId != null) {
            systemMapper.selectSystemListByRoleId(roleId).stream()
                    .filter(validSystemIds::contains)
                    .map(systemId -> "system:" + systemId)
                    .forEach(checkedKeys::add);
            roleMenuMapper.selectByRoleId(roleId).forEach(item -> {
                String key = scopeKey(item.getSystemId(), item.getMenuId());
                if (validMenuKeys.contains(key)) {
                    checkedKeys.add(key);
                }
            });
            rolePageMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId()))
                    .filter(validPageKeys::contains)
                    .forEach(checkedKeys::add);
            roleBtnMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(), "btn", item.getBtnId()))
                    .filter(validButtonKeys::contains)
                    .forEach(checkedKeys::add);
            roleColumnMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(), "column", item.getColumnId()))
                    .filter(validColumnKeys::contains)
                    .forEach(checkedKeys::add);
        }
        return new SysRoleResourceTree(roots, checkedKeys.stream().distinct().toList());
    }

    @Override
    public boolean checkRoleNameUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkRoleKeyUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public void checkRoleAllowed(SysRole role) {
        if (StringUtils.isNotNull(role.getRoleId()) && role.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    @Override
    public void checkRoleDataScope(Long... roleIds) {
        if (!SecurityUtils.isAdmin()) {
            List<Long> ids = Arrays.stream(roleIds).filter(StringUtils::isNotNull).distinct().toList();
            if (ids.isEmpty()) {
                throw new ServiceException("没有权限访问角色数据");
            }
            List<SysRole> roles = roleMapper.selectRoleListByIds(ids);
            Set<Long> accessibleIds = roles.stream().map(SysRole::getRoleId).collect(Collectors.toSet());
            if (accessibleIds.size() != ids.size()) {
                throw new ServiceException("没有权限访问角色数据");
            }
        }
    }

    @Override
    public int countUserRoleByRoleId(Long roleId) {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRole(SysRoleDTO role) {
        SysRole entity = roleConvert.toEntity(role);
        int rows = roleMapper.insertRole(entity);
        role.setRoleId(entity.getRoleId());
        replaceRoleResources(role);
        replaceRoleTenants(role);
        return rows;
    }

    @Override
    public int batchInsert(List<SysRole> list) {
        return list == null || list.isEmpty() ? 0 : roleMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(SysRoleDTO role) {
        int rows = roleMapper.updateRole(roleConvert.toEntity(role));
        replaceRoleResources(role);
        if (role.getTenantIds() != null) {
            replaceRoleTenants(role);
        }
        return rows;
    }

    @Override
    public int updateRoleStatus(SysRole role) {
        return roleMapper.updateRole(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authDataScope(SysRoleDTO role) {
        roleMapper.updateRole(roleConvert.toEntity(role));
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        return insertRoleDept(role);
    }

    /**
     * 修改角色可访问的租户范围。
     *
     * @param role 角色及租户授权信息
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authTenantScope(SysRoleDTO role) {
        if (role.getRoleId() == null) {
            throw new ServiceException("角色标识不能为空");
        }
        if (role.getTenantIds() == null) {
            role.setTenantIds(new Long[0]);
        }
        replaceRoleTenants(role);
        return 1;
    }

    public int insertRoleMenu(SysRoleDTO role) {
        int rows = 1;
        if (role.getMenuIds() == null || role.getMenuIds().length == 0) {
            return rows;
        }
        List<SysRoleMenu> list = new ArrayList<>();
        for (Long menuId : distinctIds(role.getMenuIds())) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (!list.isEmpty()) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    public int insertRoleDept(SysRoleDTO role) {
        int rows = 1;
        if (role.getDeptIds() == null || role.getDeptIds().length == 0) {
            return rows;
        }
        List<SysRoleDept> list = new ArrayList<>();
        for (Long deptId : role.getDeptIds()) {
            SysRoleDept rd = new SysRoleDept();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (!list.isEmpty()) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    public int insertRoleSystem(SysRoleDTO role) {
        int rows = 1;
        if (role.getSystemIds() == null || role.getSystemIds().length == 0) {
            return rows;
        }
        List<SysRoleSystem> list = new ArrayList<>();
        for (Long systemId : distinctIds(role.getSystemIds())) {
            SysRoleSystem rs = new SysRoleSystem();
            rs.setRoleId(role.getRoleId());
            rs.setSystemId(systemId);
            list.add(rs);
        }
        if (!list.isEmpty()) {
            rows = roleSystemMapper.batchRoleSystem(list);
        }
        return rows;
    }

    private int insertRolePage(SysRoleDTO role) {
        List<SysRolePage> list = distinctIds(role.getPageIds()).stream().map(pageId -> {
            SysRolePage relation = new SysRolePage();
            relation.setRoleId(role.getRoleId());
            relation.setPageId(pageId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : rolePageMapper.batchRolePage(list);
    }

    private int insertRoleBtn(SysRoleDTO role) {
        List<SysRoleBtn> list = distinctIds(role.getBtnIds()).stream().map(btnId -> {
            SysRoleBtn relation = new SysRoleBtn();
            relation.setRoleId(role.getRoleId());
            relation.setBtnId(btnId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : roleBtnMapper.batchRoleBtn(list);
    }

    /**
     * 全量替换角色的系统及上下文资源权限。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleResources(SysRoleDTO role) {
        Long roleId = role.getRoleId();
        boolean contextualResources = role.getResourceGrants() != null && !role.getResourceGrants().isEmpty();
        if (contextualResources) {
            validateContextualResources(role);
        }
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        roleColumnMapper.deleteRoleColumnByRoleId(roleId);
        if (contextualResources) {
            insertContextualResources(role);
            return;
        }
        insertRoleSystem(role);
        List<Long> selectedSystems = distinctIds(role.getSystemIds());
        Set<Long> selectedMenus = new HashSet<>(distinctIds(role.getMenuIds()));
        if (!selectedSystems.isEmpty() && !selectedMenus.isEmpty()) {
            List<SysRoleMenu> menus = systemMenuMapper.selectSystemMenuAll().stream()
                    .filter(item -> selectedSystems.contains(item.getSystemId()) && selectedMenus.contains(item.getMenuId()))
                    .map(item -> {
                        SysRoleMenu relation = new SysRoleMenu();
                        relation.setRoleId(roleId);
                        relation.setSystemId(item.getSystemId());
                        relation.setMenuId(item.getMenuId());
                        return relation;
                    }).toList();
            if (!menus.isEmpty()) roleMenuMapper.batchRoleMenu(menus);
        }
    }

    /**
     * 原子替换角色允许访问的租户集合。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleTenants(SysRoleDTO role) {
        roleTenantMapper.deleteByRoleId(role.getRoleId());
        List<Long> tenantIds = distinctIds(role.getTenantIds());
        if (!tenantIds.isEmpty() && tenantMapper.selectByIds(tenantIds).size() != tenantIds.size()) {
            throw new ServiceException("提交的租户权限包含不存在的租户");
        }
        List<SysRoleTenant> relations = tenantIds.stream().map(tenantId -> {
            SysRoleTenant relation = new SysRoleTenant();
            relation.setRoleId(role.getRoleId());
            relation.setTenantId(tenantId);
            return relation;
        }).toList();
        if (!relations.isEmpty()) {
            roleTenantMapper.batchInsert(relations);
        }
    }

    /**
     * 校验角色上下文资源是否属于当前有效资源关系。
     *
     * @param role 角色授权信息
     */
    private void validateContextualResources(SysRoleDTO role) {
        Set<String> validMenus = systemMenuMapper.selectSystemMenuAll().stream()
                .map(item -> item.getSystemId() + ":" + item.getMenuId()).collect(Collectors.toSet());
        List<SysMenuPage> menuPages = menuPageMapper.selectMenuPageList(new SysMenuPage());
        Set<String> validPages = menuPages.stream()
                .map(item -> item.getSystemId() + ":" + item.getMenuId() + ":" + item.getPageId()).collect(Collectors.toSet());
        Map<Long, List<Long>> buttonIdsByPage = btnMapper.selectBtnAll().stream()
                .filter(item -> item.getPageId() != null && UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.groupingBy(SysBtn::getPageId, LinkedHashMap::new,
                        Collectors.mapping(SysBtn::getBtnId, Collectors.toList())));
        Set<String> validButtons = menuPages.stream()
                .flatMap(item -> buttonIdsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                        .map(btnId -> item.getSystemId() + ":" + item.getMenuId() + ":" + item.getPageId() + ":" + btnId))
                .collect(Collectors.toSet());
        Set<String> validColumns = columnMapper.selectColumnAll().stream()
                .filter(item -> item.getPageId() != null)
                .map(item -> item.getPageId() + ":" + item.getColumnId())
                .collect(Collectors.toSet());

        for (var grant : role.getResourceGrants()) {
            if (grant == null || grant.getSystemId() == null || grant.getMenuId() == null) {
                throw new ServiceException("系统、菜单权限不能为空");
            }
            Long systemId = grant.getSystemId();
            Long menuId = grant.getMenuId();
            Long pageId = grant.getPageId();
            if (!validMenus.contains(systemId + ":" + menuId)) {
                throw new ServiceException("提交的菜单不属于当前系统");
            }
            if (pageId == null) {
                if ((grant.getBtnIds() != null && !grant.getBtnIds().isEmpty())
                        || (grant.getColumnIds() != null && !grant.getColumnIds().isEmpty())) {
                    throw new ServiceException("按钮、列权限必须关联页面");
                }
                continue;
            }
            if (!validPages.contains(systemId + ":" + menuId + ":" + pageId)) {
                throw new ServiceException("提交的页面不属于当前菜单");
            }
            for (Long btnId : distinctIds(grant.getBtnIds() == null ? null : grant.getBtnIds().toArray(new Long[0]))) {
                if (!validButtons.contains(systemId + ":" + menuId + ":" + pageId + ":" + btnId)) {
                    throw new ServiceException("按钮不属于当前页面");
                }
            }
            for (Long columnId : distinctIds(grant.getColumnIds() == null ? null : grant.getColumnIds().toArray(new Long[0]))) {
                if (!validColumns.contains(pageId + ":" + columnId)) {
                    throw new ServiceException("列不属于当前页面");
                }
            }
        }
    }

    /**
     * 批量保存已通过校验的角色上下文资源权限。
     *
     * @param role 角色授权信息
     */
    private void insertContextualResources(SysRoleDTO role) {
        List<SysRoleSystem> systems = new ArrayList<>();
        List<SysRoleMenu> menus = new ArrayList<>();
        List<SysRolePage> pages = new ArrayList<>();
        List<SysRoleBtn> buttons = new ArrayList<>();
        List<SysRoleColumn> columns = new ArrayList<>();
        Set<String> systemKeys = new HashSet<>();
        Set<String> menuKeys = new HashSet<>();
        Set<String> pageKeys = new HashSet<>();
        Set<String> buttonKeys = new HashSet<>();
        Set<String> columnKeys = new HashSet<>();
        for (var grant : role.getResourceGrants()) {
            Long systemId = grant.getSystemId();
            Long menuId = grant.getMenuId();
            Long pageId = grant.getPageId();
            if (systemKeys.add(systemId.toString())) {
                SysRoleSystem item = new SysRoleSystem();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                systems.add(item);
            }
            if (menuKeys.add(systemId + ":" + menuId)) {
                SysRoleMenu item = new SysRoleMenu();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                item.setMenuId(menuId);
                menus.add(item);
            }
            if (pageId == null) {
                continue;
            }
            if (pageKeys.add(systemId + ":" + menuId + ":" + pageId)) {
                SysRolePage item = new SysRolePage();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                item.setMenuId(menuId);
                item.setPageId(pageId);
                pages.add(item);
            }
            for (Long btnId : distinctIds(grant.getBtnIds() == null ? null : grant.getBtnIds().toArray(new Long[0]))) {
                String key = systemId + ":" + menuId + ":" + pageId + ":" + btnId;
                if (buttonKeys.add(key)) {
                    SysRoleBtn item = new SysRoleBtn();
                    item.setRoleId(role.getRoleId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    item.setPageId(pageId);
                    item.setBtnId(btnId);
                    buttons.add(item);
                }
            }
            for (Long columnId : distinctIds(grant.getColumnIds() == null ? null : grant.getColumnIds().toArray(new Long[0]))) {
                String key = systemId + ":" + menuId + ":" + pageId + ":" + columnId;
                if (columnKeys.add(key)) {
                    SysRoleColumn item = new SysRoleColumn();
                    item.setRoleId(role.getRoleId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    item.setPageId(pageId);
                    item.setColumnId(columnId);
                    columns.add(item);
                }
            }
        }
        if (!systems.isEmpty()) roleSystemMapper.batchRoleSystem(systems);
        if (!menus.isEmpty()) roleMenuMapper.batchRoleMenu(menus);
        if (!pages.isEmpty()) rolePageMapper.batchRolePage(pages);
        if (!buttons.isEmpty()) roleBtnMapper.batchRoleBtn(buttons);
        if (!columns.isEmpty()) roleColumnMapper.batchRoleColumn(columns);
    }

    private List<Long> distinctIds(Long[] ids) {
        if (ids == null) {
            return List.of();
        }
        return Arrays.stream(ids).filter(StringUtils::isNotNull).distinct().toList();
    }

    private SysSystemResourceTreeNode resourceNode(String prefix, Long id, String label, String type) {
        return new SysSystemResourceTreeNode(prefix + ":" + id, label, type, false);
    }

    private String scopeKey(Long systemId, Long menuId) {
        return "system:" + systemId + "/menu:" + menuId;
    }

    private String scopeKey(Long systemId, Long menuId, Long pageId, Object... resource) {
        String key = scopeKey(systemId, menuId);
        if (pageId != null) key += "/page:" + pageId;
        if (resource.length > 0) {
            String type = resource[0] instanceof String ? (String) resource[0] : "btn";
            Object id = resource[0] instanceof String && resource.length > 1 ? resource[1] : resource[0];
            key += "/" + type + ":" + id;
        }
        return key;
    }

    private void attachPages(SysSystemResourceTreeNode menuNode, Long systemId, Long menuId, List<SysPage> pages,
                             Map<Long, List<SysBtn>> buttonsByPage, Map<Long, List<SysColumn>> columnsByPage) {
        Map<Long, SysSystemResourceTreeNode> pageNodes = new LinkedHashMap<>();
        for (SysPage page : pages) {
            SysSystemResourceTreeNode pageNode = new SysSystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId()), page.getPageName(), "PAGE", false);
            for (SysBtn button : buttonsByPage.getOrDefault(page.getPageId(), List.of())) {
                pageNode.getChildren().add(new SysSystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId(), "btn", button.getBtnId()), button.getBtnName(), "BTN", false));
            }
            for (SysColumn column : columnsByPage.getOrDefault(page.getPageId(), List.of())) {
                pageNode.getChildren().add(new SysSystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId(), "column", column.getColumnId()), column.getColumnName(), "COLUMN", false));
            }
            pageNodes.put(page.getPageId(), pageNode);
        }
        for (SysPage page : pages) {
            SysSystemResourceTreeNode pageNode = pageNodes.get(page.getPageId());
            SysSystemResourceTreeNode parent = pageNodes.get(page.getParentId());
            if (parent == null) {
                menuNode.getChildren().add(pageNode);
            } else {
                parent.getChildren().add(pageNode);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleById(Long roleId) {
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        roleColumnMapper.deleteRoleColumnByRoleId(roleId);
        roleTenantMapper.deleteByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRole(roleId));
            checkRoleDataScope(roleId);
            SysRole role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        roleMenuMapper.deleteRoleMenu(roleIds);
        roleDeptMapper.deleteRoleDept(roleIds);
        roleSystemMapper.deleteRoleSystem(roleIds);
        rolePageMapper.deleteRolePage(roleIds);
        roleBtnMapper.deleteRoleBtn(roleIds);
        roleColumnMapper.deleteRoleColumn(roleIds);
        roleTenantMapper.deleteByRoleIds(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    @Override
    public int deleteAuthUser(SysUserRole userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        List<SysUserRole> list = new ArrayList<>();
        for (Long userId : userIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }
}
