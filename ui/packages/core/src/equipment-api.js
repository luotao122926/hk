import { queryRequest, request } from './request';
import { getCommonApiOptions } from './common-option-api';
/** 分页获取设备名称与编码选项，选项值为设备编码。 */
export function listEquipmentLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions('/basic-data/equipment/labelValueOptions', pageNum);
}
export function listEquipments(query) {
    return queryRequest(`/basic-data/equipment/list`, query);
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
