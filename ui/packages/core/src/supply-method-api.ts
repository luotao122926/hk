import {queryRequest, request} from './request'

export interface SupplyMethodRow {
    id?: number
    itemId: number | null
    itemCode: string
    itemName: string
    bomVersion: string
    standardRoutingId: string
    planLocationId: number | null
    planLocationCode: string
    planLocationName: string
    methodType: string
    sourceCode: string
    lotSizeMin: number | string | null
    lotSizeInc: number | string | null
    lotSizeMax: number | string | null
    fixedLeadTimeDays: number | null
    yieldRate: number | string | null
    effectiveFrom: string | null
    effectiveTo: string | null
    methodPriority: number | null
    defaultFlag: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptySupplyMethod(): SupplyMethodRow {
    return {
        itemId: null,
        itemCode: '',
        itemName: '',
        bomVersion: '',
        standardRoutingId: '',
        planLocationId: null,
        planLocationCode: '',
        planLocationName: '',
        methodType: 'MK',
        sourceCode: '',
        lotSizeMin: 0,
        lotSizeInc: 1,
        lotSizeMax: null,
        fixedLeadTimeDays: null,
        yieldRate: 1,
        effectiveFrom: null,
        effectiveTo: null,
        methodPriority: 0,
        defaultFlag: 'N',
        status: '0',
        remark: ''
    }
}

export function listSupplyMethods(query: Record<string, unknown>) {
    return queryRequest<{ rows: SupplyMethodRow[]; total: number }>(`/basic-data/supplyMethod/list`, query, {showError: false})
}

export function getSupplyMethod(id: number) {
    return request<{ data: SupplyMethodRow | null }>({path: `/basic-data/supplyMethod/getInfo/${id}`, showError: false})
}

export function saveSupplyMethod(row: SupplyMethodRow) {
    return request({
        path: `/basic-data/supplyMethod/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteSupplyMethod(id: number) {
    return request({path: `/basic-data/supplyMethod/remove/${id}`, method: 'DELETE', showError: false})
}


