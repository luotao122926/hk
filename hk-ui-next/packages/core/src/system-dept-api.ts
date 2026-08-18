import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface DeptListQuery {
    deptName?: string
    status?: string
}

export interface DeptRow extends SystemAuditFields {
    deptId?: number | string
    parentId?: number | string
    ancestors?: string
    deptName: string
    orderNum?: number
    leader?: string
    phone?: string
    email?: string
    status?: string
    createTime?: string
    children?: DeptRow[]
}

export interface DeptListResponse {
    data: DeptRow[]
}

export interface DeptFormResponse {
    data?: DeptRow
}

function toQueryString(query: DeptListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listDepts(query: DeptListQuery) {
    const queryString = toQueryString(query)
    return request<DeptListResponse>({
        path: `/system/dept/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function listDeptExcludeChild(deptId: string | number) {
    return request<DeptListResponse>({
        path: `/system/dept/list/exclude/${deptId}`,
        method: 'GET'
    })
}

export function getDept(deptId: string | number) {
    return request<DeptFormResponse>({
        path: `/system/dept/${deptId}`,
        method: 'GET'
    })
}

export function createDept(payload: DeptRow) {
    return request<unknown>({
        path: '/system/dept',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateDept(payload: DeptRow) {
    return request<unknown>({
        path: '/system/dept',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function updateDeptSort(payload: DeptRow[]) {
    return request<unknown>({
        path: '/system/dept/updateSort',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteDept(deptId: string | number) {
    return request<unknown>({
        path: `/system/dept/${deptId}`,
        method: 'DELETE'
    })
}
