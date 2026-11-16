import {queryRequest, request} from './request'

export interface RoutingStepRow {
    id?: number
    routingStepCode: string
    seqNo: number | null
    routingId: string | number | null
    routingCode: string
    routingName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyRoutingStep(): RoutingStepRow {
    return {routingStepCode: '', seqNo: 1, routingId: null, routingCode: '', routingName: '', status: '0', remark: ''}
}

export function listRoutingSteps(query: Record<string, unknown>) {
    return queryRequest<{rows: RoutingStepRow[]; total: number}>('/basic-data/routingStep/list', query, {showError: false})
}

export function getRoutingStep(id: number) {
    return request<{data: RoutingStepRow | null}>({path: `/basic-data/routingStep/getInfo/${id}`, showError: false})
}

export function saveRoutingStep(row: RoutingStepRow) {
    return request({path: `/basic-data/routingStep/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteRoutingStep(id: number) {
    return request({path: `/basic-data/routingStep/remove/${id}`, method: 'DELETE', showError: false})
}
