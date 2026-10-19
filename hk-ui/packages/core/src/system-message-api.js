import { request } from './request';
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listMessageOutboxes(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/message/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function resendMessageOutbox(outboxId) {
    return request({
        path: `/system/message/resend/${outboxId}`,
        method: 'POST'
    });
}
