<script lang="ts" setup>
import {computed, onMounted, shallowRef, toRef, useTemplateRef, watch} from 'vue'
import {
  type FavoritePage,
  type FavoritePageContext,
  type PermissionMenu,
  type PermissionPage,
  type PermissionResource,
  type UserProfile,
  useTenantContext
} from '@hk/core'
import PlatformSidebar from './PlatformSidebar.vue'
import PlatformPageContextMenu from './PlatformPageContextMenu.vue'
import PlatformPageContent from './PlatformPageContent.vue'
import PlatformTenantSelect from './PlatformTenantSelect.vue'
import {type HistoryTab, HistoryTabs, WorkspaceLayout} from '@hk/ui'
import {usePlatformNavigation} from '../composables/usePlatformNavigation'
import {usePlatformHistoryTabs} from '../composables/usePlatformHistoryTabs'
import {usePlatformFavorites} from '../composables/usePlatformFavorites'
import {hasPageComponent} from '../../../shared/pageComponentRegistry'

const SIDEBAR_COLLAPSED_KEY = 'hk-platform-sidebar-collapsed'
const props = defineProps<{
  loading: boolean
  errorMessage: string
  profile: UserProfile | null
  permissionResource: PermissionResource | null
}>()

const emit = defineEmits<{ logout: [] }>()
const navigation = usePlatformNavigation(toRef(props, 'permissionResource'))
const sidebar = useTemplateRef<InstanceType<typeof PlatformSidebar>>('sidebar')
const tenantContext = useTenantContext()
const favorites = usePlatformFavorites()
const history = usePlatformHistoryTabs()
const showBlankPage = shallowRef(false)
const sidebarCollapsed = shallowRef(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === 'true')
const contextMenu = shallowRef({open: false, x: 0, y: 0, systemId: '', menuId: '', pageId: ''})
const pageTitle = computed(() => navigation.selectedItem.value?.page.name
    || navigation.selectedSystem.value?.name
    || '业务工作台')
const hasMappedPage = computed(() => Boolean(
    navigation.selectedItem.value && hasPageComponent(navigation.selectedItem.value.page)
))
const systemProfileHref = computed(() => `${(import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system').replace(/\/$/, '')}/profile/info`)
const selectedPageContextKey = computed(() => {
  const selectedItem = navigation.selectedItem.value
  if (!selectedItem) {
    return 'empty'
  }
  return [
    navigation.selectedSystem.value?.systemId,
    selectedItem.menu.menuId,
    selectedItem.page.pageId
  ].map(value => String(value || '')).join(':')
})

function isBrowserReload() {
  const entry = performance.getEntriesByType('navigation')[0] as PerformanceNavigationTiming | undefined
  return entry?.type === 'reload'
}

function handleTenantChange(tenantId: string | number) {
  if (tenantContext.selectTenant(tenantId)) {
    window.location.reload()
  }
}

function favoriteContext(): FavoritePageContext {
  return {
    systemId: contextMenu.value.systemId,
    menuId: contextMenu.value.menuId,
    pageId: contextMenu.value.pageId
  }
}

function openFavoriteContextMenu(event: MouseEvent, page: FavoritePage) {
  contextMenu.value = {
    open: true,
    x: Math.max(8, Math.min(event.clientX, window.innerWidth - 184)),
    y: Math.max(8, Math.min(event.clientY, window.innerHeight - 52)),
    systemId: String(page.systemId),
    menuId: String(page.menuId),
    pageId: String(page.pageId)
  }
}

function closeFavoriteContextMenu() {
  contextMenu.value = {...contextMenu.value, open: false}
}

async function toggleFavorite() {
  try {
    await favorites.toggleFavorite(favoriteContext())
  } finally {
    closeFavoriteContextMenu()
  }
}

function selectFavorite(favorite: FavoritePage) {
  showBlankPage.value = false
  navigation.selectPageContext(favorite.systemId, favorite.menuId, favorite.pageId)
  history.openPage({
    systemId: favorite.systemId,
    menuId: favorite.menuId,
    pageId: favorite.pageId,
    title: favorite.pageName
  })
}

function selectPage(menu: PermissionMenu, page: PermissionPage) {
  showBlankPage.value = false
  navigation.selectPage(menu, page)
  history.openPage({
    systemId: navigation.selectedSystem.value?.systemId || '',
    menuId: menu.menuId,
    pageId: page.pageId,
    title: page.name
  })
}

