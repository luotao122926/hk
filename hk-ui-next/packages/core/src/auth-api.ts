import {request} from './request'
import {
    clearAuthSession,
    clearCurrentTenantId,
    clearPermissionResourceSnapshot,
    clearUserProfile,
    setAccessToken,
    getCurrentTenantId,
    setPermissionResourceSnapshot,
    setCurrentTenantId,
    setUserProfile,
    type UserProfile
} from './storage'
import type {PermissionResource} from './system-permission-api'

interface ApiEnvelope<T> {
    code: number
    msg: string
    data: T
}

interface LoginResponse {
    access_token: string
    expires_in: number
}

interface UserInfoResponse {
    user: UserProfile
    roles?: string[]
    permissions?: string[]
    permissionResource?: PermissionResource
    tenantIds?: Array<string | number>
    defaultTenantId?: string | number
}

export interface LoginPayload {
    username: string
    password: string
    code: string
    uuid: string
}

export interface RegisterPayload {
    username: string
    password: string
    confirmPassword: string
    code: string
    uuid: string
}

export interface CaptchaResponse {
    captchaEnabled?: boolean
    img?: string
    uuid?: string
}

export async function login(payload: LoginPayload) {
    const response = await request<ApiEnvelope<LoginResponse>>({
        path: '/auth/login',
        method: 'POST',
        withToken: false,
        body: JSON.stringify(payload)
    })
    clearUserProfile()
    clearCurrentTenantId()
    clearPermissionResourceSnapshot()
    setAccessToken(response.data.access_token, response.data.expires_in)
    return response.data
}

export function register(payload: RegisterPayload) {
    return request<ApiEnvelope<unknown>>({
        path: '/auth/register',
        method: 'POST',
        withToken: false,
        body: JSON.stringify(payload)
    })
}

export function unlockScreen(password: string) {
    return request<ApiEnvelope<unknown>>({
        path: '/auth/unlockscreen',
        method: 'POST',
        body: JSON.stringify({password})
    })
}

export async function getInfo(options: {
    redirectOnUnauthorized?: boolean
} = {}) {
    const response = await request<UserInfoResponse>({
        path: '/system/user/getInfo',
        method: 'GET',
        redirectOnUnauthorized: options.redirectOnUnauthorized
    })
    response.user = {
        ...response.user,
        userType: response.user.userType || response.user.user_type || ''
    }
    const accessibleTenantIds = response.tenantIds || []
    const currentTenantId = getCurrentTenantId()
    const currentTenantAccessible = accessibleTenantIds.some(
        (tenantId) => String(tenantId) === String(currentTenantId)
    )
    if (!currentTenantAccessible) {
        if (response.defaultTenantId == null) {
            clearCurrentTenantId()
        } else {
            setCurrentTenantId(response.defaultTenantId)
        }
    }
    setUserProfile(response.user)
    setPermissionResourceSnapshot(response.permissionResource, response.user.userId)
    return response
}

export async function logout() {
    try {
        await request<ApiEnvelope<unknown>>({
            path: '/auth/logout',
            method: 'DELETE',
            redirectOnUnauthorized: false
        })
    } finally {
        clearAuthSession()
    }
}

export function getCodeImg() {
    return request<CaptchaResponse>({
        path: '/code',
        method: 'GET',
        withToken: false
    })
}
