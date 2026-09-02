const ACCESS_TOKEN_KEY = 'hk-next-access-token'
const EXPIRES_IN_KEY = 'hk-next-expires-in'
const PROFILE_KEY = 'hk-next-profile'
const LOCK_KEY = 'hk-next-screen-lock'
const LOCK_PATH_KEY = 'hk-next-screen-lock-path'
const REMEMBER_KEY = 'hk-next-remember-account'
const PERMISSION_CONTEXT_KEY = 'hk-next-permission-context'
const PERMISSION_RESOURCE_KEY = 'hk-next-permission-resource'
const PERMISSION_RESOURCE_OWNER_KEY = 'hk-next-permission-resource-owner'
const PERMISSION_RESOURCE_EXPIRES_AT_KEY = 'hk-next-permission-resource-expires-at'
const CURRENT_TENANT_ID_KEY = 'hk-next-current-tenant-id'
const AUTH_SCOPED_SESSION_KEYS = ['hk-system-history-tabs'] as const
const COOKIE_MAX_AGE = 60 * 60 * 24 * 7
const PERMISSION_RESOURCE_CACHE_TTL = 5 * 60 * 1000

export interface UserProfile {
    userId?: string | number
    userName?: string
    nickName?: string
    avatar?: string
    user_type?: string
    userType?: string
}

export function getCurrentTenantId() {
    return sessionStorage.getItem(CURRENT_TENANT_ID_KEY) || ''
}

export function setCurrentTenantId(tenantId: string | number) {
    sessionStorage.setItem(CURRENT_TENANT_ID_KEY, String(tenantId))
}

export function clearCurrentTenantId() {
    sessionStorage.removeItem(CURRENT_TENANT_ID_KEY)
}

export interface RememberedAccount {
    username: string
    password: string
    rememberMe: boolean
}

export interface PermissionContext {
    systemId?: string | number
    menuId?: string | number
    pageId?: string | number
}

export interface CachedPermissionResource {
    systems: unknown[]
}

export interface PermissionResourceSnapshotOptions {
    allowExpired?: boolean
}

export function getPermissionResourceSnapshot<T extends CachedPermissionResource = CachedPermissionResource>(
    userId?: string | number,
    options: PermissionResourceSnapshotOptions = {}
): T | null {
    const raw = sessionStorage.getItem(PERMISSION_RESOURCE_KEY)
    if (!raw) return null
    const ownerId = sessionStorage.getItem(PERMISSION_RESOURCE_OWNER_KEY)
    const expiresAt = Number(sessionStorage.getItem(PERMISSION_RESOURCE_EXPIRES_AT_KEY) || 0)
    if (userId == null || ownerId !== String(userId)) {
        clearPermissionResourceSnapshot()
        return null
    }
    if (!options.allowExpired && expiresAt <= Date.now()) return null
    try {
        return JSON.parse(raw) as T
    } catch {
        clearPermissionResourceSnapshot()
        return null
    }
}

export function setPermissionResourceSnapshot(
    resource: CachedPermissionResource | null | undefined,
    userId?: string | number
) {
    if (!resource || userId == null) {
        clearPermissionResourceSnapshot()
        return
    }
    sessionStorage.setItem(PERMISSION_RESOURCE_KEY, JSON.stringify(resource))
    sessionStorage.setItem(PERMISSION_RESOURCE_OWNER_KEY, String(userId))
    sessionStorage.setItem(
        PERMISSION_RESOURCE_EXPIRES_AT_KEY,
        String(Date.now() + PERMISSION_RESOURCE_CACHE_TTL)
    )
}

export function clearPermissionResourceSnapshot() {
    sessionStorage.removeItem(PERMISSION_RESOURCE_KEY)
    sessionStorage.removeItem(PERMISSION_RESOURCE_OWNER_KEY)
    sessionStorage.removeItem(PERMISSION_RESOURCE_EXPIRES_AT_KEY)
}

export function getPermissionContext(): PermissionContext {
    const raw = sessionStorage.getItem(PERMISSION_CONTEXT_KEY)
    if (!raw) return {}
    try {
        return JSON.parse(raw)
    } catch {
        return {}
    }
}

