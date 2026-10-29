import {request} from './request'

export interface ResourcePoolRow {
    id?: number
    poolCode: string
    poolName: string
    poolType?: string | null
    planLocationId?: number
    planLocationCode?: string | null
    planLocationName?: string
    criticalResourceFlag: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyResourcePool(): ResourcePoolRow {
    return {
        poolCode: '',
        poolName: '',
        poolType: null,
        planLocationCode: '',
        criticalResourceFlag: '否',
        status: '0',
        remark: ''
    }
}

export function listResourcePools(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: ResourcePoolRow[]; total: number }>({
        path: `/basic-data/resourcePool/list?${params.toString()}`, showError: false
    })
}

export function getResourcePool(id: number) {
    return request<{ data: ResourcePoolRow | null }>({
        path: `/basic-data/resourcePool/getInfo/${id}`, showError: false
    })
}

export function saveResourcePool(row: ResourcePoolRow) {
    return request({
        path: `/basic-data/resourcePool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteResourcePool(id: number) {
    return request({path: `/basic-data/resourcePool/remove/${id}`, method: 'DELETE', showError: false})
}
