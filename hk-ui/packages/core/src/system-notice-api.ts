import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface NoticeListQuery {
    pageNum?: number
    pageSize?: number
    noticeTitle?: string
    createBy?: string
    noticeType?: string
    status?: string
}

export interface NoticeRow extends SystemAuditFields {
    noticeId?: number | string
    noticeTitle: string
    noticeType?: string
    noticeContent?: string
    status?: string
    createBy?: string
    createTime?: string
    sourceType?: string
    targetUrl?: string
    isRead?: boolean
}

export interface NoticeListResponse {
    total: number
    rows: NoticeRow[]
}

export interface NoticeFormResponse {
    data?: NoticeRow
}

export interface NoticeReadUserRow {
    userId?: number | string
    userName?: string
    nickName?: string
    deptName?: string
    phonenumber?: string
    readTime?: string
}

export interface NoticeReadUsersQuery {
    pageNum?: number
    pageSize?: number
    noticeId?: number | string
    searchValue?: string
}

export interface NoticeReadUsersResponse {
    total: number
    rows: NoticeReadUserRow[]
}

function toQueryString(query: NoticeListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listNotices(query: NoticeListQuery) {
    const queryString = toQueryString(query)
    return request<NoticeListResponse>({
        path: `/system/notice/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getNotice(noticeId: string | number) {
    return request<NoticeFormResponse>({
        path: `/system/notice/getInfo/${noticeId}`,
        method: 'GET'
    })
}

export function createNotice(payload: NoticeRow) {
    return request<unknown>({
        path: '/system/notice/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateNotice(payload: NoticeRow) {
    return request<unknown>({
        path: '/system/notice/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteNotice(noticeId: string | number) {
    return request<unknown>({
        path: `/system/notice/remove/${noticeId}`,
        method: 'DELETE'
    })
}

export function listNoticeReadUsers(query: NoticeReadUsersQuery) {
    const queryString = toQueryString(query)
    return request<NoticeReadUsersResponse>({
        path: `/system/notice/readUsers/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}
