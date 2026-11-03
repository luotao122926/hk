<script lang="ts" setup>
import {computed, provide, reactive, shallowRef, useTemplateRef, watch} from 'vue'
import {RouterView, useRoute} from 'vue-router'
import {getPermissionContext, getUserProfile, usePagePermissions} from '@hk/core'
import {logout} from '@hk/core/auth'
import PermissionSidebar from './PermissionSidebar.vue'
import SystemHistoryTabs from './SystemHistoryTabs.vue'
import {clearSystemHistoryTabs, getSystemHistoryTabId} from '../composables/useSystemHistoryTabs'
import {vSystemTableTruncate} from '../directives/systemTableTruncate'
import {vSystemTableLayout} from '../directives/systemTableLayout'
import {vSystemTableSort} from '../directives/systemTableSort'
import {vSystemColumnAccess} from '../directives/systemColumnAccess'
import {SYSTEM_BUTTON_ACCESS_KEY, vSystemButtonAccess} from '../directives/systemButtonAccess'
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess'
import {resolveAssociationColumnCodes} from '../composables/systemAssociationColumns'
import {WorkspaceLayout} from '@hk/ui'
import {usePermissionNavigation} from '../composables/usePermissionNavigation'

const SIDEBAR_COLLAPSED_KEY = 'hk-system-sidebar-collapsed'
const route = useRoute()
const permissionNavigation = usePermissionNavigation()
const sidebar = useTemplateRef<InstanceType<typeof PermissionSidebar>>('sidebar')
const profile = getUserProfile()
const profileHref = `${import.meta.env.BASE_URL.replace(/\/$/, '')}/profile/info`
const pagePermissions = usePagePermissions()
const pageTitle = computed(() => (route.meta.title as string) || '系统工作台')
const sidebarCollapsed = shallowRef(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === 'true')
const routeViewVersions = reactive<Record<string, number>>({})
const routeViewKey = computed(() => {
  const tabId = getSystemHistoryTabId(route)
  return `${route.path}:${routeViewVersions[tabId] || 0}`
})
const showAssociationColumnsInTable = computed(() => ['buttons', 'columns'].includes(String(route.name || '')))
const associationColumnCodes = computed(() => resolveAssociationColumnCodes(
    pagePermissions.columns.value,
    route.name
))
const columnAccess = computed(() => ({
  columns: pagePermissions.columns.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.columnUnrestricted.value,
  showAssociationColumnsInTable: showAssociationColumnsInTable.value,
  associationColumnCodes: associationColumnCodes.value
}))
const buttonAccess = computed(() => ({
  buttonIds: pagePermissions.buttonIds.value,
  buttons: pagePermissions.buttons.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.unrestricted.value
}))
provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess)
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
  columns: pagePermissions.columns.value,
  columnCodes: pagePermissions.columnCodes.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.columnUnrestricted.value,
  showAssociationColumnsInTable: showAssociationColumnsInTable.value,
  associationColumnCodes: associationColumnCodes.value
})))

watch(
    () => route.fullPath,
    () => {
      const context = getPermissionContext()
      void pagePermissions.load({
        systemId: context.systemId == null ? undefined : String(context.systemId),
        menuId: context.menuId == null ? undefined : String(context.menuId),
        pageId: context.pageId == null ? undefined : String(context.pageId)
      })
    },
    {immediate: true}
)

watch(sidebarCollapsed, (collapsed) => {
  localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(collapsed))
})

function invalidateRouteViews(tabIds: string[]) {
  tabIds.forEach((tabId) => {
    routeViewVersions[tabId] = (routeViewVersions[tabId] || 0) + 1
  })
}

