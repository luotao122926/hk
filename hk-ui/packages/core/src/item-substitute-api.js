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
export function listItemSubstitutes(query) {
    const queryString = buildQuery(query);
    return request({
        path: `/basic-data/itemSubstitute/list${queryString ? `?${queryString}` : ''}`
    });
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
