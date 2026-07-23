<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {SystemPromptHost} from '@hk/ui'
import {getInfo, getUserProfile, hasAccessToken, isSystemAccount, logout as logoutApi, type UserProfile} from '@hk/core'
import PlatformHome from './components/PlatformHome.vue'

const loading = ref(true)
const errorMessage = ref('')
const profile = ref<UserProfile | null>(getUserProfile())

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
  loginUrl.searchParams.set('redirect', window.location.href)
  window.location.replace(loginUrl.href)
}

function redirectSystemAccount(user: UserProfile | null) {
  if (isSystemAccount(user)) {
    const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'
    window.location.href = `${systemAppOrigin.replace(/\/$/, '')}/workspace`
  }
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
    redirectSystemAccount(response.user)
  } catch (error) {
    if (!hasAccessToken()) {
      redirectToLogin()
      return
    }
    errorMessage.value = error instanceof Error ? error.message : '获取当前用户信息失败'
  } finally {
    loading.value = false
  }
}

onMounted(bootstrapShell)
</script>

<template>
  <PlatformHome
      :error-message="errorMessage"
      :loading="loading"
      :profile="profile"
      @logout="handleLogout"
  />
  <SystemPromptHost/>
</template>
