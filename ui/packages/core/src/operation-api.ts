import {queryRequest, request} from './request'

export interface OperationRow {
    id?: string | number
    operationCode: string
    operationName: string
    seqNo?: number | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyOperation(): OperationRow {
    return {operationCode: '', operationName: '', seqNo: null, status: '0', remark: ''}
}

export function listOperations(query: Record<string, unknown>) {
    return queryRequest<{rows: OperationRow[]; total: number}>('/basic-data/operation/list', query, {showError: false})
}

export function getOperation(id: string | number) {
    return request<{data: OperationRow | null}>({path: `/basic-data/operation/getInfo/${id}`, showError: false})
}

export function saveOperation(row: OperationRow) {
    return request({path: `/basic-data/operation/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteOperation(id: string | number) {
    return request({path: `/basic-data/operation/remove/${id}`, method: 'DELETE', showError: false})
}