function selectTab(tab: HistoryTab) {
  showBlankPage.value = false
  const [systemId, menuId, pageId] = String(tab.key || '').split(':')
  navigation.selectPageContext(systemId, menuId, pageId)
  history.activate(tab)
}

function closeTab(tab: HistoryTab) {
  history.removeTab(tab.id)
  if (tab.id === history.activeId.value) {
    const replacement = history.tabs.value.at(-1)
    if (replacement) {
      selectTab(replacement)
      return
    }

    // The last tab was closed: leave the closed page and show the platform
    // home state without selecting a page that would be remembered again.
    showBlankPage.value = true
  }
}

function handleTabAction(action: 'refresh' | 'close-current' | 'close-others' | 'close-all', tab?: HistoryTab) {
  if (action === 'close-current' && tab) {
    closeTab(tab)
  } else if (action === 'close-others' && tab) {
    history.retainTab(tab.id)
    history.activate(tab)
  } else if (action === 'close-all') {
    history.clearTabs();
    showBlankPage.value = true
  }
}

function handleSystemChange(systemId: string | number) {
  showBlankPage.value = false
  history.clearTabs()
  navigation.selectSystem(systemId)
}

function handleHistoryHome() {
  const systemId = navigation.selectedSystem.value?.systemId
  if (systemId == null) {
    return
  }
  showBlankPage.value = false
  navigation.selectSystem(systemId)
}

watch(sidebarCollapsed, (collapsed) => {
  localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(collapsed))
})

watch(() => navigation.selectedItem.value, (item) => {
  if (!item || showBlankPage.value) {
    return
  }
  history.openPage({
    systemId: navigation.selectedSystem.value?.systemId || '',
    menuId: item.menu.menuId,
    pageId: item.page.pageId,
    title: item.page.name
  })
}, {flush: 'post'})

onMounted(() => {
  if (isBrowserReload()) {
    history.clearTabs()
  }
  const item = navigation.selectedItem.value
  if (item) {
    // 刷新只清理历史标签，当前已授权路由作为本次访问重新打开。
    history.openPage({
      systemId: item.system.systemId,
      menuId: item.menu.menuId,
      pageId: item.page.pageId,
      title: item.page.name
    })
  }
  void tenantContext.loadTenants().catch(() => undefined)
  void favorites.loadFavorites().catch(() => undefined)
})
</script>

<template>
  <WorkspaceLayout
      :title="pageTitle"
      :user-avatar="profile?.avatar"
      :user-href="systemProfileHref"
      :user-id="profile?.id"
      :user-label="profile?.nickName || profile?.userName || '用户'"
      :search-menus="navigation.menus.value"
      :search-system="navigation.selectedSystem.value"
      @select-page="sidebar?.selectSearchResult($event)"
      @logout="emit('logout')"
  >
    <template #sidebar>
      <PlatformSidebar
          ref="sidebar"
          v-model:collapsed="sidebarCollapsed"
          :favorites="favorites.favorites.value"
          :favorites-loading="favorites.loading.value"
          :menus="navigation.menus.value"
          :selected-page-id="navigation.selectedPageId.value"
          :selected-system-id="navigation.selectedSystemId.value"
          :systems="navigation.systems.value"
          @select-page="selectPage"
          @favorite-contextmenu="openFavoriteContextMenu"
          @select-favorite="selectFavorite"
          @select-system="handleSystemChange"
      />
    </template>
    <template #header-actions>
      <PlatformTenantSelect
          :error-message="tenantContext.errorMessage.value"
          :loading="tenantContext.loading.value"
          :model-value="tenantContext.currentTenantId.value"
          :tenants="tenantContext.tenants.value"
          @change="handleTenantChange"
      />
    </template>
    <template #tabs>
      <HistoryTabs
          :active-id="history.activeId.value"
          :tabs="history.tabs.value"
          @action="handleTabAction"
          @close="closeTab"
          @home="handleHistoryHome"
          @select="selectTab"
      />
    </template>
    <div class="platform-content">
      <div v-if="loading" aria-live="polite" class="platform-state platform-state--loading">
        <span></span><span></span><span></span>
      </div>
      <p v-else-if="errorMessage" class="platform-state is-error">{{ errorMessage }}</p>
      <PlatformPageContent
          v-if="!showBlankPage && navigation.selectedItem.value && hasMappedPage"
          :key="selectedPageContextKey"
          :menu-id="navigation.selectedItem.value.menu.menuId"
          :page="navigation.selectedItem.value.page"
          :system-id="navigation.selectedSystem.value?.systemId"
      />
      <section v-else-if="!showBlankPage && navigation.selectedItem.value" class="platform-page">
        <header class="platform-page__header">
          <div>
            <p>{{ navigation.selectedItem.value.menu.name }}</p>
            <h2>{{ navigation.selectedItem.value.page.name }}</h2>
          </div>
          <span>{{ navigation.selectedSystem.value?.name }}</span>
        </header>
        <div class="platform-page__body">
          <PlatformPageContent
              :key="selectedPageContextKey"
              :menu-id="navigation.selectedItem.value.menu.menuId"
              :page="navigation.selectedItem.value.page"
              :system-id="navigation.selectedSystem.value?.systemId"
          />
        </div>
      </section>
      <p v-else-if="showBlankPage || navigation.pageEntries.value.length" class="platform-state">
        请选择左侧菜单或点击首页打开页面</p>
      <p v-else class="platform-state">当前账号没有可访问的业务页面</p>
    </div>
    <PlatformPageContextMenu
        :favorited="Boolean(favorites.findFavorite(favoriteContext()))"
        :loading="Boolean(favorites.mutatingKey.value)"
        :open="contextMenu.open"
        :x="contextMenu.x"
        :y="contextMenu.y"
        @action="toggleFavorite"
        @close="closeFavoriteContextMenu"
    />
  </WorkspaceLayout>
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

