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
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listProductGroups(query: ProductGroupQuery) {
    const queryString = buildProductGroupQuery(query)
    return request<ProductGroupListResponse>({
        path: `/basic-data/productGroup/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getProductGroup(id: string | number) {
    return request<ProductGroupDetailResponse>({path: `/basic-data/productGroup/getInfo/${id}`})
}

export function listProductGroupOptions() {
    return request<ProductGroupOptionsResponse>({path: '/basic-data/productGroup/options'})
}

export function createProductGroup(payload: ProductGroupRow) {
    return request<void>({path: '/basic-data/productGroup/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateProductGroup(payload: ProductGroupRow) {
    return request<void>({path: '/basic-data/productGroup/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteProductGroup(id: string | number) {
    return request<void>({path: `/basic-data/productGroup/remove/${id}`, method: 'DELETE'})
}
