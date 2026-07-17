<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import { runtimeEnv } from '@hk/config'
import { getUserProfile, logout, type UserProfile } from '@hk/core'
import SystemSidebar from './SystemSidebar.vue'

const route = useRoute()
const profile = ref<UserProfile | null>(getUserProfile())

const pageTitle = computed(() => (route.meta.title as string) || '系统工作台')
const pageDescription = computed(() => (route.meta.description as string) || '统一管理系统基础数据、权限配置与审计日志。')
const displayName = computed(() => profile.value?.nickName || profile.value?.userName || '系统管理员')

function getAuthLoginUrl() {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
  return `${authAppOrigin.replace(/\/$/, '')}/login`
}

async function handleLogout() {
  await logout()
  window.location.href = getAuthLoginUrl()
}

onMounted(() => {
  profile.value = getUserProfile()
})
</script>

<template>
  <div class="system-layout">
    <SystemSidebar />

    <section class="system-main">
      <header class="system-header">
        <div>
          <p class="system-eyebrow">{{ runtimeEnv.appEnv }} 环境</p>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageDescription }}</p>
        </div>

        <div class="system-header__actions">
          <div class="system-user">
            <span class="system-user__avatar">{{ displayName.slice(0, 1) }}</span>
            <div>
              <strong>{{ displayName }}</strong>
              <small>系统账号</small>
            </div>
          </div>
          <button type="button" class="system-logout" @click="handleLogout">退出登录</button>
        </div>
      </header>

      <main class="system-content">
        <RouterView v-slot="{ Component }">
          <Transition name="system-page" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </Transition>
        </RouterView>
      </main>
    </section>
  </div>
</template>

<style scoped>
.system-layout {
  min-height: 100vh;
  display: flex;
  background:
    radial-gradient(circle at 86% 8%, rgba(34, 197, 94, 0.15), transparent 30%),
    linear-gradient(180deg, #f8fbff 0%, #eef4f7 100%);
}

.system-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.system-header {
  min-height: 92px;
  padding: 22px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  backdrop-filter: blur(16px);
}

.system-header h1 {
  margin: 0;
  color: #0f172a;
  font-size: 26px;
}

.system-header p {
  margin: 8px 0 0;
  color: #64748b;
  line-height: 1.7;
}

.system-eyebrow {
  margin: 0 0 8px;
  color: #16a34a;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.system-header__actions,
.system-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.system-user {
  padding: 8px 12px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 18px;
  background: #fff;
}

.system-user__avatar {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: #dcfce7;
  color: #15803d;
  font-weight: 900;
}

.system-user strong,
.system-user small {
  display: block;
}

.system-user small {
  margin-top: 2px;
  color: #94a3b8;
}

.system-logout {
  border: 0;
  border-radius: 16px;
  padding: 12px 16px;
  background: #0f172a;
  color: #fff;
  font-weight: 800;
  cursor: pointer;
}

.system-content {
  flex: 1;
  min-width: 0;
  overflow: auto;
  padding: 26px 30px;
}

.system-content :deep(.hk-page) {
  min-height: auto;
  padding: 0;
  background: transparent;
}

.system-content :deep(.hk-shell) {
  max-width: none;
  margin: 0;
}

.system-content :deep(.hk-hero) {
  display: none;
}

.system-content :deep(.hk-shell > section) {
  margin-top: 0 !important;
}

.system-content :deep(.hk-panel) {
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.07);
}

.system-content :deep([class$="-toolbar"]),
.system-content :deep(.filters) {
  grid-template-columns: repeat(auto-fit, minmax(150px, 180px)) !important;
  gap: 12px !important;
  align-items: end;
}

.system-content :deep([class$="-field"]),
.system-content :deep(.filters-field) {
  gap: 6px !important;
  min-width: 0 !important;
  max-width: 180px;
}

.system-content :deep([class$="-field"] span),
.system-content :deep(.filters-field span) {
  font-size: 12px !important;
}

.system-content :deep([class$="-field"] input),
.system-content :deep([class$="-field"] select),
.system-content :deep(.filters-field input),
.system-content :deep(.filters-field select) {
  min-height: 34px !important;
  height: 34px !important;
  padding: 6px 10px !important;
  border-radius: 10px !important;
  font-size: 13px !important;
}

.system-content :deep([class$="-actions"]),
.system-content :deep(.filters-actions) {
  gap: 8px !important;
}

.system-content :deep([class$="-btn"]) {
  min-height: 34px !important;
  padding: 0 12px !important;
  border-radius: 10px !important;
  font-size: 13px !important;
}

.system-page-enter-active,
.system-page-leave-active {
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.system-page-enter-from,
.system-page-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 960px) {
  .system-layout,
  .system-header {
    flex-direction: column;
  }

  .system-header {
    align-items: stretch;
  }

  .system-header__actions {
    justify-content: space-between;
  }
}
</style>
