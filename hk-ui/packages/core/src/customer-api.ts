import {request} from './request'

export interface CustomerRow {
    id?: number
    customerCode: string
    customerName: string
    customerLevel: string
    contactPhone: string
    address?: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface CustomerQuery {
    pageNum: number
    pageSize: number
    customerCode: string
    customerName: string
    customerLevel: string
    contactPhone: string
    status: string
}

interface CustomerListResponse {
    code: number
    msg: string
    rows: CustomerRow[]
    total: number
}

interface CustomerDetailResponse {
    code: number
    msg: string
    data: CustomerRow
}

function buildCustomerQuery(query: CustomerQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listCustomers(query: CustomerQuery) {
    const queryString = buildCustomerQuery(query)
    return request<CustomerListResponse>({
        path: `/basic-data/customer/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getCustomer(id: string | number) {
    return request<CustomerDetailResponse>({path: `/basic-data/customer/getInfo/${id}`})
}

export function createCustomer(payload: CustomerRow) {
    return request<void>({path: '/basic-data/customer/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateCustomer(payload: CustomerRow) {
    return request<void>({path: '/basic-data/customer/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteCustomer(id: string | number) {
    return request<void>({path: `/basic-data/customer/remove/${id}`, method: 'DELETE'})
}
