import {queryRequest, request} from './request'

export interface RoutingRow {
    id?: number
    routingCode: string
    routingName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyRouting(): RoutingRow {
    return {routingCode: '', routingName: '', status: '0', remark: ''}
}

export function listRoutings(query: Record<string, unknown>) {
    return queryRequest<{rows: RoutingRow[]; total: number}>('/basic-data/routing/list', query, {showError: false})
}

export function getRouting(id: number) {
    return request<{data: RoutingRow | null}>({path: `/basic-data/routing/getInfo/${id}`, showError: false})
}

export function saveRouting(row: RoutingRow) {
    return request({path: `/basic-data/routing/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteRouting(id: number) {
    return request({path: `/basic-data/routing/remove/${id}`, method: 'DELETE', showError: false})
}
