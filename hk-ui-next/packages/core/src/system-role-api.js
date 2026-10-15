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
export function listRoles(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/role/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getRole(roleId, showError = true) {
    return request({
        path: `/system/role/getInfo/${roleId}`,
        method: 'GET', showError
    });
}
export function createRole(payload) {
    return request({
        path: '/system/role/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateRole(payload) {
    return request({
        path: '/system/role/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteRole(roleId) {
    return request({
        path: `/system/role/remove/${roleId}`,
        method: 'DELETE'
    });
}
export function changeRoleStatus(roleId, status) {
    return request({
        path: '/system/role/changeStatus',
        method: 'PUT',
        body: JSON.stringify({ roleId, status })
    });
}
export function getRoleMenuTree(roleId) {
    return request({
        path: `/system/menu/roleMenuTreeselect/${roleId}`,
        method: 'GET'
    });
}
export function getMenuTree() {
    return request({
        path: '/system/menu/treeselect',
        method: 'GET'
    });
}
export function getRoleResourceTree(roleId) {
    return request({
        path: roleId === undefined ? '/system/role/resourceTree' : `/system/role/resourceTree/${roleId}`,
        method: 'GET'
    });
}
export function getRoleDeptTree(roleId, showError = true) {
    return request({
        path: `/system/role/deptTree/${roleId}`,
        method: 'GET', showError
    });
}
export function updateRoleDataScope(roleId, payload) {
    return request({
        path: `/system/role/dataScope/${roleId}`,
        method: 'PUT', showError: false,
        body: JSON.stringify(payload)
    });
}
export function getRoleTenantList(roleId) {
    return request({
        path: `/system/role/tenantList/${roleId}`,
        method: 'GET'
    });
}
export function updateRoleTenantScope(payload) {
    return request({
        path: '/system/role/tenantScope',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function listAllocatedRoleUsers(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/role/allocatedList${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function listUnallocatedRoleUsers(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/role/unallocatedList${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function cancelRoleUser(roleId, userId) {
    return request({
        path: '/system/role/cancelAuthUser',
        method: 'PUT',
        body: JSON.stringify({ roleId, userId })
    });
}
export function cancelAllRoleUsers(roleId, userIds) {
    const params = new URLSearchParams();
    params.set('roleId', String(roleId));
    params.set('userIds', userIds.join(','));
    return request({
        path: `/system/role/cancelAuthUserAll?${params.toString()}`,
        method: 'PUT'
    });
}
export function selectAllRoleUsers(roleId, userIds) {
    const params = new URLSearchParams();
    params.set('roleId', String(roleId));
    params.set('userIds', userIds.join(','));
    return request({
        path: `/system/role/selectAuthUserAll?${params.toString()}`,
        method: 'PUT'
    });
}
export function getRoleDataScopes(roleId) {
    return request({ path: `/system/role/dataScope/${roleId}`, method: 'GET', showError: false });
}
export function getDataScopeMetadata(roleId) {
    return request({ path: `/system/role/dataScope/metadata?roleId=${encodeURIComponent(roleId)}`, method: 'GET', showError: false });
}
