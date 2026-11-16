import {queryRequest, request} from './request'

export interface OrderExecutionRow {
    id?: string
    orderLineId: string | null
    orderCode?: string | null
    orderLineNo?: string | null
    planUnitId?: string | null
    itemCode?: string | null
    itemName?: string | null
    planLocationCode?: string | null
    planLocationName?: string | null
    actualCompletedQty: string
    actualStartDate: string | null
    expectedFinishDate: string | null
    actualFinishDate: string | null
    status: string
    dataSource: string
    createBy?: string | null
    createTime?: string | null
    updateBy?: string | null
    updateTime?: string | null
    remark?: string | null
}

export function createEmptyOrderExecution(): OrderExecutionRow {
    return {orderLineId: null, actualCompletedQty: '0', actualStartDate: null,
        expectedFinishDate: null, actualFinishDate: null, status: 'NOT_STARTED', dataSource: 'MANUAL', remark: ''}
}

export function listOrderExecutions(query: Record<string, unknown>) {
    return queryRequest<{rows: OrderExecutionRow[]; total: number}>('/mps/orderExecution/list', query, {showError: false})
}

export function getOrderExecution(id: string) {
    return request<{data: OrderExecutionRow | null}>({path: `/mps/orderExecution/getInfo/${encodeURIComponent(id)}`, showError: false})
}

export function saveOrderExecution(row: OrderExecutionRow) {
    return request({path: `/mps/orderExecution/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false})
}

export function deleteOrderExecution(id: string) {
    return request({path: `/mps/orderExecution/remove/${encodeURIComponent(id)}`, method: 'DELETE', showError: false})
}

export function getOrderLineReference(id: string) {
    return request<{data: (Partial<OrderExecutionRow> & {id: string})[]}>({
        path: '/basic-data/salesOrder/executionReferences', method: 'POST', body: JSON.stringify({ids: [id]}), showError: false
    })
}
