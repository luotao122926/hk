import {request} from './request'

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
    operId?: number | string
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

function toQueryString(query: OperlogListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listOperlogs(query: OperlogListQuery) {
    const queryString = toQueryString(query)
    return request<OperlogListResponse>({
        path: `/system/operlog/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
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
