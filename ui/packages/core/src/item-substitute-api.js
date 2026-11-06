import { queryRequest, request } from './request';
export function listItemSubstitutes(query) {
    return queryRequest(`/basic-data/itemSubstitute/list`, query);
}
export function getItemSubstitute(id) {
    return request({ path: `/basic-data/itemSubstitute/getInfo/${id}` });
}
export function createItemSubstitute(payload) {
    return request({ path: '/basic-data/itemSubstitute/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateItemSubstitute(payload) {
    return request({ path: '/basic-data/itemSubstitute/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteItemSubstitute(id) {
    return request({ path: `/basic-data/itemSubstitute/remove/${id}`, method: 'DELETE' });
}
