import { request } from './request';
import { clearAuthSession, clearCurrentTenantId, getCurrentTenantId, setAccessToken, setCurrentTenantId, setPermissionResourceSnapshot, setUserProfile } from './storage';
export async function login(payload) {
    const response = await request({
        path: '/auth/login',
        method: 'POST',
        withToken: false,
        body: JSON.stringify(payload)
    });
    clearAuthSession();
    setAccessToken(response.data.access_token, response.data.expires_in);
    return response.data;
}
export function register(payload) {
    return request({
        path: '/auth/register',
        method: 'POST',
        withToken: false,
        body: JSON.stringify(payload)
    });
}
export function unlockScreen(password) {
    return request({
        path: '/auth/unlockScreen',
        method: 'POST',
        body: JSON.stringify({ password })
    });
}
export async function getInfo(options = {}) {
    const response = await request({
        path: '/system/user/getInfo',
        method: 'GET',
        redirectOnUnauthorized: options.redirectOnUnauthorized
    });
    response.user = {
        ...response.user,
        userType: response.user.userType || response.user.user_type || ''
    };
    const accessibleTenantIds = response.tenantIds || [];
    const currentTenantId = getCurrentTenantId();
    const currentTenantAccessible = accessibleTenantIds.some((tenantId) => String(tenantId) === String(currentTenantId));
    if (!currentTenantAccessible) {
        if (response.defaultTenantId == null) {
            clearCurrentTenantId();
        }
        else {
            setCurrentTenantId(response.defaultTenantId);
        }
    }
    setUserProfile(response.user);
    setPermissionResourceSnapshot(response.permissionResource, response.user.userId);
    return response;
}
export async function logout() {
    try {
        await request({
            path: '/auth/logout',
            method: 'DELETE',
            redirectOnUnauthorized: false
        });
    }
    finally {
        clearAuthSession();
    }
}
export function getCodeImg() {
    return request({
        path: '/auth/code',
        method: 'GET',
        withToken: false
    });
}
