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
export function listIntegrationApis(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/integration/integration/api/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getIntegrationApi(id) {
    return request({
        path: `/integration/integration/api/getInfo/${id}`,
        method: 'GET'
    });
}
export function createIntegrationApi(payload) {
    return request({
        path: '/integration/integration/api/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateIntegrationApi(payload) {
    return request({
        path: '/integration/integration/api/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteIntegrationApi(id) {
    return request({
        path: `/integration/integration/api/remove/${id}`,
        method: 'DELETE'
    });
}
