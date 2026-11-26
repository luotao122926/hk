import {queryRequest, request} from './request'

export interface OutsourcingCapacityRow {
    id?: string | number
    supplierId: string | number | null
    supplierCode: string
    supplierName: string
    supplierOrgId?: string | number | null
    supplierOrgCode: string
    supplierOrgName: string
    capacityType: string
    capacityValue: string | number | null
    unit: string | null
    leadTimeDays: number | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface CapacitySupplierSnapshot {
    id: string | number
    supplierCode: string
    supplierName: string
    orgId?: string | number | null
    orgCode?: string | null
    orgName?: string | null
}

export function createEmptyOutsourcingCapacity(): OutsourcingCapacityRow {
    return {supplierId: null, supplierCode: '', supplierName: '', supplierOrgId: null, supplierOrgCode: '', supplierOrgName: '',
        capacityType: 'FINITE', capacityValue: 0, unit: 'PIECE', leadTimeDays: 3, status: '0', remark: ''}
}

export function listOutsourcingCapacities(query: Record<string, unknown>) {
    return queryRequest<{rows: OutsourcingCapacityRow[]; total: number}>('/mps/outsourcingCapacity/list', query, {showError: false})
}

export function getOutsourcingCapacity(id: string | number) {
    return request<{data: OutsourcingCapacityRow | null}>({path: `/mps/outsourcingCapacity/getInfo/${id}`, showError: false})
}

export function saveOutsourcingCapacity(row: OutsourcingCapacityRow) {
    return request({path: `/mps/outsourcingCapacity/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteOutsourcingCapacity(id: string | number) {
    return request({path: `/mps/outsourcingCapacity/remove/${id}`, method: 'DELETE', showError: false})
}

export function getCapacitySupplierSnapshot(id: string | number) {
    return request<{data: CapacitySupplierSnapshot[]}>({path: '/basic-data/supplier/snapshots', method: 'POST',
        body: JSON.stringify({ids: [id]}), showError: false})
}
