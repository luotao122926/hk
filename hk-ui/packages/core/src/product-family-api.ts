import {request} from './request'

export interface ProductFamilyRow {
    id?: number
    productFamilyCode: string
    productFamilyName: string
    aggLevel: number
    enabledFlag: '是' | '否'
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ProductFamilyQuery {
    pageNum: number
    pageSize: number
    productFamilyCode: string
    productFamilyName: string
    aggLevel: number | ''
    enabledFlag: string
    status: string
}

interface ProductFamilyListResponse {
    code: number
    msg: string
    rows: ProductFamilyRow[]
    total: number
}

interface ProductFamilyDetailResponse {
    code: number
    msg: string
    data: ProductFamilyRow
}

interface ProductFamilyOptionsResponse {
    code: number
    msg: string
    data: ProductFamilyRow[]
}

function buildProductFamilyQuery(query: ProductFamilyQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listProductFamilies(query: ProductFamilyQuery) {
    const queryString = buildProductFamilyQuery(query)
    return request<ProductFamilyListResponse>({
        path: `/basic-data/productFamily/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getProductFamily(id: string | number) {
    return request<ProductFamilyDetailResponse>({path: `/basic-data/productFamily/getInfo/${id}`})
}

export function listProductFamilyOptions() {
    return request<ProductFamilyOptionsResponse>({path: '/basic-data/productFamily/options'})
}

export function createProductFamily(payload: ProductFamilyRow) {
    return request<void>({path: '/basic-data/productFamily/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateProductFamily(payload: ProductFamilyRow) {
    return request<void>({path: '/basic-data/productFamily/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteProductFamily(id: string | number) {
    return request<void>({path: `/basic-data/productFamily/remove/${id}`, method: 'DELETE'})
}
