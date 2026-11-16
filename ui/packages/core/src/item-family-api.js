import { queryRequest, request } from './request';
import { getCommonApiOptions } from './common-option-api';
/** 分页获取物料组名称选项，沿用后端字符串形式的物料组标识。 */
export function listItemFamilyLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions('/basic-data/itemFamily/labelValueOptions', pageNum);
}
export function listItemFamilies(query) {
    return queryRequest(`/basic-data/itemFamily/list`, query);
}
export function getItemFamily(id) {
    return request({ path: `/basic-data/itemFamily/getInfo/${id}` });
}
export function listItemFamilyOptions() {
    return request({ path: '/basic-data/itemFamily/options' });
}
export function createItemFamily(payload) {
    return request({ path: '/basic-data/itemFamily/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateItemFamily(payload) {
    return request({ path: '/basic-data/itemFamily/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteItemFamily(id) {
    return request({ path: `/basic-data/itemFamily/remove/${id}`, method: 'DELETE' });
}
