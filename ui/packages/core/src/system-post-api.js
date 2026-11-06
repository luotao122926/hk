import { queryRequest, request } from './request';
export function listPosts(query) {
    return queryRequest(`/system/post/list`, query);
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
