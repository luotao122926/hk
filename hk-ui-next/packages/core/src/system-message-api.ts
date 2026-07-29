import {request} from './request'

export interface MessageOutboxListQuery {
    pageNum?: number
    pageSize?: number
    messageId?: string
    businessType?: string
    topic?: string
    channel?: string
    status?: string
}

export interface MessageOutboxRow {
    outboxId?: number | string
    messageId?: string
    businessType?: string
    topic?: string
    channel?: string
    payloadJson?: string
    content?: string
    title?: string
    receiversJson?: string
    status?: string
    retryCount?: number
    maxRetries?: number
    allowRetry?: boolean
    nextRetryTime?: string
    errorMessage?: string
    createTime?: string
}

export interface MessageOutboxListResponse {
    total: number
    rows: MessageOutboxRow[]
}

function toQueryString(query: MessageOutboxListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listMessageOutboxes(query: MessageOutboxListQuery) {
    const queryString = toQueryString(query)
    return request<MessageOutboxListResponse>({
        path: `/system/message/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function resendMessageOutbox(outboxId: string | number) {
    return request<unknown>({
        path: `/system/message/resend/${outboxId}`,
        method: 'POST'
    })
}
