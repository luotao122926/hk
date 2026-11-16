import {queryRequest, request} from './request'

export interface RoutingResourcePoolRow {
    id?: number
    routingId: string | number | null
    routingCode: string
    routingName: string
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

export function createEmptyRoutingResourcePool(): RoutingResourcePoolRow {
    return {routingId: null, routingCode: '', routingName: '', poolId: null, poolCode: '', poolName: '', priorityFlag: 'MAIN', status: '0', remark: ''}
}

export function listRoutingResourcePools(query: Record<string, unknown>) {
    return queryRequest<{rows: RoutingResourcePoolRow[]; total: number}>('/basic-data/routingResourcePool/list', query, {showError: false})
}

export function getRoutingResourcePool(id: number) {
    return request<{data: RoutingResourcePoolRow | null}>({path: `/basic-data/routingResourcePool/getInfo/${id}`, showError: false})
}

export function saveRoutingResourcePool(row: RoutingResourcePoolRow) {
    return request({path: `/basic-data/routingResourcePool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteRoutingResourcePool(id: number) {
    return request({path: `/basic-data/routingResourcePool/remove/${id}`, method: 'DELETE', showError: false})
}