function handleTableSortChange(event: Event) {
  const table = event.target instanceof HTMLTableElement ? event.target : null
  const pageRoot = table?.closest<HTMLElement>('.hk-shell') || document.querySelector<HTMLElement>('.system-content')
  const searchButtons = Array.from(pageRoot?.querySelectorAll<HTMLButtonElement>('[data-button-name="查询"]') || [])
      .filter(button => !button.disabled && button.offsetParent !== null && button.getAttribute('aria-hidden') !== 'true')
  const precedingButtons = table
      ? searchButtons.filter(button => Boolean(button.compareDocumentPosition(table) & Node.DOCUMENT_POSITION_FOLLOWING))
      : searchButtons
  const searchButton = precedingButtons.at(-1) || searchButtons[0]
  if (searchButton) {
    searchButton.click()
    return
  }
  invalidateRouteViews([getSystemHistoryTabId(route)])
}

function getAuthLoginUrl() {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
  return `${authAppOrigin.replace(/\/$/, '')}/login`
}

async function handleLogout() {
  try {
    await logout()
  } finally {
    clearSystemHistoryTabs()
    window.location.replace(getAuthLoginUrl())
  }
}

</script>

<template>
  <WorkspaceLayout
      :title="pageTitle"
      :user-avatar="profile?.avatar"
      :user-href="profileHref"
      :user-id="profile?.id"
      :user-label="profile?.nickName || profile?.userName || '用户'"
      :search-menus="permissionNavigation.menus.value"
      :search-system="permissionNavigation.selectedSystem.value"
      @select-page="sidebar?.selectSearchResult($event)"
      @logout="handleLogout"
  >
    <template #sidebar>
      <PermissionSidebar ref="sidebar" v-model:collapsed="sidebarCollapsed" :navigation="permissionNavigation"/>
    </template>
    <template #tabs>
      <SystemHistoryTabs @invalidate="invalidateRouteViews"/>
    </template>
    <main v-system-button-access="buttonAccess" v-system-column-access="columnAccess" v-system-table-layout
          v-system-table-sort v-system-table-truncate class="system-content"
          @system-table-sort-change="handleTableSortChange">
      <RouterView v-slot="{ Component }">
        <Transition mode="out-in" name="system-page">
          <KeepAlive :max="50">
            <component :is="Component" :key="routeViewKey"/>
          </KeepAlive>
        </Transition>
      </RouterView>
    </main>
  </WorkspaceLayout>
</template>

<style scoped>
.system-layout {
  height: 100vh;
  height: 100dvh;
  min-height: 0;
  display: flex;
  overflow: hidden;
  background: var(--hk-bg-color, #f4f8fc);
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
  min-height: 76px;
  padding: 12px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  backdrop-filter: blur(16px);
}

.system-header > div:first-child {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.system-header h1 {
  margin: 0;
  color: #0f172a;
  font-size: 24px;
  white-space: nowrap;
}

.system-header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.5;
}

.system-eyebrow {
  margin: 0;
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
  min-width: 0;
}

.system-content {
  flex: 1;
  min-height: 0;
  min-width: 0;
  display: flex;
  overflow: hidden;
  padding: 8px 12px;
}

.system-content :deep(.hk-page) {
  width: 100%;
  height: 100%;
  min-height: 0;
  min-width: 0;
  flex: 1 1 auto;
  display: flex;
  overflow: auto;
  padding: 0;
  background: transparent;
}

.system-content :deep(.hk-page:has(.system-pagination)),
.system-content :deep(.hk-page:has(.roles-workspace)) {
  overflow: hidden;
}

.system-content :deep(.hk-shell) {
  width: 100%;
  height: 100%;
  min-height: 0;
  min-width: 0;
  flex: 1 1 auto;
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
  height: 100%;
  min-height: 0;
  min-width: 0;
  flex: 1 1 auto;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.system-content :deep(.hk-shell > section:last-child > :first-child) {
  min-height: 0;
  min-width: 0;
  flex: 1 1 auto;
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

  .system-header > div:first-child {
    align-items: flex-start;
    flex-direction: column;
    gap: 4px;
  }

  .system-header__actions {
    justify-content: space-between;
  }
}
</style>
