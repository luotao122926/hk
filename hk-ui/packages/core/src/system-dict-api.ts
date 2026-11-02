import {request} from './request'
import type {SystemAuditFields} from './system-api-model'
import {getAllCommonApiOptions, type LabelValue} from './common-option-api'

export interface DictTypeListQuery {
    pageNum?: number
    pageSize?: number
    dictName?: string
    dictType?: string
    status?: string
    beginTime?: string
    endTime?: string
}

export interface DictTypeRow extends SystemAuditFields {
    dictId?: number | string
    dictName: string
    dictType: string
    status?: string
    remark?: string
    createTime?: string
}

export interface DictTypeListResponse {
    total: number
    rows: DictTypeRow[]
}

export interface DictTypeFormResponse {
    data?: DictTypeRow
}

export interface DictDataListQuery {
    pageNum?: number
    pageSize?: number
    dictType?: string
    dictLabel?: string
    status?: string
}

export interface DictDataRow extends SystemAuditFields {
    dictCode?: number | string
    dictSort?: number
    dictLabel: string
    dictValue: string
    dictType?: string
    cssClass?: string
    listClass?: string
    isDefault?: string
    status?: string
    remark?: string
    createTime?: string
}

export interface DictDataListResponse {
    total: number
    rows: DictDataRow[]
}

export interface DictDataFormResponse {
    data?: DictDataRow
}

export async function listDictDataOptions(dictType: string) {
    const query = encodeURIComponent(dictType)
    const response = await request<{ data?: LabelValue<string>[] }>({
        path: `/system/dict/data/options/${query}`,
        method: 'GET'
    })
    return response.data || []
}

function toQueryString(query: object) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listDictTypes(query: DictTypeListQuery) {
    const queryString = toQueryString(query)
    return request<DictTypeListResponse>({
        path: `/system/dict/type/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getDictType(dictId: string | number) {
    return request<DictTypeFormResponse>({
        path: `/system/dict/type/getInfo/${dictId}`,
        method: 'GET'
    })
}

export function createDictType(payload: DictTypeRow) {
    return request<unknown>({
        path: '/system/dict/type/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateDictType(payload: DictTypeRow) {
    return request<unknown>({
        path: '/system/dict/type/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteDictType(dictId: string | number) {
    return request<unknown>({
        path: `/system/dict/type/remove/${dictId}`,
        method: 'DELETE'
    })
}

export function refreshDictCache() {
    return request<unknown>({
        path: '/system/dict/type/refreshCache',
        method: 'DELETE'
    })
}

interface DictTypeOption extends LabelValue {
    dictName?: string
    dictType?: string
}

export async function listDictTypeOptions() {
    const options = await getAllCommonApiOptions<string | number, DictTypeOption>(
        '/system/dict/type/options', {}, true
    )
    return {
        data: options.map(option => ({
            dictId: option.value,
            dictName: option.dictName || option.label,
            dictType: option.dictType || ''
        }))
    }
}

export function listDictData(query: DictDataListQuery) {
    const queryString = toQueryString(query)
    return request<DictDataListResponse>({
        path: `/system/dict/data/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getDictData(dictCode: string | number) {
    return request<DictDataFormResponse>({
        path: `/system/dict/data/getInfo/${dictCode}`,
        method: 'GET'
    })
}

export function createDictData(payload: DictDataRow) {
    return request<unknown>({
        path: '/system/dict/data/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateDictData(payload: DictDataRow) {
    return request<unknown>({
        path: '/system/dict/data/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteDictData(dictCode: string | number) {
    return request<unknown>({
        path: `/system/dict/data/remove/${dictCode}`,
        method: 'DELETE'
    })
}
