<script lang="ts" setup>
import {onMounted, ref, shallowRef} from 'vue'
import {SystemPromptHost} from '@hk/ui'
import {
  createCurrentLoginRedirect,
  getInfo,
  getUserProfile,
  hasAccessToken,
  isSystemAccount,
  logout as logoutApi,
  type PermissionResource,
  type UserProfile
} from '@hk/core'
import PlatformHome from './components/PlatformHome.vue'

const loading = shallowRef(true)
const errorMessage = shallowRef('')
const profile = ref<UserProfile | null>(getUserProfile())
const permissionResource = ref<PermissionResource | null>(null)
const renderPlatform = shallowRef(false)

function getAuthLoginUrl() {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
  return `${authAppOrigin.replace(/\/$/, '')}/login`
}

function redirectToLogin() {
  const loginUrl = new URL(getAuthLoginUrl(), window.location.origin)
  if (window.location.pathname === loginUrl.pathname) {
    window.location.replace(loginUrl.href)
    return
  }
  const redirect = createCurrentLoginRedirect()
  if (redirect) {
    loginUrl.searchParams.set('redirect', redirect)
  }
  window.location.replace(loginUrl.href)
}

function redirectSystemAccount(user: UserProfile | null) {
  if (!isSystemAccount(user)) {
    return false
  }

  const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'
  window.location.replace(`${systemAppOrigin.replace(/\/$/, '')}/workspace`)
  return true
}

async function handleLogout() {
  try {
    await logoutApi()
  } finally {
    window.location.replace(getAuthLoginUrl())
  }
}

async function bootstrapShell() {
  if (!hasAccessToken()) {
    redirectToLogin()
    return
  }

  try {
    const response = await getInfo()
    profile.value = response.user
    permissionResource.value = response.permissionResource || null
    if (!redirectSystemAccount(response.user)) {
      renderPlatform.value = true
    }
  } catch (error) {
    if (!hasAccessToken()) {
      redirectToLogin()
      return
    }
    errorMessage.value = error instanceof Error ? error.message : '获取当前用户信息失败'
    renderPlatform.value = true
  } finally {
    loading.value = false
  }
}

onMounted(bootstrapShell)
</script>

<template>
  <PlatformHome
      v-if="renderPlatform"
      :error-message="errorMessage"
      :loading="loading"
      :permission-resource="permissionResource"
      :profile="profile"
      @logout="handleLogout"
  />
  <SystemPromptHost/>
</template>

