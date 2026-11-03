<script lang="ts" setup>
import WorkspaceAppearanceMenu from './WorkspaceAppearanceMenu.vue'
import WorkspaceUserMenu from './WorkspaceUserMenu.vue'
import WorkspacePageSearch from './WorkspacePageSearch.vue'
import type {PermissionMenu, PermissionSystem} from '@hk/core'
import type {PermissionSidebarSearchItem} from './permission-sidebar'

const props = defineProps<{
  title: string
  userId?: string | number | null
  userAvatar?: string
  userLabel?: string
  userHref?: string
  searchSystem?: PermissionSystem
  searchMenus?: PermissionMenu[]
}>()

const emit = defineEmits<{
  logout: []
  selectPage: [item: PermissionSidebarSearchItem]
}>()
</script>

<template>
  <div class="hk-workspace-layout">
    <slot name="sidebar"/>
    <section class="hk-workspace-main">
      <header class="hk-workspace-header">
        <h1>{{ title }}</h1>
        <div class="hk-workspace-header__actions">
          <WorkspacePageSearch v-if="searchMenus" :menus="searchMenus" :system="searchSystem"
                               @select="emit('selectPage', $event)"/>
          <slot name="header-actions"/>
          <WorkspaceAppearanceMenu :user-id="props.userId"/>
          <WorkspaceUserMenu
              :user-avatar="props.userAvatar"
              :user-href="props.userHref"
              :user-label="props.userLabel"
              @logout="emit('logout')"
          />
        </div>
      </header>
      <slot name="tabs"/>
      <main class="hk-workspace-content">
        <slot/>
      </main>
    </section>
  </div>
</template>

<style scoped>
:global(html),
:global(body),
:global(#app) {
  width: 100%;
  height: 100%;
  min-height: 0;
  margin: 0;
  overflow: hidden;
}

.hk-workspace-layout {
  width: 100%;
  height: 100vh;
  height: 100dvh;
  min-height: 0;
  display: flex;
  overflow: hidden;
  background: var(--hk-bg-color);
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
}

.hk-workspace-main {
  min-width: 0;
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.hk-workspace-header {
  min-height: 76px;
  flex: 0 0 auto;
  box-sizing: border-box;
  padding: 12px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(16px);
}

.hk-workspace-header h1 {
  min-width: 0;
  margin: 0;
  overflow: hidden;
  color: #0f172a;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 0;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hk-workspace-header__actions {
  min-width: 0;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: nowrap;
}

.hk-workspace-content {
  min-width: 0;
  min-height: 0;
  flex: 1;
  box-sizing: border-box;
  display: flex;
  overflow: hidden;
  padding: 8px 12px;
}

.hk-workspace-content > :deep(*) {
  min-width: 0;
  min-height: 0;
  flex: 1 1 auto;
}

@media (max-width: 960px) {
  .hk-workspace-header {
    align-items: stretch;
  }
}
</style>
