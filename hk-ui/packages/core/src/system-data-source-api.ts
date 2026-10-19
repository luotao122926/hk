import {request} from './request'
import type {SystemAuditFields} from './system-api-model'
import {getAllCommonApiOptions} from './common-option-api'

export interface DataSourceConfigListQuery {
    pageNum?: number
    pageSize?: number
    dataSourceKey?: string
    status?: string
}

export interface DataSourceConfigRow extends SystemAuditFields {
    id?: number | string
    dataSourceKey: string
    url: string
    username: string
    password?: string
    driverClassName: string
    minIdle?: number | string | null
    maxActive?: number | string | null
    maxWait?: number | string | null
    status?: string
    remark?: string
    createTime?: string
    updateTime?: string
}

export interface DataSourceConfigListResponse {
    total: number
    rows: DataSourceConfigRow[]
}

export interface DataSourceConfigFormResponse {
    data?: DataSourceConfigRow
}

export interface DataSourceConfigOptionsResponse {
    data?: DataSourceConfigRow[]
}

function toQueryString(query: DataSourceConfigListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listDataSourceConfigs(query: DataSourceConfigListQuery) {
    const queryString = toQueryString(query)
    return request<DataSourceConfigListResponse>({
        path: `/system/dataSourceConfig/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export async function listDataSourceConfigOptions(): Promise<DataSourceConfigOptionsResponse> {
    const options = await getAllCommonApiOptions('/system/dataSourceConfig/options', {}, true)
    return {
        data: options.map(option => ({
            id: option.value,
            dataSourceKey: String(option.value),
            url: '',
            username: '',
            driverClassName: '',
            status: '0'
        }))
    }
}

export function getDataSourceConfig(id: string | number) {
    return request<DataSourceConfigFormResponse>({
        path: `/system/dataSourceConfig/getInfo/${id}`,
        method: 'GET'
    })
}

export function createDataSourceConfig(payload: DataSourceConfigRow) {
    return request<unknown>({
        path: '/system/dataSourceConfig/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateDataSourceConfig(payload: DataSourceConfigRow) {
    return request<unknown>({
        path: '/system/dataSourceConfig/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteDataSourceConfig(id: string | number) {
    return request<unknown>({
        path: `/system/dataSourceConfig/remove/${id}`,
        method: 'DELETE'
    })
}
