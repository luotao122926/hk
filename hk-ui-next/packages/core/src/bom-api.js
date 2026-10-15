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
export function listBoms(query) {
    const queryString = buildQuery(query);
    return request({ path: `/basic-data/bom/list${queryString ? `?${queryString}` : ''}` });
}
export function getBom(id) {
    return request({ path: `/basic-data/bom/getInfo/${id}` });
}
export function createBom(payload) {
    return request({ path: '/basic-data/bom/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateBom(payload) {
    return request({ path: '/basic-data/bom/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteBom(id) {
    return request({ path: `/basic-data/bom/remove/${id}`, method: 'DELETE' });
}
