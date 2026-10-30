import { request } from './request';
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listMenus(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/menu/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getMenu(menuId) {
    return request({
        path: `/system/menu/getInfo/${menuId}`,
        method: 'GET'
    });
}
export function getMenuTreeSelect(query = {}) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/menu/treeselect${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
