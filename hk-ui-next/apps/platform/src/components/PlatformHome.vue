<script setup lang="ts">
import { computed } from 'vue'
import { runtimeEnv } from '@hk/config'
import type { UserProfile } from '@hk/core'
import type { PlatformMenuItem } from '../types'
import PlatformSidebar from './PlatformSidebar.vue'

const props = defineProps<{
  loading: boolean
  errorMessage: string
  profile: UserProfile | null
}>()

const emit = defineEmits<{
  logout: []
}>()

const displayName = computed(() => props.profile?.nickName || props.profile?.userName || '平台用户')

const menus: PlatformMenuItem[] = [
  { key: 'home', title: '平台首页', description: '总览与快捷入口', icon: '⌂', active: true },
  { key: 'demand', title: '需求中心', description: '需求提交与协同', icon: '◇' },
  { key: 'item', title: '物料中心', description: '物料与产品资料', icon: '□' },
  { key: 'job', title: '任务中心', description: '调度任务与日志', icon: '◷' },
  { key: 'workspace', title: '个人工作台', description: '待办与常用功能', icon: '◉' }
]

const quickCards = [
  { title: '需求协同', value: '12', desc: '待处理需求', tone: 'teal' },
  { title: '任务调度', value: '8', desc: '今日运行任务', tone: 'blue' },
  { title: '资料维护', value: '36', desc: '基础资料入口', tone: 'amber' }
]

function handleMenuSelect(item: PlatformMenuItem) {
  if (item.key === 'home') {
    return
  }
  // Feature modules are routed by gateway/deployment paths later; keep current page stable for now.
}
</script>

<template>
  <div class="platform-layout">
    <PlatformSidebar :menus="menus" @select="handleMenuSelect" />

    <section class="platform-main">
      <header class="platform-header">
        <div>
          <p class="platform-eyebrow">{{ runtimeEnv.appEnv }} 环境</p>
          <h1>平台首页</h1>
          <p>统一入口、统一网关、统一工作台。这里承接平台账号的业务访问路径。</p>
        </div>

        <div class="platform-header__actions">
          <div class="platform-user">
            <span class="platform-user__avatar">{{ displayName.slice(0, 1) }}</span>
            <div>
              <strong>{{ loading ? '识别账号中...' : displayName }}</strong>
              <small>平台账号</small>
            </div>
          </div>
          <button type="button" class="platform-logout" @click="emit('logout')">退出登录</button>
        </div>
      </header>

      <main class="platform-content">
        <section class="platform-hero">
          <div>
            <p class="platform-eyebrow">HK Cloud Portal</p>
            <h2>欢迎进入华科业务平台</h2>
            <p>
              平台首页按照 demo 的管理台结构重构：左侧固定菜单，右侧聚合常用业务入口，
              后续可以继续挂载 demand、item、job 等微服务页面。
            </p>
          </div>
          <div class="platform-hero__badge">
            <strong>{{ runtimeEnv.gatewayOrigin }}</strong>
            <span>Gateway</span>
          </div>
        </section>

        <p v-if="errorMessage" class="platform-error">{{ errorMessage }}</p>

        <section class="platform-card-grid">
          <article
            v-for="card in quickCards"
            :key="card.title"
            class="platform-card"
            :class="`platform-card--${card.tone}`"
          >
            <span>{{ card.title }}</span>
            <strong>{{ card.value }}</strong>
            <p>{{ card.desc }}</p>
          </article>
        </section>

        <section class="platform-panel">
          <div>
            <p class="platform-eyebrow">快捷访问</p>
            <h3>平台服务入口</h3>
          </div>
          <div class="platform-shortcuts">
            <button type="button">需求填报</button>
            <button type="button">物料查询</button>
            <button type="button">任务日志</button>
            <button type="button">我的待办</button>
          </div>
        </section>
      </main>
    </section>
  </div>
</template>

<style scoped>
.platform-layout {
  min-height: 100vh;
  display: flex;
  background:
    radial-gradient(circle at 82% 8%, rgba(14, 165, 233, 0.16), transparent 30%),
    linear-gradient(180deg, #f8fbff 0%, #eef4f7 100%);
}

.platform-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.platform-header {
  min-height: 92px;
  padding: 22px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  background: rgba(255, 255, 255, 0.86);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  backdrop-filter: blur(16px);
}

.platform-header h1,
.platform-hero h2,
.platform-panel h3 {
  margin: 0;
  color: #0f172a;
}

.platform-header h1 {
  font-size: 26px;
}

.platform-header p,
.platform-hero p,
.platform-card p {
  margin: 8px 0 0;
  color: #64748b;
  line-height: 1.7;
}

.platform-eyebrow {
  margin: 0 0 8px;
  color: #0f766e;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.platform-header__actions,
.platform-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.platform-user {
  padding: 8px 12px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 18px;
  background: #fff;
}

.platform-user__avatar {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: #ccfbf1;
  color: #0f766e;
  font-weight: 900;
}

.platform-user strong,
.platform-user small {
  display: block;
}

.platform-user small {
  margin-top: 2px;
  color: #94a3b8;
}

.platform-logout {
  border: 0;
  border-radius: 16px;
  padding: 12px 16px;
  background: #0f172a;
  color: #fff;
  font-weight: 800;
  cursor: pointer;
}

.platform-content {
  flex: 1;
  padding: 28px 30px;
  display: grid;
  gap: 22px;
  align-content: start;
}

.platform-hero,
.platform-panel,
.platform-card {
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 22px 55px rgba(15, 23, 42, 0.08);
}

.platform-hero {
  padding: 28px;
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.platform-hero h2 {
  font-size: clamp(28px, 4vw, 42px);
}

.platform-hero__badge {
  min-width: 230px;
  align-self: stretch;
  display: grid;
  place-content: center;
  gap: 8px;
  padding: 22px;
  border-radius: 22px;
  background: linear-gradient(135deg, #0f766e, #0ea5e9);
  color: #fff;
  text-align: center;
}

.platform-hero__badge strong {
  word-break: break-all;
}

.platform-card-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.platform-card {
  padding: 22px;
}

.platform-card span {
  color: #64748b;
  font-weight: 700;
}

.platform-card strong {
  display: block;
  margin-top: 12px;
  font-size: 38px;
  color: #0f172a;
}

.platform-card--teal {
  background: linear-gradient(135deg, #ffffff 0%, #ecfdf5 100%);
}

.platform-card--blue {
  background: linear-gradient(135deg, #ffffff 0%, #eff6ff 100%);
}

.platform-card--amber {
  background: linear-gradient(135deg, #ffffff 0%, #fffbeb 100%);
}

.platform-panel {
  padding: 24px;
}

.platform-shortcuts {
  margin-top: 18px;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.platform-shortcuts button {
  border: 1px solid rgba(15, 118, 110, 0.18);
  border-radius: 16px;
  padding: 14px;
  background: #f8fafc;
  color: #0f172a;
  font-weight: 800;
  cursor: pointer;
}

.platform-error {
  margin: 0;
  border-radius: 16px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 14px 16px;
}

@media (max-width: 920px) {
  .platform-layout,
  .platform-header,
  .platform-hero {
    flex-direction: column;
  }

  .platform-header {
    align-items: stretch;
  }

  .platform-header__actions {
    justify-content: space-between;
  }

  .platform-card-grid,
  .platform-shortcuts {
    grid-template-columns: 1fr;
  }

  .platform-hero__badge {
    min-width: 0;
  }
}
</style>
