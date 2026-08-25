package com.hk.system.service.impl;

import com.hk.system.api.domain.User;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.PermissionResourceRow;
import com.hk.system.mapper.PermissionResourceMapper;
import com.hk.system.service.IPermissionResourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 登录会话权限资源快照构建服务。
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Service
public class PermissionResourceServiceImpl implements IPermissionResourceService {

    private static final String SYSTEM_USER_TYPE = "00";
    private static final String SYSTEM_MANAGEMENT_TYPE = "0";
    private static final String BUSINESS_PLATFORM_TYPE = "1";

    @Resource
    private PermissionResourceMapper permissionResourceMapper;

    @Override
    public PermissionResource getResource(User user) {
        PermissionResource result = new PermissionResource();
        Map<Long, PermissionResource.SystemResource> systems = new LinkedHashMap<>();
        Map<String, PermissionResource.MenuResource> menus = new LinkedHashMap<>();
        Map<String, PermissionResource.PageResource> pages = new LinkedHashMap<>();
        Map<String, PermissionResource.BtnResource> btns = new LinkedHashMap<>();
        Map<String, PermissionResource.ColumnResource> columns = new LinkedHashMap<>();

        boolean systemUser = SYSTEM_USER_TYPE.equals(user.getUserType());
        boolean allAccess = user.isAdmin();
        String systemType = systemUser ? SYSTEM_MANAGEMENT_TYPE : BUSINESS_PLATFORM_TYPE;
        for (PermissionResourceRow row : permissionResourceMapper.selectResourceRows(
                user.getUserId(), allAccess, systemType)) {
            PermissionResource.SystemResource system = systems.computeIfAbsent(row.getSystemId(), id -> {
                PermissionResource.SystemResource value = new PermissionResource.SystemResource();
                value.setSystemId(id);
                value.setCode(row.getSystemCode());
                value.setName(row.getSystemName());
                value.setSystemType(row.getSystemType());
                value.setIcon(row.getSystemIcon());
                value.setPath(row.getSystemPath());
                value.setOrderNum(row.getSystemOrderNum());
                result.getSystems().add(value);
                return value;
            });
            if (row.getMenuId() == null) {
                continue;
            }
            String menuKey = row.getSystemId() + ":" + row.getMenuId();
            PermissionResource.MenuResource menu = menus.computeIfAbsent(menuKey, id -> {
                PermissionResource.MenuResource value = new PermissionResource.MenuResource();
                value.setMenuId(row.getMenuId());
                value.setName(row.getMenuName());
                value.setParentId(row.getMenuParentId());
                value.setOrderNum(row.getMenuOrderNum());
                value.setPath(row.getMenuPath());
                value.setIcon(row.getMenuIcon());
                return value;
            });
            if (row.getPageId() == null) {
                continue;
            }
            String pageKey = row.getSystemId() + ":" + row.getMenuId() + ":" + row.getPageId();
            PermissionResource.PageResource page = pages.computeIfAbsent(pageKey, id -> {
                PermissionResource.PageResource value = new PermissionResource.PageResource();
                value.setPageId(row.getPageId());
                value.setName(row.getPageName());
                value.setParentId(row.getPageParentId());
                value.setOrderNum(row.getPageOrderNum());
                value.setPath(row.getPagePath());
                value.setComponent(row.getPageComponent());
                value.setRouteName(row.getPageRouteName());
                value.setIcon(row.getPageIcon());
                value.setColumnPermissionConfigured(Boolean.TRUE.equals(row.getColumnPermissionConfigured()));
                return value;
            });
            if (row.getBtnId() != null) {
                String key = pageKey + ":btn:" + row.getBtnId();
                btns.computeIfAbsent(key, id -> {
                    PermissionResource.BtnResource value = new PermissionResource.BtnResource();
                    value.setBtnId(row.getBtnId());
                    value.setName(row.getBtnName());
                    value.setOrderNum(row.getBtnOrderNum());
                    page.getBtns().add(value);
                    return value;
                });
            }
            if (row.getColumnId() != null) {
                String key = pageKey + ":column:" + row.getColumnId();
                columns.computeIfAbsent(key, id -> {
                    PermissionResource.ColumnResource value = new PermissionResource.ColumnResource();
                    value.setColumnId(row.getColumnId());
                    value.setParentId(row.getColumnParentId());
                    value.setCode(row.getColumnCode());
                    value.setName(row.getColumnName());
                    value.setDataType(row.getColumnDataType());
                    value.setDataSource(row.getColumnDataSource());
                    value.setDataSourceParams(row.getColumnDataSourceParams());
                    value.setOrderNum(row.getColumnOrderNum());
                    page.getColumns().add(value);
                    return value;
                });
            }
        }
        assembleMenuTree(result, menus, pages);
        return result;
    }

    /**
     * 按角色权限树规则组装菜单和页面的父子层级。
     *
     * @param resource 权限资源结果
     * @param menus 菜单节点索引
     * @param pages 页面节点索引
     */
    private void assembleMenuTree(PermissionResource resource,
                                   Map<String, PermissionResource.MenuResource> menus,
                                   Map<String, PermissionResource.PageResource> pages) {
        Comparator<PermissionResource.MenuResource> menuOrder = Comparator
                .comparing(PermissionResource.MenuResource::getOrderNum,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(PermissionResource.MenuResource::getMenuId);
        Comparator<PermissionResource.PageResource> pageOrder = Comparator
                .comparing(PermissionResource.PageResource::getOrderNum,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(PermissionResource.PageResource::getPageId);
        for (PermissionResource.SystemResource system : resource.getSystems()) {
            List<PermissionResource.MenuResource> systemMenus = menus.entrySet().stream()
                    .filter(entry -> entry.getKey().startsWith(system.getSystemId() + ":"))
                    .map(Map.Entry::getValue)
                    .distinct()
                    .sorted(menuOrder)
                    .toList();
            system.getMenus().clear();
            Map<Long, PermissionResource.MenuResource> menuById = new LinkedHashMap<>();
            for (PermissionResource.MenuResource menu : systemMenus) {
                menu.getChildren().clear();
                menu.getPages().clear();
                menuById.put(menu.getMenuId(), menu);
            }
            for (PermissionResource.MenuResource menu : systemMenus) {
                PermissionResource.MenuResource parent = menuById.get(menu.getParentId());
                if (parent == null) {
                    system.getMenus().add(menu);
                } else {
                    parent.getChildren().add(menu);
                }
                String menuPrefix = system.getSystemId() + ":" + menu.getMenuId() + ":";
                List<PermissionResource.PageResource> menuPages = pages.entrySet().stream()
                        .filter(entry -> entry.getKey().startsWith(menuPrefix))
                        .map(Map.Entry::getValue)
                        .distinct()
                        .sorted(pageOrder)
                        .toList();
                Map<Long, PermissionResource.PageResource> pageById = new LinkedHashMap<>();
                for (PermissionResource.PageResource page : menuPages) {
                    page.getChildren().clear();
                    pageById.put(page.getPageId(), page);
                }
                for (PermissionResource.PageResource page : menuPages) {
                    PermissionResource.PageResource parentPage = pageById.get(page.getParentId());
                    if (parentPage == null) {
                        menu.getPages().add(page);
                    } else {
                        parentPage.getChildren().add(page);
                    }
                }
            }
        }
    }

}
