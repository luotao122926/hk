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
export function listConfigs(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/config/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
