import {queryRequest, request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface MessageOutboxListQuery {
    pageNum?: number
    pageSize?: number
    messageId?: string
    businessType?: string
    topic?: string
    channel?: string
    status?: string
}

export interface MessageOutboxRow extends SystemAuditFields {
    id?: number | string
    deliveryId?: string
    messageId?: string
    businessType?: string
    topic?: string
    messageGroup?: string
    channel?: string
    sendType?: string
    consumeMode?: string
    consumeRequired?: boolean
    consumeStatus?: string
    consumeErrorMessage?: string
    consumedTime?: string
    payloadJson?: string
    content?: string
    title?: string
    receiversJson?: string
    status?: string
    retryCount?: number
    errorMessage?: string
    createTime?: string
}

export interface MessageOutboxListResponse {
    total: number
    rows: MessageOutboxRow[]
}

export function listMessageOutboxes(query: MessageOutboxListQuery) {
    return queryRequest<MessageOutboxListResponse>(`/system/message/list`, query)
}

export function resendMessageOutbox(outboxId: string | number) {
    return request<unknown>({
        path: `/system/message/resend/${outboxId}`,
        method: 'POST'
    })
}

