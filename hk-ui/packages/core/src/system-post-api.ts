import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface PostListQuery {
    pageNum?: number
    pageSize?: number
    postCode?: string
    postName?: string
    status?: string
}

export interface PostRow extends SystemAuditFields {
    postId?: number | string
    postCode: string
    postName: string
    postSort?: number
    status?: string
    remark?: string
    createTime?: string
}

export interface PostListResponse {
    total: number
    rows: PostRow[]
}

export interface PostFormResponse {
    data?: PostRow
}

function toQueryString(query: PostListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listPosts(query: PostListQuery) {
    const queryString = toQueryString(query)
    return request<PostListResponse>({
        path: `/system/post/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getPost(postId: string | number) {
    return request<PostFormResponse>({
        path: `/system/post/getInfo/${postId}`,
        method: 'GET'
    })
}

export function createPost(payload: PostRow) {
    return request<unknown>({
        path: '/system/post/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updatePost(payload: PostRow) {
    return request<unknown>({
        path: '/system/post/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deletePost(postId: string | number) {
    return request<unknown>({
        path: `/system/post/remove/${postId}`,
        method: 'DELETE'
    })
}
