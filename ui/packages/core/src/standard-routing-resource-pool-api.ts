import {queryRequest, request} from './request'

export interface StandardRoutingResourcePoolRow {
    id?: number
    standardRoutingId: string | number | null
    standardRoutingCode: string
    standardRoutingName: string
    poolId?: string | number | null
    poolCode: string
    poolName: string
    priorityFlag: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyStandardRoutingResourcePool(): StandardRoutingResourcePoolRow {
    return {standardRoutingId: null, standardRoutingCode: '', standardRoutingName: '', poolId: null, poolCode: '', poolName: '', priorityFlag: 'MAIN', status: '0', remark: ''}
}

export function listStandardRoutingResourcePools(query: Record<string, unknown>) {
    return queryRequest<{rows: StandardRoutingResourcePoolRow[]; total: number}>('/basic-data/standardRoutingResourcePool/list', query, {showError: false})
}

export function getStandardRoutingResourcePool(id: number) {
    return request<{data: StandardRoutingResourcePoolRow | null}>({path: `/basic-data/standardRoutingResourcePool/getInfo/${id}`, showError: false})
}

export function saveStandardRoutingResourcePool(row: StandardRoutingResourcePoolRow) {
    return request({path: `/basic-data/standardRoutingResourcePool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteStandardRoutingResourcePool(id: number) {
    return request({path: `/basic-data/standardRoutingResourcePool/remove/${id}`, method: 'DELETE', showError: false})
}
