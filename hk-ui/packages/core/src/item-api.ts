import {request} from './request'

export type MaterialCategory = 'FINISHED' | 'SEMI_FINISHED' | 'RAW_MATERIAL'
export type BinaryFlag = '0' | '1'

export interface ItemRow {
    id?: number
    materialCode: string
    materialName: string
    productGroupId?: number
    productGroupCode: string
    productGroupName: string
    manufacturingEnabled: BinaryFlag
    purchasingEnabled: BinaryFlag
    materialCategory: MaterialCategory
    unit: string
    grade: number
    packagingType: string
    manufacturingCycle: number
    purchasingCycle: number
    keyMaterial: BinaryFlag
    customSpecEnabled: BinaryFlag
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemQuery {
    pageNum: number
    pageSize: number
    materialCode: string
    materialName: string
    productGroupName: string
    materialCategory: string
    keyMaterial: string
    status: string
}

interface ItemListResponse {
    code: number
    msg: string
    rows: ItemRow[]
    total: number
}

interface ItemDetailResponse {
    code: number
    msg: string
    data: ItemRow
}

interface ItemOptionsResponse {
    code: number
    msg: string
    data: ItemRow[]
}

function buildItemQuery(query: ItemQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listItems(query: ItemQuery) {
    const queryString = buildItemQuery(query)
    return request<ItemListResponse>({
        path: `/basic-data/item/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getItem(id: string | number) {
    return request<ItemDetailResponse>({path: `/basic-data/item/getInfo/${id}`})
}

export function listItemOptions() {
    return request<ItemOptionsResponse>({path: '/basic-data/item/options'})
}

export function createItem(payload: ItemRow) {
    return request<void>({path: '/basic-data/item/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItem(payload: ItemRow) {
    return request<void>({path: '/basic-data/item/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItem(id: string | number) {
    return request<void>({path: `/basic-data/item/remove/${id}`, method: 'DELETE'})
}
