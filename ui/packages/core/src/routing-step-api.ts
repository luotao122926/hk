import {queryRequest, request} from './request'

export interface RoutingStepRow {
    id?: string | number
    routingId: string | number | null
    routingCode: string
    routingName: string
    operationId: string | number | null
    operationCode: string
    operationName: string
    seqNo: number | null
    sandblastingNumber: number | null
    sandblastingTime: number | null
    dryTime: number | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyRoutingStep(): RoutingStepRow {
    return {routingId: null, routingCode: '', routingName: '', operationId: null, operationCode: '',
        operationName: '', seqNo: null, sandblastingNumber: null, sandblastingTime: null, dryTime: null,
        status: '0', remark: ''}
}

export function listRoutingSteps(query: Record<string, unknown>) {
    return queryRequest<{rows: RoutingStepRow[]; total: number}>('/basic-data/routingStep/list', query, {showError: false})
}

export function getRoutingStep(id: string | number) {
    return request<{data: RoutingStepRow | null}>({path: `/basic-data/routingStep/getInfo/${id}`, showError: false})
}

export function saveRoutingStep(row: RoutingStepRow) {
    return request({path: `/basic-data/routingStep/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteRoutingStep(id: string | number) {
    return request({path: `/basic-data/routingStep/remove/${id}`, method: 'DELETE', showError: false})
}
