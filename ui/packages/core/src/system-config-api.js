import { queryRequest, request } from './request';
export function listConfigs(query) {
    return queryRequest(`/system/config/list`, query);
}
export function getConfig(configId) {
    return request({
        path: `/system/config/getInfo/${configId}`,
        method: 'GET'
    });
}
export function createConfig(payload) {
    return request({
        path: '/system/config/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateConfig(payload) {
    return request({
        path: '/system/config/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteConfig(configId) {
    return request({
        path: `/system/config/remove/${configId}`,
        method: 'DELETE'
    });
}
export function refreshConfigCache() {
    return request({
        path: '/system/config/refreshCache',
        method: 'DELETE'
    });
}
