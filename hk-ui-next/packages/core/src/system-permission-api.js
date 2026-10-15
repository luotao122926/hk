import { request } from './request';
import { getPermissionResourceSnapshot, getUserProfile, setPermissionResourceSnapshot } from './storage';
function flattenMenus(menus) {
    return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children || [])]);
}
function findMenu(menus, menuId) {
    return flattenMenus(menus).find((item) => String(item.menuId) === String(menuId));
}
function flattenPages(pages) {
    return pages.flatMap((page) => [page, ...flattenPages(page.children || [])]);
}
let permissionResourceRequest = null;
export function getPermissionResource() {
    if (permissionResourceRequest) {
        return permissionResourceRequest;
    }
    permissionResourceRequest = request({
        path: '/system/permission/resource',
        method: 'GET'
    }).then((response) => {
        setPermissionResourceSnapshot(response.data, getUserProfile()?.userId);
        return response;
    }).finally(() => {
        permissionResourceRequest = null;
    });
    return permissionResourceRequest;
}
export function getCachedPermissionResource(options = {}) {
    return getPermissionResourceSnapshot(getUserProfile()?.userId, options);
}
export function resolvePageDisplayPermission(resource, context) {
    const system = resource?.systems.find(item => String(item.systemId) === String(context.systemId));
    const menu = system && findMenu(system.menus, context.menuId);
    const page = menu && flattenPages(menu.pages).find(item => String(item.pageId) === String(context.pageId));
    return {
        buttonIds: page?.btns.map(item => item.btnId) || [],
        buttons: page?.btns || [],
        columns: page?.columns || [],
        columnCodes: page?.columns.map(item => item.code) || [],
        // 旧版缓存资源不包含此标记，在刷新前默认采用限制性行为。
        columnPermissionConfigured: page?.columnPermissionConfigured !== false,
    };
}
export function filterPermittedColumns(columns, allowedCodes) {
    const allowed = new Set(allowedCodes);
    return columns.filter((column) => allowed.has(String(column.key || column.prop || column.field || '')));
}
