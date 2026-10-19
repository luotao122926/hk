import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export type IntegrationDirection = 'INBOUND' | 'OUTBOUND'
export type IntegrationOperationType = 'PULL' | 'PUSH'
export type IntegrationParameterPosition = 'HEADER' | 'QUERY' | 'BODY'

export interface IntegrationApiListQuery {
    pageNum?: number
    pageSize?: number
    channelCode?: string
    apiCode?: string
    direction?: IntegrationDirection | ''
    operationType?: IntegrationOperationType | ''
}

export interface IntegrationApiRow extends SystemAuditFields {
    id?: number | string
    channelCode: string
    channelName?: string
    apiCode: string
    apiName?: string
    direction: IntegrationDirection
    operationType: IntegrationOperationType
    requestMethod?: string
    requestPath?: string
    baseUrl?: string
    requestHeaderParams?: Record<string, unknown>
    requestBodyParams?: Record<string, unknown>
    batchEnabled?: boolean
    batchParamPosition?: IntegrationParameterPosition
    batchNoParam?: string
    batchSizeParam?: string
    batchStartNo?: number
    batchSize?: number
    maxBatchCount?: number
    connectTimeout?: number
    readTimeout?: number
    sortOrder?: number
    enabled?: boolean
    remark?: string
    createTime?: string
}

export interface IntegrationApiListResponse {
    total: number
    rows: IntegrationApiRow[]
}

export interface IntegrationApiDetailResponse {
    data?: IntegrationApiRow
}

function toQueryString(query: IntegrationApiListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listIntegrationApis(query: IntegrationApiListQuery) {
    const queryString = toQueryString(query)
    return request<IntegrationApiListResponse>({
        path: `/integration/integration/api/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getIntegrationApi(id: string | number) {
    return request<IntegrationApiDetailResponse>({
        path: `/integration/integration/api/getInfo/${id}`,
        method: 'GET'
    })
}

export function createIntegrationApi(payload: IntegrationApiRow) {
    return request<unknown>({
        path: '/integration/integration/api/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateIntegrationApi(payload: IntegrationApiRow) {
    return request<unknown>({
        path: '/integration/integration/api/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteIntegrationApi(id: string | number) {
    return request<unknown>({
        path: `/integration/integration/api/remove/${id}`,
        method: 'DELETE'
    })
}
