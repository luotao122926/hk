<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { AppShell } from '@hk/ui'
import {
  getInfo,
  getUserProfile,
  hasAccessToken,
  isSystemAccount,
  type UserProfile
} from '@hk/core'
import { runtimeEnv } from '@hk/config'

const loading = ref(true)
const errorMessage = ref('')
const profile = ref<UserProfile | null>(getUserProfile())

const displayName = computed(() => profile.value?.nickName || profile.value?.userName || '平台用户')

function redirectToLogin() {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
  const loginUrl = `${authAppOrigin.replace(/\/$/, '')}/login`
  window.location.href = `${loginUrl}?redirect=${encodeURIComponent(window.location.href)}`
}

function redirectSystemAccount(user: UserProfile | null) {
  if (isSystemAccount(user)) {
    const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'
    window.location.href = `${systemAppOrigin.replace(/\/$/, '')}/workspace`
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
  <AppShell
    :title="runtimeEnv.appTitle"
    description="平台账号首页"
    accent="#0f766e"
    :env-label="runtimeEnv.appEnv"
  >
    <section class="hk-panel portal-panel">
      <p class="hk-eyebrow">平台首页</p>
      <h2 class="hk-card-title">{{ loading ? '正在识别账号类型...' : `欢迎，${displayName}` }}</h2>
      <p v-if="errorMessage" class="portal-error">{{ errorMessage }}</p>
      <p v-else class="hk-card-desc">
        当前账号为平台账号，可在这里承接门户首页、业务入口、待办提醒和个人工作台。
      </p>
    </section>
  </AppShell>
</template>

<style scoped>
.portal-panel { display: grid; gap: 12px; }
.portal-error { margin: 0; border-radius: 14px; background: #fef2f2; color: #b91c1c; padding: 12px 14px; }
</style>
