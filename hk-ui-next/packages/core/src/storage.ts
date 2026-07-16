const ACCESS_TOKEN_KEY = 'hk-next-access-token'
const EXPIRES_IN_KEY = 'hk-next-expires-in'
const PROFILE_KEY = 'hk-next-profile'
const LOCK_KEY = 'hk-next-screen-lock'
const LOCK_PATH_KEY = 'hk-next-screen-lock-path'
const REMEMBER_KEY = 'hk-next-remember-account'

export interface UserProfile {
  userId?: string | number
  userName?: string
  nickName?: string
  avatar?: string
  user_type?: string
  userType?: string
}

export interface RememberedAccount {
  username: string
  password: string
  rememberMe: boolean
}

export function getAccessToken() {
  return localStorage.getItem(ACCESS_TOKEN_KEY) || ''
}

export function setAccessToken(token: string) {
  localStorage.setItem(ACCESS_TOKEN_KEY, token)
}

export function clearAccessToken() {
  localStorage.removeItem(ACCESS_TOKEN_KEY)
}

export function getExpiresIn() {
  return localStorage.getItem(EXPIRES_IN_KEY) || ''
}

export function setExpiresIn(value: string | number) {
  localStorage.setItem(EXPIRES_IN_KEY, String(value))
}

export function clearExpiresIn() {
  localStorage.removeItem(EXPIRES_IN_KEY)
}

export function getUserProfile(): UserProfile | null {
  const raw = localStorage.getItem(PROFILE_KEY)
  return raw ? JSON.parse(raw) : null
}

export function setUserProfile(profile: UserProfile) {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
}

export function clearUserProfile() {
  localStorage.removeItem(PROFILE_KEY)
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
  clearExpiresIn()
  clearUserProfile()
  setScreenLocked(false)
  setLockRedirectPath('/workspace')
}
