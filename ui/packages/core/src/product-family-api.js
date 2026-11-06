import { queryRequest, request } from './request';
import { getCommonApiOptions } from './common-option-api';
/** 分页获取产品组名称选项，沿用后端字符串形式的产品组标识。 */
export function listProductFamilyLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions('/basic-data/productFamily/labelValueOptions', pageNum);
}
export function listProductFamilies(query) {
    return queryRequest(`/basic-data/productFamily/list`, query);
}
export function getProductFamily(id) {
    return request({ path: `/basic-data/productFamily/getInfo/${id}` });
}
export function listProductFamilyOptions() {
    return request({ path: '/basic-data/productFamily/options' });
}
export function createProductFamily(payload) {
    return request({ path: '/basic-data/productFamily/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateProductFamily(payload) {
    return request({ path: '/basic-data/productFamily/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteProductFamily(id) {
    return request({ path: `/basic-data/productFamily/remove/${id}`, method: 'DELETE' });
}
