import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取供应商名称与编码选项，选项值为供应商编码。 */
export function listSupplierLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/supplier/labelValueOptions', pageNum)
}

export interface SupplierRow {
    id?: number
    supplierCode: string | null
    supplierName: string | null
    supplierGrade?: string | null
    supplierType?: string | null
    orgId?: number | null
    orgCode?: string | null
    orgName?: string | null
    status: string
    createBy?: string | null
    createTime?: string | null
    updateBy?: string | null
    updateTime?: string | null
    remark?: string | null
}

export function createEmptySupplier(): SupplierRow {
    return {
        supplierCode: "",
        supplierName: "",
        supplierGrade: "",
        supplierType: null,
        orgId: null,
        orgCode: null,
        orgName: null,
        status: "0",
        createBy: "",
        createTime: null,
        updateBy: "",
        updateTime: null,
        remark: ""
    }
}

export function listSuppliers(query: Record<string, unknown>) {
    return queryRequest<{ rows: SupplierRow[]; total: number }>(`/basic-data/supplier/list`, query, {showError: false})
}

export function getSupplier(id: number) {
    return request<{ data: SupplierRow | null }>({path: `/basic-data/supplier/getInfo/${id}`, showError: false})
}

export function saveSupplier(row: SupplierRow) {
    return request({
        path: `/basic-data/supplier/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteSupplier(id: number) {
    return request({path: `/basic-data/supplier/remove/${id}`, method: 'DELETE', showError: false})
}

export function createSupplier(row: SupplierRow) {
    return saveSupplier({...row, id: undefined})
}

export function updateSupplier(row: SupplierRow) {
    return saveSupplier(row)
}
