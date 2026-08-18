import {request} from './request'

export interface ProductGroupRow {
    id?: number
    productGroupCode: string
    productGroupName: string
    customSpecEnabled: '0' | '1'
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ProductGroupQuery {
    pageNum: number
    pageSize: number
    productGroupCode: string
    productGroupName: string
    customSpecEnabled: string
    status: string
}

interface ProductGroupListResponse {
    code: number
    msg: string
    rows: ProductGroupRow[]
    total: number
}

interface ProductGroupDetailResponse {
    code: number
    msg: string
    data: ProductGroupRow
}

interface ProductGroupOptionsResponse {
    code: number
    msg: string
    data: ProductGroupRow[]
}

function buildProductGroupQuery(query: ProductGroupQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) params.set(key, String(value))
    })
    return params.toString()
}

export function listProductGroups(query: ProductGroupQuery) {
    const queryString = buildProductGroupQuery(query)
    return request<ProductGroupListResponse>({
        path: `/item/productGroup/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getProductGroup(id: string | number) {
    return request<ProductGroupDetailResponse>({path: `/item/productGroup/${id}`})
}

export function listProductGroupOptions() {
    return request<ProductGroupOptionsResponse>({path: '/item/productGroup/options'})
}

export function createProductGroup(payload: ProductGroupRow) {
    return request<void>({path: '/item/productGroup', method: 'POST', body: JSON.stringify(payload)})
}

export function updateProductGroup(payload: ProductGroupRow) {
    return request<void>({path: '/item/productGroup', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteProductGroup(id: string | number) {
    return request<void>({path: `/item/productGroup/${id}`, method: 'DELETE'})
}
