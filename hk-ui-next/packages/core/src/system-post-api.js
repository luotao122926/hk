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
export function listPosts(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/post/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getPost(postId) {
    return request({
        path: `/system/post/getInfo/${postId}`,
        method: 'GET'
    });
}
export function createPost(payload) {
    return request({
        path: '/system/post/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updatePost(payload) {
    return request({
        path: '/system/post/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deletePost(postId) {
    return request({
        path: `/system/post/remove/${postId}`,
        method: 'DELETE'
    });
}
