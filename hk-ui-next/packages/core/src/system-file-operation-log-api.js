import { request } from './request';
function queryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listFileOperationLogs(query) {
    const search = queryString(query);
    return request({
        path: `/system/fileOperationLog/list${search ? `?${search}` : ''}`,
        method: 'GET'
    });
}
