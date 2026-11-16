import { queryRequest, request } from './request';
/** 按关系条件获取完整仓库物料映射，空条件获取全部可访问关系。 */
export function getWarehouseItemMap(query = {}) {
    return request({
        path: '/basic-data/itemWarehouse/warehouseItemMap',
        method: 'POST', body: JSON.stringify(query)
    });
}
export function createEmptyItemWarehouse() {
    return { itemCode: '', warehouseCode: '', status: '0', remark: '' };
}
export function listItemWarehouses(query) {
    return queryRequest(`/basic-data/itemWarehouse/list`, query, { showError: false });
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