export function setPermissionContext(context: PermissionContext) {
    sessionStorage.setItem(PERMISSION_CONTEXT_KEY, JSON.stringify(context))
}

function getCookieItem(key: string) {
    if (typeof document === 'undefined') {
        return ''
    }
    const item = document.cookie
        .split('; ')
        .find((cookie) => cookie.startsWith(`${encodeURIComponent(key)}=`))

    return item ? decodeURIComponent(item.slice(item.indexOf('=') + 1)) : ''
}

function setCookieItem(key: string, value: string) {
    if (typeof document === 'undefined') {
        return
    }
    document.cookie = `${encodeURIComponent(key)}=${encodeURIComponent(value)}; path=/; max-age=${COOKIE_MAX_AGE}; SameSite=Lax`
}

function clearCookieItem(key: string) {
    if (typeof document === 'undefined') {
        return
    }
    document.cookie = `${encodeURIComponent(key)}=; path=/; max-age=0; SameSite=Lax`
}

export function getAccessToken() {
    return getCookieItem(ACCESS_TOKEN_KEY)
}

export function setAccessToken(token: string, maxAgeSeconds = COOKIE_MAX_AGE) {
    localStorage.removeItem(ACCESS_TOKEN_KEY)
    if (typeof document === 'undefined') {
        return
    }
    const secure = window.location.protocol === 'https:' ? '; Secure' : ''
    document.cookie = `${encodeURIComponent(ACCESS_TOKEN_KEY)}=${encodeURIComponent(token)}; path=/; max-age=${Math.max(0, maxAgeSeconds)}; SameSite=Lax${secure}`
}

export function clearAccessToken() {
    localStorage.removeItem(ACCESS_TOKEN_KEY)
    clearCookieItem(ACCESS_TOKEN_KEY)
}

function clearLegacyAuthMetadata() {
    localStorage.removeItem(EXPIRES_IN_KEY)
    localStorage.removeItem(PROFILE_KEY)
    clearCookieItem(EXPIRES_IN_KEY)
    clearCookieItem(PROFILE_KEY)
}

export function getUserProfile(): UserProfile | null {
    clearLegacyAuthMetadata()
    const raw = sessionStorage.getItem(PROFILE_KEY)
    if (!raw) {
        return null
    }
    try {
        return JSON.parse(raw)
    } catch {
        clearUserProfile()
        return null
    }
}

export function setUserProfile(profile: UserProfile) {
    clearLegacyAuthMetadata()
    const snapshot: UserProfile = {
        userId: profile.userId,
        userName: profile.userName,
        nickName: profile.nickName,
        avatar: profile.avatar,
        userType: profile.userType || profile.user_type || ''
    }
    sessionStorage.setItem(PROFILE_KEY, JSON.stringify(snapshot))
}

export function clearUserProfile() {
    sessionStorage.removeItem(PROFILE_KEY)
    clearLegacyAuthMetadata()
}

export function isScreenLocked() {
    return JSON.parse(localStorage.getItem(LOCK_KEY) || 'false')
}

export function setScreenLocked(locked: boolean) {
    localStorage.setItem(LOCK_KEY, JSON.stringify(locked))
}

export function getLockRedirectPath() {
    return localStorage.getItem(LOCK_PATH_KEY) || '/workspace'
}

export function setLockRedirectPath(path: string) {
    localStorage.setItem(LOCK_PATH_KEY, path)
}

export function getRememberedAccount(): RememberedAccount | null {
    const raw = localStorage.getItem(REMEMBER_KEY)
    return raw ? JSON.parse(raw) : null
}

export function setRememberedAccount(payload: RememberedAccount) {
    localStorage.setItem(REMEMBER_KEY, JSON.stringify(payload))
}

export function clearRememberedAccount() {
    localStorage.removeItem(REMEMBER_KEY)
}

export function clearAuthSession() {
    clearAccessToken()
    clearUserProfile()
    setScreenLocked(false)
    setLockRedirectPath('/workspace')
    sessionStorage.removeItem(PERMISSION_CONTEXT_KEY)
    AUTH_SCOPED_SESSION_KEYS.forEach((key) => sessionStorage.removeItem(key))
    clearCurrentTenantId()
    clearPermissionResourceSnapshot()
}

