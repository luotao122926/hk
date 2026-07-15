<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { AppShell } from '@hk/ui'
import { getService, resolveGatewayUrl, runtimeEnv } from '@hk/config'
import { getInfo, getUserProfile, lockScreen, logout } from '@hk/core'

const service = getService('system')
const profile = ref(getUserProfile())
const loading = ref(false)
const errorMessage = ref('')

const displayName = computed(() => profile.value?.nickName || profile.value?.userName || '当前管理员')

async function refreshProfile() {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await getInfo()
    profile.value = response.user
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '获取用户信息失败'
  } finally {
    loading.value = false
  }
}

function handleLock() {
  lockScreen('/workspace')
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || 'http://127.0.0.1:9301'
  window.location.href = `${authAppOrigin}/lock`
}

async function handleLogout() {
  await logout()
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || 'http://127.0.0.1:9301'
  window.location.href = `${authAppOrigin}/login`
}

onMounted(() => {
  if (!profile.value) {
    refreshProfile()
  }
})
</script>

<template>
  <AppShell :title="service.title" :description="service.description" :accent="service.accent" :env-label="runtimeEnv.appEnv">
    <template #hero-extra>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-top: 24px;">
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">当前用户</span>
            <strong class="hk-stat-value" style="font-size: 24px;">{{ displayName }}</strong>
          </div>
        </div>
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">网关地址</span>
            <strong class="hk-stat-value" style="font-size: 18px; word-break: break-all;">{{ resolveGatewayUrl(service.prefix) }}</strong>
          </div>
        </div>
      </div>
    </template>

    <div class="hk-grid">
      <article class="hk-panel">
        <h2 class="hk-card-title">迁移完成范围</h2>
        <p class="hk-card-desc">
          当前 `system` 子应用已经接入独立路由、认证守卫，以及用户、角色、部门、岗位、参数、公告、菜单、字典、操作日志和登录日志等核心管理能力。
        </p>
      </article>

      <article class="hk-panel">
        <h2 class="hk-card-title">代表页面</h2>
        <p class="hk-card-desc">
          目前已经覆盖 `system` 域的大部分基础功能，后续主要聚焦细节交互、导出增强，以及少量边缘页面的补齐。
        </p>
        <div style="display: flex; gap: 16px; flex-wrap: wrap;">
          <RouterLink class="hk-link" to="/users">进入用户管理</RouterLink>
          <RouterLink class="hk-link" to="/profile/info">进入个人中心</RouterLink>
          <RouterLink class="hk-link" to="/roles">进入角色管理</RouterLink>
          <RouterLink class="hk-link" to="/depts">进入部门管理</RouterLink>
          <RouterLink class="hk-link" to="/posts">进入岗位管理</RouterLink>
          <RouterLink class="hk-link" to="/configs">进入参数配置</RouterLink>
          <RouterLink class="hk-link" to="/notices">进入通知公告</RouterLink>
          <RouterLink class="hk-link" to="/menus">进入菜单管理</RouterLink>
          <RouterLink class="hk-link" to="/dicts">进入字典管理</RouterLink>
          <RouterLink class="hk-link" to="/operlogs">进入操作日志</RouterLink>
          <RouterLink class="hk-link" to="/logininfor">进入登录日志</RouterLink>
        </div>
      </article>

      <article class="hk-panel">
        <h2 class="hk-card-title">工作区操作</h2>
        <p v-if="errorMessage" class="hk-card-desc">{{ errorMessage }}</p>
        <div style="display: flex; gap: 12px; flex-wrap: wrap; margin-top: 18px;">
          <button class="workspace-btn" :disabled="loading" @click="refreshProfile">{{ loading ? '刷新中...' : '刷新用户信息' }}</button>
          <button class="workspace-btn workspace-btn--soft" @click="handleLock">锁屏</button>
          <button class="workspace-btn workspace-btn--danger" @click="handleLogout">退出登录</button>
        </div>
      </article>
    </div>
  </AppShell>
</template>

<style scoped>
.workspace-btn { border: none; border-radius: 16px; padding: 12px 16px; cursor: pointer; background: #16a34a; color: white; font-weight: 700; }
.workspace-btn--soft { background: #0f766e; }
.workspace-btn--danger { background: #dc2626; }
.workspace-btn:disabled { opacity: 0.65; cursor: not-allowed; }
</style>
