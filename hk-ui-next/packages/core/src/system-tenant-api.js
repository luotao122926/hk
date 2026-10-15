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
export function listTenants(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/tenant/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
