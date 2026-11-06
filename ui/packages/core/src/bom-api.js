import { queryRequest, request } from './request';
export function listBoms(query) {
    return queryRequest(`/basic-data/bom/list`, query);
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
