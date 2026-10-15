import { request } from './request';
function buildQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listTools(query) {
    const queryString = buildQuery(query);
    return request({ path: `/basic-data/tool/list${queryString ? `?${queryString}` : ''}` });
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
