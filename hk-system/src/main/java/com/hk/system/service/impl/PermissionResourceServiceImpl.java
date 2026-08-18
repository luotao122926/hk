package com.hk.system.service.impl;

import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.PermissionResourceRow;
import com.hk.system.mapper.PermissionResourceMapper;
import com.hk.system.service.IPermissionResourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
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
    public PermissionResource getResource(SysUser user) {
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
                value.setComponent(row.getMenuComponent());
                value.setRouteName(row.getMenuRouteName());
                value.setIcon(row.getMenuIcon());
                system.getMenus().add(value);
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
                menu.getPages().add(value);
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
                    value.setOrderNum(row.getColumnOrderNum());
                    page.getColumns().add(value);
                    return value;
                });
            }
        }
        return result;
    }

}
