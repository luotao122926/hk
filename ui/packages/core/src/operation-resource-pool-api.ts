import {queryRequest, request} from './request'

export interface OperationResourcePoolRow {
    id?: string | number
    operationId: string | number | null
    operationCode: string
    operationName: string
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

export function createEmptyOperationResourcePool(): OperationResourcePoolRow {
    return {operationId: null, operationCode: '', operationName: '', poolId: null, poolCode: '', poolName: '', priorityFlag: 'MAIN', status: '0', remark: ''}
}

export function listOperationResourcePools(query: Record<string, unknown>) {
    return queryRequest<{rows: OperationResourcePoolRow[]; total: number}>('/basic-data/operationResourcePool/list', query, {showError: false})
}

export function getOperationResourcePool(id: string | number) {
    return request<{data: OperationResourcePoolRow | null}>({path: `/basic-data/operationResourcePool/getInfo/${id}`, showError: false})
}

export function saveOperationResourcePool(row: OperationResourcePoolRow) {
    return request({path: `/basic-data/operationResourcePool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteOperationResourcePool(id: string | number) {
    return request({path: `/basic-data/operationResourcePool/remove/${id}`, method: 'DELETE', showError: false})
}
