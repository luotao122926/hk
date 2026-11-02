import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface DeptListQuery {
    pageNum?: number
    pageSize?: number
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
    rows: DeptRow[]
    total: number
}

export interface DeptTreeNode {
    id: number | string
    label: string
    children?: DeptTreeNode[]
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

export function getDeptTreeSelect(query: Omit<DeptListQuery, 'pageNum' | 'pageSize'> = {}) {
    const queryString = toQueryString(query)
    return request<{ data: DeptTreeNode[] }>({
        path: `/system/dept/treeselect${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function listDeptExcludeChild(deptId: string | number) {
    return request<{ data: DeptRow[] }>({
        path: `/system/dept/excludeChild/${deptId}`,
        method: 'GET'
    })
}

export function getDept(deptId: string | number) {
    return request<DeptFormResponse>({
        path: `/system/dept/getInfo/${deptId}`,
        method: 'GET'
    })
}

export function createDept(payload: DeptRow) {
    return request<unknown>({
        path: '/system/dept/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateDept(payload: DeptRow) {
    return request<unknown>({
        path: '/system/dept/edit',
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
        path: `/system/dept/remove/${deptId}`,
        method: 'DELETE'
    })
}
