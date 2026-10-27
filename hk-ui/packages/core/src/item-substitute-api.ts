import {request} from './request'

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
    enabledFlag: '是' | '否'
    subExtraCost?: number | string | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemSubstituteQuery {
    [key: string]: string | number | undefined

    pageNum: number
    pageSize: number
    primaryItemCode: string
    substituteItemCode: string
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
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listItemSubstitutes(query: ItemSubstituteQuery) {
    const queryString = buildQuery(query)
    return request<ItemSubstituteListResponse>({
        path: `/basic-data/itemSubstitute/list${queryString ? `?${queryString}` : ''}`
    })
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
