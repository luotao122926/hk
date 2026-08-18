import {request} from './request'
import type {TreeNode} from './system-role-api'
import type {SystemAuditFields} from './system-api-model'

export interface SystemModuleListQuery {
    pageNum?: number
    pageSize?: number
    systemCode?: string
    systemName?: string
    systemType?: SystemType | ''
    status?: string
}

export type SystemType = '0' | '1'

export interface SystemModuleRow extends SystemAuditFields {
    systemId?: number | string
    systemCode: string
    systemName: string
    systemType: SystemType
    icon?: string
    path?: string
    orderNum: number
    status: string
    menuIds?: Array<string | number>
    remark?: string
    createTime?: string
}

export interface SystemModuleListResponse {
    total: number
    rows: SystemModuleRow[]
}

export interface SystemModuleFormResponse {
    data?: SystemModuleRow
}

export interface SystemModuleMenuTreeResponse {
    menus: TreeNode[]
    checkedKeys: Array<string | number>
}

function toQueryString(query: SystemModuleListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listSystemModules(query: SystemModuleListQuery) {
    const queryString = toQueryString(query)
    return request<SystemModuleListResponse>({
        path: `/system/system/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getSystemModule(systemId: string | number) {
    return request<SystemModuleFormResponse>({
        path: `/system/system/${systemId}`,
        method: 'GET'
    })
}

export function getSystemModuleMenus(systemId: string | number) {
    return request<SystemModuleMenuTreeResponse>({
        path: `/system/system/menuList/${systemId}`,
        method: 'GET'
    })
}

export function listSystemOptions() {
    return request<{ data: SystemModuleRow[] }>({
        path: '/system/system/optionselect',
        method: 'GET'
    })
}

export function createSystemModule(payload: SystemModuleRow) {
    return request<unknown>({
        path: '/system/system',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateSystemModule(payload: SystemModuleRow) {
    return request<unknown>({
        path: '/system/system',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteSystemModule(systemId: string | number) {
    return request<unknown>({
        path: `/system/system/${systemId}`,
        method: 'DELETE'
    })
}
