import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取产品组名称选项，沿用后端字符串形式的产品组标识。 */
export function listProductFamilyLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/productFamily/labelValueOptions', pageNum)
}

export interface ProductFamilyRow {
    id?: number
    productFamilyCode: string
    productFamilyName: string
    aggLevel: number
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

export function listProductFamilies(query: ProductFamilyQuery) {
    return queryRequest<ProductFamilyListResponse>(`/basic-data/productFamily/list`, query)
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
