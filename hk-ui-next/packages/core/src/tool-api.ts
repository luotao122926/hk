import {request} from './request'

export interface ToolRow {
    id?: number
    toolCode: string
    toolName: string
    arrivalTime: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ToolQuery {
    pageNum: number
    pageSize: number
    toolCode: string
    toolName: string
    status: string
}

interface ToolListResponse {
    code: number
    msg: string
    rows: ToolRow[]
    total: number
}

interface ToolDetailResponse {
    code: number
    msg: string
    data: ToolRow
}

function buildQuery(query: ToolQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) params.set(key, String(value))
    })
    return params.toString()
}

export function listTools(query: ToolQuery) {
    const queryString = buildQuery(query)
    return request<ToolListResponse>({path: `/basic-data/tool/list${queryString ? `?${queryString}` : ''}`})
}

export function getTool(id: string | number) {
    return request<ToolDetailResponse>({path: `/basic-data/tool/${id}`})
}

export function createTool(payload: ToolRow) {
    return request<void>({path: '/basic-data/tool', method: 'POST', body: JSON.stringify(payload)})
}

export function updateTool(payload: ToolRow) {
    return request<void>({path: '/basic-data/tool', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteTool(id: string | number) {
    return request<void>({path: `/basic-data/tool/${id}`, method: 'DELETE'})
}
