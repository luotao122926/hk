import { queryRequest, request } from './request';
import { getAllCommonApiOptions } from './common-option-api';
export async function listDictDataOptions(dictType) {
    const query = encodeURIComponent(dictType);
    const response = await request({
        path: `/system/dict/data/options/${query}`,
        method: 'GET'
    });
    return response.data || [];
}
export function listDictTypes(query) {
    return queryRequest(`/system/dict/type/list`, query);
}
export function getDictType(dictId) {
    return request({
        path: `/system/dict/type/getInfo/${dictId}`,
        method: 'GET'
    });
}
export function createDictType(payload) {
    return request({
        path: '/system/dict/type/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateDictType(payload) {
    return request({
        path: '/system/dict/type/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteDictType(dictId) {
    return request({
        path: `/system/dict/type/remove/${dictId}`,
        method: 'DELETE'
    });
}
export function refreshDictCache() {
    return request({
        path: '/system/dict/type/refreshCache',
        method: 'DELETE'
    });
}
export async function listDictTypeOptions() {
    const options = await getAllCommonApiOptions('/system/dict/type/options', {}, true);
    return {
        data: options.map(option => ({
            id: option.value,
            dictName: option.dictName || option.label,
            dictType: option.dictType || ''
        }))
    };
}
export function listDictData(query) {
    return queryRequest(`/system/dict/data/list`, query);
}
export function getDictData(dictCode) {
    return request({
        path: `/system/dict/data/getInfo/${dictCode}`,
        method: 'GET'
    });
}
export function createDictData(payload) {
    return request({
        path: '/system/dict/data/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateDictData(payload) {
    return request({
        path: '/system/dict/data/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteDictData(dictCode) {
    return request({
        path: `/system/dict/data/remove/${dictCode}`,
        method: 'DELETE'
    });
}
