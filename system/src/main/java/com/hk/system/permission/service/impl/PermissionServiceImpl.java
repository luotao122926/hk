package com.hk.system.permission.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.permission.domain.Role;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.domain.dto.PermissionResourceQueryDTO;
import com.hk.system.permission.domain.dto.PermissionResourceQueryDTO.ResourceContext;
import com.hk.system.permission.domain.vo.PermissionResourceContextVO;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.permission.service.IPermissionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 统一加载角色标识、页面资源及数据权限，复用当前用户和角色查询，始终使用主库。
 *
 * @author hk
 * @date 2026-11-06 10:30:54
 */
@Service
@DS("")
@Slf4j
public class PermissionServiceImpl implements IPermissionService {

    /**
     * 系统管理平台类型。
     */
    private static final String SYSTEM_MANAGEMENT_TYPE = "0";

    /**
     * 业务平台类型。
     */
    private static final String BUSINESS_PLATFORM_TYPE = "1";

    /**
     * 单次查询最多传递的父级上下文数量，限制派生表规模及绑定参数数量。
     */
    private static final int RESOURCE_CONTEXT_BATCH_SIZE = 200;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private IDataScopeService dataScopeService;

    /**
     * 一次加载有效角色，并同步构建页面权限和数据权限；异常规则不阻断菜单资源返回。
     *
     * @param loginUser 已包含数据库最新用户信息的登录上下文
     * @throws ServiceException 用户信息缺失时抛出
     */
    @Override
    public void loadPermissions(LoginUser loginUser) {
        if (loginUser == null || loginUser.getSysUser() == null || loginUser.getSysUser().getId() == null) {
            throw new ServiceException("加载权限必须提供当前用户信息");
        }
        long startNanos = java.lang.System.nanoTime();
        UserVO user = loginUser.getSysUser();
        boolean allAccess = UserConstants.isAdmin(user.getId());
        List<Role> roles = allAccess ? List.of() : roleMapper.selectRolePermissionByUserId(user.getId()).stream()
                .filter(role -> CommonStatus.ENABLED.getCode().equals(role.getStatus()))
                .toList();
        List<Long> roleIds = roles.stream().map(Role::getId).distinct().toList();
        Set<String> roleKeys = new LinkedHashSet<>();
        if (allAccess) {
            roleKeys.add(Constants.SUPER_ADMIN);
        } else {
            roles.stream().filter(role -> StringUtils.isNotNull(role.getRoleKey())).forEach(role -> {
                Arrays.stream(role.getRoleKey().split(",")).map(String::trim)
                        .filter(key -> !key.isEmpty()).forEach(roleKeys::add);
            });
        }
        loginUser.setRoles(roleKeys);
        long roleEndNanos = java.lang.System.nanoTime();
        loginUser.setDataPermission(dataScopeService.getDataScope(user, roleIds));
        long scopeEndNanos = java.lang.System.nanoTime();
        PermissionResourceQueryDTO query = new PermissionResourceQueryDTO();
        query.setRoleIds(roleIds);
        query.setAllAccess(allAccess);
        query.setSystemType(UserConstants.SYSTEM_PLATFORM_USER.equals(user.getUserType())
                ? SYSTEM_MANAGEMENT_TYPE : BUSINESS_PLATFORM_TYPE);
        PermissionResource result = new PermissionResource();
        loginUser.setPermissionResource(result);
        List<PermissionResource.SystemResource> systems = !allAccess && roleIds.isEmpty() ? List.of()
                : roleMapper.selectPermissionSystems(query);
        result.getSystems().addAll(systems);
        if (systems.isEmpty()) {
            logPermissionLoad(user.getId(), startNanos, roleEndNanos, scopeEndNanos, java.lang.System.nanoTime());
            return;
        }
        query.setSystemIds(systems.stream().map(PermissionResource.SystemResource::getSystemId).toList());
        List<PermissionResourceContextVO> menuRows = roleMapper.selectPermissionMenus(query);
        List<ResourceContext> menuContexts = menuRows.stream()
                .map(row -> new ResourceContext(row.getSystemId(), row.getMenuId(), null)).toList();
        List<PermissionResourceContextVO> pageRows = loadScopedResources(query, menuContexts,
                roleMapper::selectPermissionPages);
        List<ResourceContext> pageContexts = pageRows.stream()
                .map(row -> new ResourceContext(row.getSystemId(), row.getMenuId(), row.getPageId())).toList();
        List<PermissionResourceContextVO> buttonRows = loadScopedResources(query, pageContexts,
                roleMapper::selectPermissionButtons);
        List<PermissionResourceContextVO> columnRows = loadScopedResources(query, pageContexts,
                roleMapper::selectPermissionColumns);
        long queryEndNanos = java.lang.System.nanoTime();

        Map<Long, PermissionResource.SystemResource> systemsById = systems.stream().collect(Collectors.toMap(
                PermissionResource.SystemResource::getSystemId, Function.identity()));
        Map<MenuKey, PermissionResource.MenuResource> menus = new LinkedHashMap<>();
        for (PermissionResourceContextVO row : menuRows) {
            if (systemsById.containsKey(row.getSystemId())) {
                menus.put(new MenuKey(row.getSystemId(), row.getMenuId()), row.getMenu());
            }
        }
        Map<PageKey, PermissionResource.PageResource> pages = new LinkedHashMap<>();
        for (PermissionResourceContextVO row : pageRows) {
            if (menus.containsKey(new MenuKey(row.getSystemId(), row.getMenuId()))) {
                pages.put(new PageKey(row.getSystemId(), row.getMenuId(), row.getPageId()), row.getPage());
            }
        }
        for (PermissionResourceContextVO row : buttonRows) {
            PermissionResource.PageResource page = pages.get(
                    new PageKey(row.getSystemId(), row.getMenuId(), row.getPageId()));
            if (page != null) {
                page.getBtns().add(row.getBtn());
            }
        }
        for (PermissionResourceContextVO row : columnRows) {
            PermissionResource.PageResource page = pages.get(
                    new PageKey(row.getSystemId(), row.getMenuId(), row.getPageId()));
            if (page != null) {
                page.getColumns().add(row.getColumn());
            }
        }
        for (Map.Entry<PageKey, PermissionResource.PageResource> entry : pages.entrySet()) {
            PageKey key = entry.getKey();
            PermissionResource.PageResource page = entry.getValue();
            PermissionResource.PageResource parent = pages.get(new PageKey(
                    key.systemId(), key.menuId(), page.getParentId()));
            if (parent == null) {
                menus.get(new MenuKey(key.systemId(), key.menuId())).getPages().add(page);
            } else {
                parent.getChildren().add(page);
            }
        }
        for (Map.Entry<MenuKey, PermissionResource.MenuResource> entry : menus.entrySet()) {
            MenuKey key = entry.getKey();
            PermissionResource.MenuResource menu = entry.getValue();
            PermissionResource.MenuResource parent = menus.get(new MenuKey(key.systemId(), menu.getParentId()));
            if (parent == null) {
                systemsById.get(key.systemId()).getMenus().add(menu);
            } else {
                parent.getChildren().add(menu);
            }
        }
        logPermissionLoad(user.getId(), startNanos, roleEndNanos, scopeEndNanos, queryEndNanos);
    }

