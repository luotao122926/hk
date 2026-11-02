import { request } from './request';
import { getAllCommonApiOptions } from './common-option-api';
export async function listDictDataOptions(dictType) {
    const query = encodeURIComponent(dictType);
    const response = await request({
        path: `/system/dict/data/options/${query}`,
        method: 'GET'
    });
    return response.data || [];
}
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listDictTypes(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/dict/type/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
            dictId: option.value,
            dictName: option.dictName || option.label,
            dictType: option.dictType || ''
        }))
    };
}
export function listDictData(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/dict/data/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
