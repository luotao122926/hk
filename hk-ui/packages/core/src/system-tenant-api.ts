import {queryRequest, request} from './request'
import type {TenantOption} from './system-role-api'
import type {SystemAuditFields} from './system-api-model'

export interface TenantListQuery {
    pageNum?: number
    pageSize?: number
    tenantCode?: string
    tenantName?: string
    status?: string
}

export interface TenantRow extends SystemAuditFields {
    id?: number | string
    tenantCode: string
    tenantName: string
    dataSourceKey: string
    orderNum?: number | string | null
    status?: string
    remark?: string
    createTime?: string
    updateTime?: string
}

export interface TenantListResponse {
    total: number
    rows: TenantRow[]
}

export interface TenantFormResponse {
    data?: TenantRow
}

export interface AccessibleTenantResponse {
    data?: TenantOption[]
}

export function listTenants(query: TenantListQuery) {
    return queryRequest<TenantListResponse>(`/system/tenant/list`, query)
}

export function listAccessibleTenants() {
    return request<AccessibleTenantResponse>({
        path: '/system/tenant/accessible',
        method: 'GET'
    })
}

export function getTenant(tenantId: string | number) {
    return request<TenantFormResponse>({
        path: `/system/tenant/getInfo/${tenantId}`,
        method: 'GET'
    })
}

export function createTenant(payload: TenantRow) {
    return request<unknown>({
        path: '/system/tenant/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateTenant(payload: TenantRow) {
    return request<unknown>({
        path: '/system/tenant/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteTenant(tenantId: string | number) {
    return request<unknown>({
        path: `/system/tenant/remove/${tenantId}`,
        method: 'DELETE'
    })
}
