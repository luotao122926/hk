import { queryRequest, request } from './request';
export function listOperlogs(query) {
    return queryRequest(`/system/operlog/list`, query);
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
