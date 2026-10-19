import {request} from './request'

export interface ProductGroupSpecificationRow {
    id?: number
    productGroupId?: number
    productGroupCode: string
    productGroupName: string
    specification: string
    specificationData: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ProductGroupSpecificationQuery {
    pageNum: number
    pageSize: number
    productGroupCode: string
    productGroupName: string
    specification: string
    status: string
}

interface ProductGroupSpecificationListResponse {
    code: number
    msg: string
    rows: ProductGroupSpecificationRow[]
    total: number
}

interface ProductGroupSpecificationDetailResponse {
    code: number
    msg: string
    data: ProductGroupSpecificationRow
}

function buildQuery(query: ProductGroupSpecificationQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listProductGroupSpecifications(query: ProductGroupSpecificationQuery) {
    const queryString = buildQuery(query)
    return request<ProductGroupSpecificationListResponse>({
        path: `/basic-data/productGroupSpecification/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getProductGroupSpecification(id: string | number) {
    return request<ProductGroupSpecificationDetailResponse>({path: `/basic-data/productGroupSpecification/getInfo/${id}`})
}

export function createProductGroupSpecification(payload: ProductGroupSpecificationRow) {
    return request<void>({
        path: '/basic-data/productGroupSpecification/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateProductGroupSpecification(payload: ProductGroupSpecificationRow) {
    return request<void>({
        path: '/basic-data/productGroupSpecification/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteProductGroupSpecification(id: string | number) {
    return request<void>({path: `/basic-data/productGroupSpecification/remove/${id}`, method: 'DELETE'})
}
