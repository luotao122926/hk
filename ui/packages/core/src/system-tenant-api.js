import { queryRequest, request } from './request';
export function listTenants(query) {
    return queryRequest(`/system/tenant/list`, query);
}
export function listAccessibleTenants() {
    return request({
        path: '/system/tenant/accessible',
        method: 'GET'
    });
}
export function getTenant(tenantId) {
    return request({
        path: `/system/tenant/getInfo/${tenantId}`,
        method: 'GET'
    });
}
export function createTenant(payload) {
    return request({
        path: '/system/tenant/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateTenant(payload) {
    return request({
        path: '/system/tenant/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteTenant(tenantId) {
    return request({
        path: `/system/tenant/remove/${tenantId}`,
        method: 'DELETE'
    });
}
