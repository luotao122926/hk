import {queryRequest, request} from './request'

export interface ItemRoutingStageRow {
    id?: string | number
    itemId?: string | number | null
    itemCode: string
    itemName: string
    routingVersion: string
    processSegmentId?: string | number | null
    processSegmentCode: string
    processSegmentName: string
    cycleDays: string | number | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyItemRoutingStage(): ItemRoutingStageRow {
    return {itemId: null, itemCode: '', itemName: '', routingVersion: 'V1', processSegmentId: null, processSegmentCode: '', processSegmentName: '', cycleDays: 0, status: '0', remark: ''}
}

export function listItemRoutingStages(query: Record<string, unknown>) {
    return queryRequest<{rows: ItemRoutingStageRow[]; total: number}>('/mps/itemRoutingStage/list', query, {showError: false})
}

export function getItemRoutingStage(id: string | number) {
    return request<{data: ItemRoutingStageRow | null}>({path: `/mps/itemRoutingStage/getInfo/${id}`, showError: false})
}

export function saveItemRoutingStage(row: ItemRoutingStageRow) {
    return request({path: `/mps/itemRoutingStage/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteItemRoutingStage(id: string | number) {
    return request({path: `/mps/itemRoutingStage/remove/${id}`, method: 'DELETE', showError: false})
}