.platform-layout {
  width: 100%;
  height: 100vh;
  height: 100dvh;
  min-height: 0;
  box-sizing: border-box;
  display: flex;
  overflow: hidden;
  background: var(--hk-bg-color, #f4f8fc);
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
}

.platform-main {
  min-width: 0;
  min-height: 0;
  flex: 1;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.platform-header {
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

.platform-header h1 {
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

.platform-header__actions {
  min-width: 0;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}


.platform-content {
  width: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1;
  box-sizing: border-box;
  display: flex;
  overflow: hidden;
  padding: 0;
}

.platform-page,
.platform-state {
  width: 100%;
  min-width: 0;
  min-height: 0;
  box-sizing: border-box;
  margin: 0;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.07);
}

.platform-page {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.platform-content > :deep(.platform-page-content__view) {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1 1 auto;
}

.platform-page__header {
  min-height: 72px;
  padding: 16px 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.platform-page__header p {
  margin: 0 0 4px;
  color: #16a34a;
  font-size: 12px;
  font-weight: 800;
}

.platform-page__header h2 {
  margin: 0;
  color: #0f172a;
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 0;
}

.platform-page__header > span {
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
}

.platform-page__body {
  min-height: 0;
  flex: 1;
  padding: 24px;
  overflow: auto;
  color: #475569;
}

.platform-page__body p {
  margin: 0;
}

.platform-state {
  align-self: flex-start;
  padding: 18px;
  color: #475569;
  font-size: 14px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.platform-state.is-error {
  background: #fff6f7;
  color: #b4233b;
}

.platform-state--loading {
  display: grid;
  gap: 10px;
}

.platform-state--loading span {
  height: 12px;
  border-radius: 6px;
  background: #e7eef3;
}

.platform-state--loading span:nth-child(1) {
  width: 34%;
}

.platform-state--loading span:nth-child(2) {
  width: 68%;
}

.platform-state--loading span:nth-child(3) {
  width: 52%;
}

@media (prefers-reduced-motion: reduce) {
  .platform-sidebar {
    transition: none;
  }
}

@media (max-width: 960px) {
  .platform-header {
    padding-inline: 20px;
  }

  .platform-header__actions {
    flex: 0 1 390px;
  }

  .platform-content {
    padding: 16px 20px;
  }
}

@media (max-width: 760px) {
  .platform-header {
    min-height: 126px;
    padding-inline: 16px;
    align-items: stretch;
    flex-direction: column;
    justify-content: center;
  }

  .platform-header__actions {
    width: 100%;
    flex: 0 0 auto;
  }

  .platform-page__header {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
