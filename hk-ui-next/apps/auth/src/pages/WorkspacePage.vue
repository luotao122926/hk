<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { AppShell } from '@hk/ui'
import { getService, resolveGatewayUrl, runtimeEnv } from '@hk/config'
import { getInfo, getUserProfile, lockScreen, logout } from '@hk/core'

const router = useRouter()
const service = getService('auth')
const profile = ref(getUserProfile())
const loading = ref(false)
const errorMessage = ref('')

const displayName = computed(() => profile.value?.nickName || profile.value?.userName || '未命名用户')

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
  router.push('/lock')
}

async function handleLogout() {
  await logout()
  await router.replace('/login')
}

onMounted(() => {
  if (!profile.value) {
    refreshProfile()
  }
})
</script>

<template>
  <AppShell
    :title="service.title"
    :description="service.description"
    :accent="service.accent"
    :env-label="runtimeEnv.appEnv"
  >
    <template #hero-extra>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-top: 24px;">
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Current User</span>
            <strong class="hk-stat-value" style="font-size: 24px;">{{ displayName }}</strong>
          </div>
        </div>
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Gateway URL</span>
            <strong class="hk-stat-value" style="font-size: 18px; word-break: break-all;">{{ resolveGatewayUrl(service.prefix) }}</strong>
          </div>
        </div>
      </div>
    </template>

    <div class="hk-grid">
      <article class="hk-panel">
        <h2 class="hk-card-title">迁移状态</h2>
        <p class="hk-card-desc">登录、注册、锁屏和基础会话管理已经迁移到新的 auth 子应用。</p>
      </article>
      <article class="hk-panel">
        <h2 class="hk-card-title">下一步动作</h2>
        <p class="hk-card-desc">继续迁移租户入口、验证码配置、多端登录控制和认证中心页面。</p>
      </article>
      <article class="hk-panel">
        <h2 class="hk-card-title">操作</h2>
        <p class="hk-card-desc" v-if="errorMessage">{{ errorMessage }}</p>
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
.workspace-btn {
  border: none;
  border-radius: 16px;
  padding: 12px 16px;
  cursor: pointer;
  background: #2563eb;
  color: white;
  font-weight: 700;
}

.workspace-btn--soft {
  background: #0f766e;
}

.workspace-btn--danger {
  background: #dc2626;
}

.workspace-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>
