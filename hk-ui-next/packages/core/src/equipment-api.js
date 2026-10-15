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
export function listEquipments(query) {
    const queryString = buildQuery(query);
    return request({ path: `/basic-data/equipment/list${queryString ? `?${queryString}` : ''}` });
}
export function getEquipment(id) {
    return request({ path: `/basic-data/equipment/getInfo/${id}` });
}
export function createEquipment(payload) {
    return request({ path: '/basic-data/equipment/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateEquipment(payload) {
    return request({ path: '/basic-data/equipment/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteEquipment(id) {
    return request({ path: `/basic-data/equipment/remove/${id}`, method: 'DELETE' });
}
