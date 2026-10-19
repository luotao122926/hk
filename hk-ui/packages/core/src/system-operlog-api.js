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
export function listOperlogs(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/operlog/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function deleteOperlog(operId) {
    return request({
        path: `/system/operlog/remove/${operId}`,
        method: 'DELETE'
    });
}
export function cleanOperlogs() {
    return request({
        path: '/system/operlog/clean',
        method: 'DELETE'
    });
}
