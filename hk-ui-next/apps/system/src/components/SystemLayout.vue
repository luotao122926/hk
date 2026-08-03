<script lang="ts" setup>
import {computed} from 'vue'
import {RouterView, useRoute} from 'vue-router'
import {runtimeEnv} from '@hk/config'
import {logout} from '@hk/core'
import PermissionSidebar from './PermissionSidebar.vue'
import {vSystemTableTruncate} from '../directives/systemTableTruncate'

const route = useRoute()
const pageTitle = computed(() => (route.meta.title as string) || '系统工作台')
const pageDescription = computed(() => (route.meta.description as string) || '统一管理系统基础数据、权限配置与审计日志。')

function getAuthLoginUrl() {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
  return `${authAppOrigin.replace(/\/$/, '')}/login`
}

async function handleLogout() {
  try {
    await logout()
  } finally {
    window.location.replace(getAuthLoginUrl())
  }
}

</script>

<template>
  <div class="system-layout">
    <PermissionSidebar/>

    <section class="system-main">
      <header class="system-header">
        <div>
          <p class="system-eyebrow">{{ runtimeEnv.appEnv }} 环境</p>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageDescription }}</p>
        </div>

        <div class="system-header__actions">
          <button class="system-logout" type="button" @click="handleLogout">退出登录</button>
        </div>
      </header>

      <main v-system-table-truncate class="system-content">
        <RouterView v-slot="{ Component }">
          <Transition mode="out-in" name="system-page">
            <component :is="Component" :key="route.fullPath"/>
          </Transition>
        </RouterView>
      </main>
    </section>
  </div>
</template>

<style scoped>
.system-layout {
  height: 100vh;
  height: 100dvh;
  min-height: 0;
  display: flex;
  overflow: hidden;
  background: radial-gradient(circle at 86% 8%, rgba(34, 197, 94, 0.15), transparent 30%),
  linear-gradient(180deg, #f8fbff 0%, #eef4f7 100%);
}

.system-main {
  flex: 1;
  min-height: 0;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.system-header {
  flex: 0 0 auto;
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

.system-header__actions {
  display: flex;
  align-items: center;
  gap: 12px;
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
  min-height: 0;
  min-width: 0;
  overflow: auto;
  padding: 26px 30px;
}

.system-content :deep(.hk-page) {
  min-height: 100%;
  display: flex;
  padding: 0;
  background: transparent;
}

.system-content :deep(.hk-shell) {
  flex: 1;
  min-height: 100%;
  display: flex;
  flex-direction: column;
  max-width: none;
  margin: 0;
}

.system-content :deep(.hk-hero) {
  display: none;
}

.system-content :deep(.hk-shell > section) {
  margin-top: 0 !important;
}

.system-content :deep(.hk-shell > section:last-child) {
  flex: 1;
  min-height: 100%;
}

.system-content :deep(.hk-panel) {
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.07);
}

.system-page-enter-active,
.system-page-leave-active {
  transition: opacity 0.2s ease,
  transform 0.2s ease;
}

.system-page-enter-from,
.system-page-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 960px) {
  .system-layout {
    height: auto;
    min-height: 100dvh;
    overflow: visible;
  }

  .system-layout,
  .system-header {
    flex-direction: column;
  }

  .system-main {
    overflow: visible;
  }

  .system-content {
    overflow: visible;
  }

  .system-header {
    align-items: stretch;
  }

  .system-header__actions {
    justify-content: space-between;
  }
}
</style>
