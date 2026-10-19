import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface ConfigListQuery {
    pageNum?: number
    pageSize?: number
    configName?: string
    configKey?: string
    configType?: string
    beginTime?: string
    endTime?: string
}

export interface ConfigRow extends SystemAuditFields {
    configId?: number | string
    configName: string
    configKey: string
    configValue: string
    configType?: string
    remark?: string
    createTime?: string
}

export interface ConfigListResponse {
    total: number
    rows: ConfigRow[]
}

export interface ConfigFormResponse {
    data?: ConfigRow
}

function toQueryString(query: ConfigListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listConfigs(query: ConfigListQuery) {
    const queryString = toQueryString(query)
    return request<ConfigListResponse>({
        path: `/system/config/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getConfig(configId: string | number) {
    return request<ConfigFormResponse>({
        path: `/system/config/getInfo/${configId}`,
        method: 'GET'
    })
}

export function createConfig(payload: ConfigRow) {
    return request<unknown>({
        path: '/system/config/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateConfig(payload: ConfigRow) {
    return request<unknown>({
        path: '/system/config/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteConfig(configId: string | number) {
    return request<unknown>({
        path: `/system/config/remove/${configId}`,
        method: 'DELETE'
    })
}

export function refreshConfigCache() {
    return request<unknown>({
        path: '/system/config/refreshCache',
        method: 'DELETE'
    })
}
