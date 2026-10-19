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
export function listProductGroupSpecifications(query) {
    const queryString = buildQuery(query);
    return request({
        path: `/basic-data/productGroupSpecification/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getProductGroupSpecification(id) {
    return request({ path: `/basic-data/productGroupSpecification/getInfo/${id}` });
}
export function createProductGroupSpecification(payload) {
    return request({
        path: '/basic-data/productGroupSpecification/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateProductGroupSpecification(payload) {
    return request({
        path: '/basic-data/productGroupSpecification/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteProductGroupSpecification(id) {
    return request({ path: `/basic-data/productGroupSpecification/remove/${id}`, method: 'DELETE' });
}
