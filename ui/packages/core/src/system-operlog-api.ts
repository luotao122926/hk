import {queryRequest, request} from './request'

export interface OperlogListQuery {
    pageNum?: number
    pageSize?: number
    operIp?: string
    title?: string
    operName?: string
    businessType?: string
    status?: string
    beginTime?: string
    endTime?: string
    orderByColumn?: string
    isAsc?: string
}

export interface OperlogRow {
    id?: number | string
    title?: string
    businessType?: string | number
    operatorType?: string | number
    requestMethod?: string
    operName?: string
    deptName?: string
    operIp?: string
    operLocation?: string
    status?: string | number
    operTime?: string
    costTime?: number
    operUrl?: string
    method?: string
    operParam?: string
    jsonResult?: string
    errorMsg?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export interface OperlogListResponse {
    total: number
    rows: OperlogRow[]
}

export function listOperlogs(query: OperlogListQuery) {
    return queryRequest<OperlogListResponse>(`/system/operlog/list`, query)
}

export function deleteOperlog(operId: string | number) {
    return request<unknown>({
        path: `/system/operlog/remove/${operId}`,
        method: 'DELETE'
    })
}

export function cleanOperlogs() {
    return request<unknown>({
        path: '/system/operlog/clean',
        method: 'DELETE'
    })
}
