import {request} from './request'

export interface PoolConsumableRow {
    id?: number
    poolId: number | null
    poolCode: string
    poolName: string
    outputItemId: number | null
    outputItemCode: string
    outputItemName: string
    consumableItemId: number | null
    consumableItemCode: string
    consumableItemName: string
    consumptionBaseType: string
    consumptionRate: number | string | null
    effectiveFrom: string | null
    effectiveTo: string | null
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyPoolConsumable(): PoolConsumableRow {
    return {
        poolId: null,
        poolCode: '',
        poolName: '',
        outputItemId: null,
        outputItemCode: '',
        outputItemName: '',
        consumableItemId: null,
        consumableItemCode: '',
        consumableItemName: '',
        consumptionBaseType: '',
        consumptionRate: null,
        effectiveFrom: null,
        effectiveTo: null,
        status: '0',
        remark: ''
    }
}

export function listPoolConsumables(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: PoolConsumableRow[]; total: number }>({
        path: `/basic-data/poolConsumable/list?${params.toString()}`, showError: false
    })
}

export function getPoolConsumable(id: number) {
    return request<{ data: PoolConsumableRow | null }>({path: `/basic-data/poolConsumable/getInfo/${id}`, showError: false})
}

export function savePoolConsumable(row: PoolConsumableRow) {
    return request({
        path: `/basic-data/poolConsumable/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deletePoolConsumable(id: number) {
    return request({path: `/basic-data/poolConsumable/remove/${id}`, method: 'DELETE', showError: false})
}