    /**
     * 分批传递已授权的父级上下文，空范围直接结束，避免下级 SQL 重复计算上级授权。
     * 每个父级上下文只属于一个批次，保留对应页面及明细在该上下文内的查询顺序。
     *
     * @param query 当前用户及角色条件
     * @param contexts 上一阶段已确认的父级上下文
     * @param loader 当前层的批量资源查询
     * @return 当前层各批次合并后的资源
     */
    private List<PermissionResourceContextVO> loadScopedResources(PermissionResourceQueryDTO query,
            List<ResourceContext> contexts,
            Function<PermissionResourceQueryDTO, List<PermissionResourceContextVO>> loader) {
        List<PermissionResourceContextVO> rows = new ArrayList<>();
        for (int start = 0; start < contexts.size(); start += RESOURCE_CONTEXT_BATCH_SIZE) {
            query.setContexts(contexts.subList(start, Math.min(start + RESOURCE_CONTEXT_BATCH_SIZE, contexts.size())));
            rows.addAll(loader.apply(query));
        }
        return rows;
    }

    /**
     * 记录成功加载及空资源分支的各阶段耗时，供定位数据库与组装开销。
     *
     * @param userId 当前用户标识
     * @param startNanos 加载开始时间
     * @param roleEndNanos 角色标识加载完成时间
     * @param scopeEndNanos 数据权限加载完成时间
     * @param queryEndNanos 资源查询完成时间
     */
    private void logPermissionLoad(Long userId, long startNanos, long roleEndNanos,
                                   long scopeEndNanos, long queryEndNanos) {
        long endNanos = java.lang.System.nanoTime();
        log.debug("权限加载耗时，userId={}，rolesMs={}，dataScopeMs={}，resourcesMs={}，assemblyMs={}，totalMs={}",
                userId, TimeUnit.NANOSECONDS.toMillis(roleEndNanos - startNanos),
                TimeUnit.NANOSECONDS.toMillis(scopeEndNanos - roleEndNanos),
                TimeUnit.NANOSECONDS.toMillis(queryEndNanos - scopeEndNanos),
                TimeUnit.NANOSECONDS.toMillis(endNanos - queryEndNanos),
                TimeUnit.NANOSECONDS.toMillis(endNanos - startNanos));
    }

