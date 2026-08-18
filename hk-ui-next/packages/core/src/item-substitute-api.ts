import {request} from './request'

export interface ItemSubstituteRow {
    id?: number
    itemId?: number
    itemCode: string
    itemName: string
    substituteItemId?: number
    substituteItemCode: string
    substituteItemName: string
    effectiveTime: string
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
    itemCode: string
    itemName: string
    substituteItemCode: string
    substituteItemName: string
    status: string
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

function buildQuery(query: ItemSubstituteQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) params.set(key, String(value))
    })
    return params.toString()
}

export function listItemSubstitutes(query: ItemSubstituteQuery) {
    const queryString = buildQuery(query)
    return request<ItemSubstituteListResponse>({
        path: `/item/itemSubstitute/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getItemSubstitute(id: string | number) {
    return request<ItemSubstituteDetailResponse>({path: `/item/itemSubstitute/${id}`})
}

export function createItemSubstitute(payload: ItemSubstituteRow) {
    return request<void>({path: '/item/itemSubstitute', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItemSubstitute(payload: ItemSubstituteRow) {
    return request<void>({path: '/item/itemSubstitute', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItemSubstitute(id: string | number) {
    return request<void>({path: `/item/itemSubstitute/${id}`, method: 'DELETE'})
}
