import {queryRequest, request} from './request'

export interface ItemSubstituteRow {
    id?: number
    primaryItemCode: string
    primaryItemName?: string
    substituteItemCode: string
    substituteItemName?: string
    altPriority: number
    drawQty: number | string
    dmdUsageRule?: string
    effectiveFrom?: string
    effectiveTo?: string
    subExtraCost?: number | string | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemSubstituteQuery {
    pageNum: number
    pageSize: number
    primaryItemCode: string
    substituteItemCode: string
    status: string

    [key: string]: string | number | undefined
}

interface ItemSubstituteListResponse {
    code: number
    msg: string
    rows: ItemSubstituteRow[]
    total: number
}

interface ItemSubstituteDetailResponse {
    code: number
    msg: string
    data: ItemSubstituteRow
}

export function listItemSubstitutes(query: ItemSubstituteQuery) {
    return queryRequest<ItemSubstituteListResponse>(`/basic-data/itemSubstitute/list`, query)
}

export function getItemSubstitute(id: string | number) {
    return request<ItemSubstituteDetailResponse>({path: `/basic-data/itemSubstitute/getInfo/${id}`})
}

export function createItemSubstitute(payload: ItemSubstituteRow) {
    return request<void>({path: '/basic-data/itemSubstitute/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItemSubstitute(payload: ItemSubstituteRow) {
    return request<void>({path: '/basic-data/itemSubstitute/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItemSubstitute(id: string | number) {
    return request<void>({path: `/basic-data/itemSubstitute/remove/${id}`, method: 'DELETE'})
}
