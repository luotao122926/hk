import {queryRequest, request} from './request'

export interface ToolRow {
    id?: number
    toolType: string
    availableQty: number | null
    productionRatio: number | null
    toolCode: string
    toolName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyTool(): ToolRow {
    return {toolType: 'MOLD', toolCode: '', toolName: '', availableQty: 0, productionRatio: null, status: '0', remark: ''}
}

export function listTools(query: Record<string, unknown>) {
    return queryRequest<{rows: ToolRow[]; total: number}>('/mps/tool/list', query, {showError: false})
}

export function getTool(id: number) {
    return request<{data: ToolRow | null}>({path: `/mps/tool/getInfo/${id}`, showError: false})
}

export function saveTool(row: ToolRow) {
    return request({path: `/mps/tool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false})
}

export function deleteTool(id: number) {
    return request({path: `/mps/tool/remove/${id}`, method: 'DELETE', showError: false})
}
