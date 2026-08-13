import {request} from './request'
import type {TenantOption} from './system-role-api'

export interface AccessibleTenantResponse {
    data?: TenantOption[]
}

export function listAccessibleTenants() {
    return request<AccessibleTenantResponse>({
        path: '/system/tenant/accessible',
        method: 'GET'
    })
}
