import { queryRequest, request } from './request';
export function listUsers(query) {
    return queryRequest(`/system/user/list`, query);
}
export function changeUserStatus(userId, status) {
    return request({
        path: '/system/user/changeStatus',
        method: 'PUT',
        body: JSON.stringify({ id: userId, status })
    });
}
export function getUserForm(userId) {
    const path = userId !== undefined && userId !== null && userId !== ''
        ? `/system/user/${userId}`
        : '/system/user/';
    return request({
        path,
        method: 'GET'
    });
}
export function createUser(payload) {
    return request({
        path: '/system/user/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateUser(payload) {
    const { password, ...profile } = payload;
    return request({
        path: '/system/user/edit',
        method: 'PUT',
        body: JSON.stringify(profile)
    });
}
export function deleteUser(userId) {
    return request({
        path: `/system/user/remove/${userId}`,
        method: 'DELETE'
    });
}
export function listDeptTree() {
    return queryRequest('/system/user/deptTree', {});
}
export function resetUserPassword(userId, password) {
    return request({
        path: '/system/user/resetPwd',
        method: 'PUT',
        body: JSON.stringify({ id: userId, password })
    });
}
export function getUserAuthRoles(userId) {
    return request({
        path: `/system/user/authRole/${userId}`,
        method: 'GET'
    });
}
export function updateUserAuthRoles(userId, roleIds) {
    const params = new URLSearchParams();
    params.set('userId', String(userId));
    params.set('roleIds', roleIds.join(','));
    return request({
        path: `/system/user/insertAuthRole?${params.toString()}`,
        method: 'PUT'
    });
}
export function getCurrentUserProfile() {
    return request({
        path: '/system/user/profile/profile',
        method: 'GET'
    });
}
export function updateCurrentUserProfile(payload) {
    return request({
        path: '/system/user/profile/updateProfile',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function updateCurrentUserPassword(oldPassword, newPassword) {
    return request({
        path: '/system/user/profile/updatePwd',
        method: 'PUT',
        body: JSON.stringify({ oldPassword, newPassword })
    });
}
export function uploadCurrentUserAvatar(file, fileName = 'avatar.png') {
    const formData = new FormData();
    formData.append('avatarfile', file, fileName);
    return request({
        path: '/system/user/profile/avatar',
        method: 'POST',
        body: formData
    });
}
