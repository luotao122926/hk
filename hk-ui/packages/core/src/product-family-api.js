import { request } from './request';
function buildProductFamilyQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listProductFamilies(query) {
    const queryString = buildProductFamilyQuery(query);
    return request({
        path: `/basic-data/productFamily/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getProductFamily(id) {
    return request({ path: `/basic-data/productFamily/getInfo/${id}` });
}
export function listProductFamilyOptions() {
    return request({ path: '/basic-data/productFamily/options' });
}
export function createProductFamily(payload) {
    return request({ path: '/basic-data/productFamily/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateProductFamily(payload) {
    return request({ path: '/basic-data/productFamily/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteProductFamily(id) {
    return request({ path: `/basic-data/productFamily/remove/${id}`, method: 'DELETE' });
}
