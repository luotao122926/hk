import {request} from './request'

export interface ItemSpecificationRow {
    id?: number
    itemId?: number
    itemCode: string
    itemName: string
    specification: string
    specificationData: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemSpecificationQuery {
    pageNum: number
    pageSize: number
    itemCode: string
    itemName: string
    specification: string
    status: string
}

interface ItemSpecificationListResponse {
    code: number
    msg: string
    rows: ItemSpecificationRow[]
    total: number
}

interface ItemSpecificationDetailResponse {
    code: number
    msg: string
    data: ItemSpecificationRow
}

function buildQuery(query: ItemSpecificationQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listItemSpecifications(query: ItemSpecificationQuery) {
    const queryString = buildQuery(query)
    return request<ItemSpecificationListResponse>({
        path: `/basic-data/itemSpecification/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getItemSpecification(id: string | number) {
    return request<ItemSpecificationDetailResponse>({path: `/basic-data/itemSpecification/getInfo/${id}`})
}

export function createItemSpecification(payload: ItemSpecificationRow) {
    return request<void>({path: '/basic-data/itemSpecification/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItemSpecification(payload: ItemSpecificationRow) {
    return request<void>({path: '/basic-data/itemSpecification/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItemSpecification(id: string | number) {
    return request<void>({path: `/basic-data/itemSpecification/remove/${id}`, method: 'DELETE'})
}
