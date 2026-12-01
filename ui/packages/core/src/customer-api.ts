import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取客户名称与编码选项，选项值为客户编码。 */
export function listCustomerLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/customer/labelValueOptions', pageNum)
}

export interface CustomerRow {
    id?: number
    customerCode: string | null
    customerName: string | null
    customerGrade?: string | null
    customerWeight?: number | string | null
    contactPhone?: string | null
    address?: string | null
    status: string
    createBy?: string | null
    createTime?: string | null
    updateBy?: string | null
    updateTime?: string | null
    remark?: string | null
}

export function createEmptyCustomer(): CustomerRow {
    return {
        customerCode: "",
        customerName: "",
        customerGrade: "",
        customerWeight: 1,
        contactPhone: "",
        address: "",
        status: "0",
        createBy: "",
        createTime: null,
        updateBy: "",
        updateTime: null,
        remark: ""
    }
}

export function listCustomers(query: Record<string, unknown>) {
    return queryRequest<{ rows: CustomerRow[]; total: number }>(`/basic-data/customer/list`, query, {showError: false})
}

export function getCustomer(id: number) {
    return request<{ data: CustomerRow | null }>({path: `/basic-data/customer/getInfo/${id}`, showError: false})
}

export function saveCustomer(row: CustomerRow) {
    return request({
        path: `/basic-data/customer/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteCustomer(id: number) {
    return request({path: `/basic-data/customer/remove/${id}`, method: 'DELETE', showError: false})
}

export function createCustomer(row: CustomerRow) {
    return saveCustomer({...row, id: undefined})
}

export function updateCustomer(row: CustomerRow) {
    return saveCustomer(row)
}
