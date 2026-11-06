import { queryRequest, request } from './request';
export function listItemSpecifications(query) {
    return queryRequest(`/basic-data/itemSpecification/list`, query);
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
