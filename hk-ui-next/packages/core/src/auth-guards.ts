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
  return profile?.user_type || profile?.userType || ''
}

export function isSystemAccount(profile: UserProfile | null = getUserProfile()) {
  return getUserType(profile) === '00'
}

export function resolveAccountHome(profile: UserProfile | null = getUserProfile()) {
  return isSystemAccount(profile) ? '/hk/system/workspace' : '/hk/shell/'
}
