import { request } from './request';
export function createEmptyItemWarehouse() {
    return { itemCode: '', warehouseCode: '', status: '0', remark: '' };
}
export function listItemWarehouses(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return request({
        path: `/basic-data/itemWarehouse/list?${params.toString()}`, showError: false
    });
}
export function getItemWarehouse(id) {
    return request({
        path: `/basic-data/itemWarehouse/getInfo/${id}`, showError: false
    });
}
export function saveItemWarehouse(row) {
    return request({
        path: `/basic-data/itemWarehouse/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    });
}
export function deleteItemWarehouse(id) {
    return request({ path: `/basic-data/itemWarehouse/remove/${id}`, method: 'DELETE', showError: false });
}
