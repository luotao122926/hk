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
export function listNotices(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/notice/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getNotice(noticeId) {
    return request({
        path: `/system/notice/getInfo/${noticeId}`,
        method: 'GET'
    });
}
export function createNotice(payload) {
    return request({
        path: '/system/notice/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateNotice(payload) {
    return request({
        path: '/system/notice/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteNotice(noticeId) {
    return request({
        path: `/system/notice/remove/${noticeId}`,
        method: 'DELETE'
    });
}
export function listNoticeReadUsers(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/notice/readUsers/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
