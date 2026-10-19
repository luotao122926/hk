import {request} from './request'

export interface LogininforListQuery {
    pageNum?: number
    pageSize?: number
    ipaddr?: string
    userName?: string
    status?: string
    beginTime?: string
    endTime?: string
    orderByColumn?: string
    isAsc?: string
}

export interface LogininforRow {
    infoId?: number | string
    userName?: string
    ipaddr?: string
    status?: string | number
    msg?: string
    accessTime?: string
}

export interface LogininforListResponse {
    total: number
    rows: LogininforRow[]
}

function toQueryString(query: LogininforListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listLogininfors(query: LogininforListQuery) {
    const queryString = toQueryString(query)
    return request<LogininforListResponse>({
        path: `/system/logininfor/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function deleteLogininfor(infoId: string | number) {
    return request<unknown>({
        path: `/system/logininfor/remove/${infoId}`,
        method: 'DELETE'
    })
}

export function unlockLogininfor(userName: string) {
    return request<unknown>({
        path: `/system/logininfor/unlock/${encodeURIComponent(userName)}`,
        method: 'GET'
    })
}

export function cleanLogininfors() {
    return request<unknown>({
        path: '/system/logininfor/clean',
        method: 'DELETE'
    })
}
