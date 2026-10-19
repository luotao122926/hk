import { request } from './request';
function buildItemQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listItems(query) {
    const queryString = buildItemQuery(query);
    return request({
        path: `/basic-data/item/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getItem(id) {
    return request({ path: `/basic-data/item/getInfo/${id}` });
}
export function listItemOptions() {
    return request({ path: '/basic-data/item/options' });
}
export function createItem(payload) {
    return request({ path: '/basic-data/item/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateItem(payload) {
    return request({ path: '/basic-data/item/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteItem(id) {
    return request({ path: `/basic-data/item/remove/${id}`, method: 'DELETE' });
}
