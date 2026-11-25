import {queryRequest, request} from './request'

export interface StandardRoutingRow {
    id?: number
    standardRoutingCode: string
    standardRoutingName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyStandardRouting(): StandardRoutingRow {
    return {standardRoutingCode: '', standardRoutingName: '', status: '0', remark: ''}
}

export function listStandardRoutings(query: Record<string, unknown>) {
    return queryRequest<{rows: StandardRoutingRow[]; total: number}>('/basic-data/standardRouting/list', query, {showError: false})
}

export function getStandardRouting(id: number) {
    return request<{data: StandardRoutingRow | null}>({path: `/basic-data/standardRouting/getInfo/${id}`, showError: false})
}

export function saveStandardRouting(row: StandardRoutingRow) {
    return request({path: `/basic-data/standardRouting/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteStandardRouting(id: number) {
    return request({path: `/basic-data/standardRouting/remove/${id}`, method: 'DELETE', showError: false})
}
