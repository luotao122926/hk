import {
    getAccessToken,
    getLockRedirectPath,
    getUserProfile,
    isScreenLocked,
    setLockRedirectPath,
    setScreenLocked,
    type UserProfile
} from './storage'

export function hasAccessToken() {
    return Boolean(getAccessToken())
}

export function isLocked() {
    return isScreenLocked()
}

export function lockScreen(currentPath: string) {
    setLockRedirectPath(currentPath || '/workspace')
    setScreenLocked(true)
}

export function unlockScreenState() {
    setScreenLocked(false)
    setLockRedirectPath('/workspace')
}

export function getUnlockRedirectPath() {
    return getLockRedirectPath()
}

export function getUserType(profile: UserProfile | null = getUserProfile()) {
    return profile?.userType || profile?.user_type || ''
}

export function isSystemAccount(profile: UserProfile | null = getUserProfile()) {
    return getUserType(profile) === '00'
}

export function resolveAccountHome(profile: UserProfile | null = getUserProfile()) {
    return isSystemAccount(profile) ? '/hk/system/workspace' : '/hk/'
}

export function resolveLoginRedirect(target: unknown, baseOrigin?: string) {
    if (typeof target !== 'string' || !target.trim()) {
        return ''
    }

    try {
        const base = baseOrigin || (typeof window === 'undefined' ? 'http://localhost' : window.location.origin)
        const url = new URL(target, base)
        if (!['http:', 'https:'].includes(url.protocol)) {
            return ''
        }
        if (/\/(?:login|register)\/?$/.test(url.pathname)) {
            return ''
        }
        return target
    } catch {
        return ''
    }
}
