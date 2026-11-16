import { queryRequest, request } from './request';
export function listItemGroupSpecifications(query) {
    return queryRequest(`/basic-data/itemGroupSpecification/list`, query);
}
export function getItemGroupSpecification(id) {
    return request({ path: `/basic-data/itemGroupSpecification/getInfo/${id}` });
}
export function createItemGroupSpecification(payload) {
    return request({
        path: '/basic-data/itemGroupSpecification/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateItemGroupSpecification(payload) {
    return request({
        path: '/basic-data/itemGroupSpecification/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteItemGroupSpecification(id) {
    return request({ path: `/basic-data/itemGroupSpecification/remove/${id}`, method: 'DELETE' });
}
