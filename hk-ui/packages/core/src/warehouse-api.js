import { request } from './request';
function buildWarehouseQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listWarehouses(query) {
    const queryString = buildWarehouseQuery(query);
    return request({
        path: `/basic-data/warehouse/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getWarehouse(id) {
    return request({ path: `/basic-data/warehouse/getInfo/${id}` });
}
export function createWarehouse(payload) {
    return request({ path: '/basic-data/warehouse/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateWarehouse(payload) {
    return request({ path: '/basic-data/warehouse/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteWarehouse(id) {
    return request({ path: `/basic-data/warehouse/remove/${id}`, method: 'DELETE' });
}
