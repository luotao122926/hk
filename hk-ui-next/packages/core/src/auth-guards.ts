import { getLockRedirectPath, getAccessToken, isScreenLocked, setLockRedirectPath, setScreenLocked } from './storage'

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
