import {queryRequest, request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface LoginInfoListQuery extends Record<string, unknown> {
    pageNum: number
    pageSize: number
    ipaddr?: string
    userName?: string
    status?: string
    msg?: string
    accessTime?: string
    accessTimeStart?: string
    accessTimeEnd?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
    orderByColumn?: string
    isAsc?: string
}

export interface LoginInfoRow extends SystemAuditFields {
    id?: number | string
    userName?: string
    ipaddr?: string
    status?: string | number
    msg?: string
    accessTime?: string
}

export interface LoginInfoListResponse {
    total: number
    rows: LoginInfoRow[]
}

export function listLoginInfos(query: LoginInfoListQuery) {
    return queryRequest<LoginInfoListResponse>(`/system/loginInfo/list`, query)
}

export function deleteLoginInfo(infoId: string | number) {
    return request<unknown>({
        path: `/system/loginInfo/remove/${infoId}`,
        method: 'DELETE'
    })
}

export function unlockLoginInfo(userName: string) {
    return request<unknown>({
        path: `/system/loginInfo/unlock/${encodeURIComponent(userName)}`,
        method: 'GET'
    })
}

export function cleanLoginInfos() {
    return request<unknown>({
        path: '/system/loginInfo/clean',
        method: 'DELETE'
    })
}
