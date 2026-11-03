import { queryRequest, request } from './request';
export function listProductionLines(query) {
    return queryRequest(`/basic-data/productionLine/list`, query);
}
export function getProductionLine(id) {
    return request({ path: `/basic-data/productionLine/getInfo/${id}` });
}
export function createProductionLine(payload) {
    return request({ path: '/basic-data/productionLine/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateProductionLine(payload) {
    return request({ path: '/basic-data/productionLine/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteProductionLine(id) {
    return request({ path: `/basic-data/productionLine/remove/${id}`, method: 'DELETE' });
}
