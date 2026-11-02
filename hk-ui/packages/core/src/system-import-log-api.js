import { request } from './request';
export function listImportLogs(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return request({
        path: `/system/importLog/list?${params.toString()}`,
        method: 'GET'
    });
}