    /**
     * 从已加载资源树收集页面列权限，不再查询数据库。
     *
     * @param resource 当前用户页面权限树
     * @return 系统、最终菜单、最终页面组成的权限键与列编码集合
     */
    @Override
    public Map<String, Set<String>> getColumnPermissionScopes(PermissionResource resource) {
        Map<String, Set<String>> scopes = new LinkedHashMap<>();
        for (PermissionResource.SystemResource system : resource.getSystems()) {
            for (PermissionResource.MenuResource menu : system.getMenus()) {
                collectColumnPermissionScopes(scopes, system.getSystemId(), menu);
            }
        }
        return scopes;
    }

    /**
     * 递归收集菜单及子菜单下的列权限，使用最终菜单构建权限键。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menu     菜单资源
     */
    private void collectColumnPermissionScopes(Map<String, Set<String>> scopes, Long systemId,
                                               PermissionResource.MenuResource menu) {
        if (menu == null) {
            return;
        }
        if (menu.getPages() != null) {
            for (PermissionResource.PageResource page : menu.getPages()) {
                collectPageColumnPermissionScopes(scopes, systemId, menu.getMenuId(), page);
            }
        }
        if (menu.getChildren() != null) {
            for (PermissionResource.MenuResource child : menu.getChildren()) {
                collectColumnPermissionScopes(scopes, systemId, child);
            }
        }
    }

    /**
     * 递归收集页面及子页面的列权限，使用最终页面构建权限键。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param page     页面资源
     */
    private void collectPageColumnPermissionScopes(Map<String, Set<String>> scopes, Long systemId,
                                                   Long menuId, PermissionResource.PageResource page) {
        if (page == null) {
            return;
        }
        String key = systemId + ":" + menuId + ":" + page.getPageId();
        Set<String> columnCodes = scopes.computeIfAbsent(key, ignored -> new HashSet<>());
        if (page.getColumns() != null) {
            page.getColumns().forEach(column -> {
                if (column != null && column.getCode() != null) {
                    columnCodes.add(column.getCode());
                }
            });
        }
        if (page.getChildren() != null) {
            for (PermissionResource.PageResource child : page.getChildren()) {
                collectPageColumnPermissionScopes(scopes, systemId, menuId, child);
            }
        }
    }

    /**
     * 菜单授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     */
    private record MenuKey(Long systemId, Long menuId) {
    }

    /**
     * 页面授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param pageId   页面标识
     */
    private record PageKey(Long systemId, Long menuId, Long pageId) {
    }

}
