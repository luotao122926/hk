import {queryRequest, request} from './request'

export interface OutsourcingQuotaRow {
    id?: string | number
    companyCode: string
    companyName: string
    monthlyLimit: string | number | null
    unit: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyOutsourcingQuota(): OutsourcingQuotaRow {
    return {companyCode: '', companyName: '', monthlyLimit: 0, unit: 'PIECE', status: '0', remark: ''}
}

export function listOutsourcingQuotas(query: Record<string, unknown>) {
    return queryRequest<{rows: OutsourcingQuotaRow[]; total: number}>('/mps/outsourcingQuota/list', query, {showError: false})
}

export function getOutsourcingQuota(id: string | number) {
    return request<{data: OutsourcingQuotaRow | null}>({path: `/mps/outsourcingQuota/getInfo/${id}`, showError: false})
}

export function saveOutsourcingQuota(row: OutsourcingQuotaRow) {
    return request({path: `/mps/outsourcingQuota/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteOutsourcingQuota(id: string | number) {
    return request({path: `/mps/outsourcingQuota/remove/${id}`, method: 'DELETE', showError: false})
}
