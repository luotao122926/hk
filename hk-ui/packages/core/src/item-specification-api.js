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
export function listItemSpecifications(query) {
    const queryString = buildQuery(query);
    return request({
        path: `/basic-data/itemSpecification/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getItemSpecification(id) {
    return request({ path: `/basic-data/itemSpecification/getInfo/${id}` });
}
export function createItemSpecification(payload) {
    return request({ path: '/basic-data/itemSpecification/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateItemSpecification(payload) {
    return request({ path: '/basic-data/itemSpecification/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteItemSpecification(id) {
    return request({ path: `/basic-data/itemSpecification/remove/${id}`, method: 'DELETE' });
}
