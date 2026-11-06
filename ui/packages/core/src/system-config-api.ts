import {queryRequest, request} from './request'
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
    id?: number | string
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

export function listConfigs(query: ConfigListQuery) {
    return queryRequest<ConfigListResponse>(`/system/config/list`, query)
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
