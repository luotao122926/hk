import { queryRequest, request } from './request';
export function listMessageOutboxes(query) {
    return queryRequest(`/system/message/list`, query);
}
export function resendMessageOutbox(outboxId) {
    return request({
        path: `/system/message/resend/${outboxId}`,
        method: 'POST'
    });
}
