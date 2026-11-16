import { queryRequest, request } from './request';
export function listMenus(query) {
    return queryRequest(`/system/menu/list`, query);
}
export function getMenu(menuId) {
    return request({
        path: `/system/menu/getInfo/${menuId}`,
        method: 'GET'
    });
}
export function getMenuTreeSelect(query = {}) {
    return queryRequest(`/system/menu/treeselect`, query);
}
export function getMenuPageTree(menuId) {
    const queryString = menuId ? new URLSearchParams({ menuId: String(menuId) }).toString() : '';
    return request({
        path: `/system/menu/pageTree${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function createMenu(payload) {
    return request({
        path: '/system/menu/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateMenu(payload) {
    return request({
        path: '/system/menu/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function copyMenu(menuId, payload) {
    return request({
        path: `/system/menu/copy/${menuId}`,
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateMenuSort(payload) {
    return request({
        path: '/system/menu/updateSort',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteMenu(menuId) {
    return request({
        path: `/system/menu/remove/${menuId}`,
        method: 'DELETE'
    });
}
