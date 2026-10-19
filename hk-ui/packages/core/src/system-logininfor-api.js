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
export function listLogininfors(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/logininfor/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function deleteLogininfor(infoId) {
    return request({
        path: `/system/logininfor/remove/${infoId}`,
        method: 'DELETE'
    });
}
export function unlockLogininfor(userName) {
    return request({
        path: `/system/logininfor/unlock/${encodeURIComponent(userName)}`,
        method: 'GET'
    });
}
export function cleanLogininfors() {
    return request({
        path: '/system/logininfor/clean',
        method: 'DELETE'
    });
}
