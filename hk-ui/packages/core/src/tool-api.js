import { queryRequest, request } from './request';
export function listTools(query) {
    return queryRequest(`/basic-data/tool/list`, query);
}
export function getTool(id) {
    return request({ path: `/basic-data/tool/getInfo/${id}` });
}
export function createTool(payload) {
    return request({ path: '/basic-data/tool/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateTool(payload) {
    return request({ path: '/basic-data/tool/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteTool(id) {
    return request({ path: `/basic-data/tool/remove/${id}`, method: 'DELETE' });
}
