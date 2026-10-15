import { request } from './request';
function buildProductionLineQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listProductionLines(query) {
    const queryString = buildProductionLineQuery(query);
    return request({
        path: `/basic-data/productionLine/list${queryString ? `?${queryString}` : ''}`
    });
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
