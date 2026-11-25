import {queryRequest, request} from './request'

export interface StandardRoutingStepRow {
    id?: number
    standardRoutingStepCode: string
    seqNo: number | null
    standardRoutingId: string | number | null
    standardRoutingCode: string
    standardRoutingName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyStandardRoutingStep(): StandardRoutingStepRow {
    return {standardRoutingStepCode: '', seqNo: 1, standardRoutingId: null, standardRoutingCode: '', standardRoutingName: '', status: '0', remark: ''}
}

export function listStandardRoutingSteps(query: Record<string, unknown>) {
    return queryRequest<{rows: StandardRoutingStepRow[]; total: number}>('/basic-data/standardRoutingStep/list', query, {showError: false})
}

export function getStandardRoutingStep(id: number) {
    return request<{data: StandardRoutingStepRow | null}>({path: `/basic-data/standardRoutingStep/getInfo/${id}`, showError: false})
}

export function saveStandardRoutingStep(row: StandardRoutingStepRow) {
    return request({path: `/basic-data/standardRoutingStep/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteStandardRoutingStep(id: number) {
    return request({path: `/basic-data/standardRoutingStep/remove/${id}`, method: 'DELETE', showError: false})
}
