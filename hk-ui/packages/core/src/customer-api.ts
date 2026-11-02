import {request} from './request'

export interface CustomerRow {
    id?: number
    customerCode: string | null
    customerName: string | null
    customerGrade?: string | null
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
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: CustomerRow[]; total: number }>({
        path: `/basic-data/customer/list?${params.toString()}`, showError: false
    })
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
