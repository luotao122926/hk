import { request } from './request';
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            const text = String(value);
            params.set(key, /Time(?:Start|End)?$/.test(key) ? text.replace('T', ' ') : text);
        }
    });
    return params.toString();
}
export function listLoginInfos(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/loginInfo/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function deleteLoginInfo(infoId) {
    return request({
        path: `/system/loginInfo/remove/${infoId}`,
        method: 'DELETE'
    });
}
export function unlockLoginInfo(userName) {
    return request({
        path: `/system/loginInfo/unlock/${encodeURIComponent(userName)}`,
        method: 'GET'
    });
}
export function cleanLoginInfos() {
    return request({
        path: '/system/loginInfo/clean',
        method: 'DELETE'
    });
}
