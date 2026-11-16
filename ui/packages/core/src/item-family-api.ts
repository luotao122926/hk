import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取物料组名称选项，沿用后端字符串形式的物料组标识。 */
export function listItemFamilyLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/itemFamily/labelValueOptions', pageNum)
}

export interface ItemFamilyRow {
    id?: number
    itemFamilyCode: string
    itemFamilyName: string
    aggLevel: number
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemFamilyQuery {
    pageNum: number
    pageSize: number
    itemFamilyCode: string
    itemFamilyName: string
    aggLevel: number | ''
    status: string
}

interface ItemFamilyListResponse {
    code: number
    msg: string
    rows: ItemFamilyRow[]
    total: number
}

interface ItemFamilyDetailResponse {
    code: number
    msg: string
    data: ItemFamilyRow
}

interface ItemFamilyOptionsResponse {
    code: number
    msg: string
    data: ItemFamilyRow[]
}

export function listItemFamilies(query: ItemFamilyQuery) {
    return queryRequest<ItemFamilyListResponse>(`/basic-data/itemFamily/list`, query)
}

export function getItemFamily(id: string | number) {
    return request<ItemFamilyDetailResponse>({path: `/basic-data/itemFamily/getInfo/${id}`})
}

export function listItemFamilyOptions() {
    return request<ItemFamilyOptionsResponse>({path: '/basic-data/itemFamily/options'})
}

export function createItemFamily(payload: ItemFamilyRow) {
    return request<void>({path: '/basic-data/itemFamily/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItemFamily(payload: ItemFamilyRow) {
    return request<void>({path: '/basic-data/itemFamily/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItemFamily(id: string | number) {
    return request<void>({path: `/basic-data/itemFamily/remove/${id}`, method: 'DELETE'})
}
