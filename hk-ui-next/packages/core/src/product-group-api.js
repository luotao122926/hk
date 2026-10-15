import { request } from './request';
function buildProductGroupQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listProductGroups(query) {
    const queryString = buildProductGroupQuery(query);
    return request({
        path: `/basic-data/productGroup/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getProductGroup(id) {
    return request({ path: `/basic-data/productGroup/getInfo/${id}` });
}
export function listProductGroupOptions() {
    return request({ path: '/basic-data/productGroup/options' });
}
export function createProductGroup(payload) {
    return request({ path: '/basic-data/productGroup/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateProductGroup(payload) {
    return request({ path: '/basic-data/productGroup/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteProductGroup(id) {
    return request({ path: `/basic-data/productGroup/remove/${id}`, method: 'DELETE' });
}
