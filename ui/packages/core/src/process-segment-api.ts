import {queryRequest, request} from './request'

export interface ProcessSegmentRow {
    id?: string | number
    orgId?: string | number | null
    orgCode: string
    orgName: string
    processSegmentCode: string
    processSegmentName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyProcessSegment(): ProcessSegmentRow {
    return {orgId: null, orgCode: '', orgName: '', processSegmentCode: '', processSegmentName: '', status: '0', remark: ''}
}

export function listProcessSegments(query: Record<string, unknown>) {
    return queryRequest<{rows: ProcessSegmentRow[]; total: number}>('/mps/processSegment/list', query, {showError: false})
}

export function getProcessSegment(id: string | number) {
    return request<{data: ProcessSegmentRow | null}>({path: `/mps/processSegment/getInfo/${id}`, showError: false})
}

export function saveProcessSegment(row: ProcessSegmentRow) {
    return request({path: `/mps/processSegment/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteProcessSegment(id: string | number) {
    return request({path: `/mps/processSegment/remove/${id}`, method: 'DELETE', showError: false})
}
