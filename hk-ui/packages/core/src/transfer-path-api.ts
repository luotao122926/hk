import {request} from './request'

export interface TransferPathRow {
    id?: number
    fromPlanLocationId: number | null
    fromPlanLocation: string
    fromPlanLocationName: string
    toPlanLocationId: number | null
    toPlanLocation: string
    toPlanLocationName: string
    itemId: number | null
    itemCode: string
    itemName: string
    transitTimeDays: number | string | null
    unitTransferCost: number | string | null
    minTransferQty: number | string | null
    maxTransferQty: number | string | null
    effectiveFrom: string | null
    effectiveTo: string | null
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyTransferPath(): TransferPathRow {
    return {
        fromPlanLocationId: null,
        fromPlanLocation: '',
        fromPlanLocationName: '',
        toPlanLocationId: null,
        toPlanLocation: '',
        toPlanLocationName: '',
        itemId: null,
        itemCode: '',
        itemName: '',
        transitTimeDays: null,
        unitTransferCost: null,
        minTransferQty: null,
        maxTransferQty: null,
        effectiveFrom: null,
        effectiveTo: null,
        status: '0',
        remark: ''
    }
}

export function listTransferPaths(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: TransferPathRow[]; total: number }>({
        path: `/basic-data/transferPath/list?${params.toString()}`, showError: false
    })
}

export function getTransferPath(id: number) {
    return request<{ data: TransferPathRow | null }>({path: `/basic-data/transferPath/getInfo/${id}`, showError: false})
}

export function saveTransferPath(row: TransferPathRow) {
    return request({
        path: `/basic-data/transferPath/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteTransferPath(id: number) {
    return request({path: `/basic-data/transferPath/remove/${id}`, method: 'DELETE', showError: false})
}

