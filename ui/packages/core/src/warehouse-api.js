import { queryRequest, request } from './request';
import { getCommonApiOptions } from './common-option-api';
/** 分页获取仓库名称与编码选项，选项值为仓库编码。 */
export function listWarehouseLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions('/basic-data/warehouse/labelValueOptions', pageNum);
}
export function listWarehouses(query) {
    return queryRequest(`/basic-data/warehouse/list`, query);
}
export function getWarehouse(id) {
    return request({ path: `/basic-data/warehouse/getInfo/${id}` });
}
export function createWarehouse(payload) {
    return request({ path: '/basic-data/warehouse/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateWarehouse(payload) {
    return request({ path: '/basic-data/warehouse/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteWarehouse(id) {
    return request({ path: `/basic-data/warehouse/remove/${id}`, method: 'DELETE' });
}
