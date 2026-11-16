import { queryRequest, request } from './request';
export function listLoginInfos(query) {
    return queryRequest(`/system/loginInfo/list`, query);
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
