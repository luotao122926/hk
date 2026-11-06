import { queryRequest, request } from './request';
export function listProductGroupSpecifications(query) {
    return queryRequest(`/basic-data/productGroupSpecification/list`, query);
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
