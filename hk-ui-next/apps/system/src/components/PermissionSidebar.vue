<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, reactive, shallowRef} from 'vue'
import {RouterLink, useRouter} from 'vue-router'
import type {FavoritePage} from '@hk/core'
import {usePermissionSidebarTree} from '@hk/ui'
import SystemIcon from './SystemIcon.vue'
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation'
import SystemFavoritePages from './SystemFavoritePages.vue'
import SystemPageContextMenu from './SystemPageContextMenu.vue'
import {useSystemFavorites} from '../composables/useSystemFavorites'
import SystemPageSearch from './SystemPageSearch.vue'
import type {SystemPageSearchItem} from '../composables/useSystemPageSearch'

const {menus, selectedSystem, isActive, load} = usePermissionNavigation()
const router = useRouter()
const collapsed = defineModel<boolean>('collapsed', {default: false})
const {
  favorites,
  loading: favoritesLoading,
  loadFavorites,
  findFavorite,
  addFavorite,
  removeFavorite,
  mutatingKey
} = useSystemFavorites()
const {
  visibleMenus,
  isMenuCollapsed,
  toggleMenu,
  isPageCollapsed,
  togglePage,
  expandSearchItem
} = usePermissionSidebarTree({menus, collapsed})
const contextMenu = reactive({open: false, x: 0, y: 0, systemId: '', menuId: '', pageId: ''})
const locatedPageId = shallowRef('')
let locateTimer: number | null = null

function pageContext(systemId: string | number, menuId: string | number, pageId: string | number) {
  return {systemId, menuId, pageId}
}

function isFavorite(systemId: string | number, menuId: string | number, pageId: string | number) {
  return Boolean(findFavorite(pageContext(systemId, menuId, pageId)))
}

function openPageContextMenu(event: MouseEvent, systemId: string | number, menuId: string | number, pageId: string | number) {
  event.preventDefault()
  const menuWidth = 190
  const menuHeight = 54
  contextMenu.x = Math.max(8, Math.min(event.clientX, window.innerWidth - menuWidth - 8))
  contextMenu.y = Math.max(8, Math.min(event.clientY, window.innerHeight - menuHeight - 8))
  contextMenu.systemId = String(systemId)
  contextMenu.menuId = String(menuId)
  contextMenu.pageId = String(pageId)
  contextMenu.open = true
}

function closePageContextMenu() {
  contextMenu.open = false
}

function currentContext() {
  return pageContext(contextMenu.systemId, contextMenu.menuId, contextMenu.pageId)
}

async function toggleFavoriteFromContext() {
  const context = currentContext()
  try {
    if (isFavorite(context.systemId, context.menuId, context.pageId)) {
      await removeFavorite(context)
    } else {
      await addFavorite(context)
    }
    closePageContextMenu()
  } catch {
    return
  }
}

function handleFavoriteContextMenu(event: MouseEvent, favorite: FavoritePage) {
  openPageContextMenu(event, favorite.systemId, favorite.menuId, favorite.pageId)
}

async function selectSearchResult(item: SystemPageSearchItem) {
  expandSearchItem(item)
  locatedPageId.value = String(item.page.pageId)
  await router.push(permissionPageLocation(item))
  await nextTick()
  const target = Array.from(document.querySelectorAll<HTMLElement>('[data-page-id]')).find(element =>
      element.dataset.menuId === String(item.menu.menuId)
      && element.dataset.pageId === String(item.page.pageId)
  )
  target?.scrollIntoView({behavior: 'smooth', block: 'center'})
  if (locateTimer !== null) window.clearTimeout(locateTimer)
  locateTimer = window.setTimeout(() => {
    locatedPageId.value = ''
    locateTimer = null
  }, 1600)
}

const visibleFavorites = computed(() => favorites.value.filter((item) =>
    String(item.systemId) === String(selectedSystem.value?.systemId)
))

onMounted(() => {
  void Promise.allSettled([load(), loadFavorites()])
})

onBeforeUnmount(() => {
  if (locateTimer !== null) window.clearTimeout(locateTimer)
})
</script>

<template>
  <aside :class="{'is-collapsed': collapsed}" class="permission-sidebar">
    <div class="permission-sidebar__header">
      <span v-if="collapsed" class="permission-sidebar__mark">HK</span>
      <p v-else class="permission-sidebar__system-name">{{ selectedSystem?.name || '系统管理' }}</p>
      <button
          :aria-label="collapsed ? '展开左侧菜单' : '收拢左侧菜单'"
          :title="collapsed ? '展开左侧菜单' : '收拢左侧菜单'"
          class="permission-sidebar__collapse"
          type="button"
          @click="collapsed = !collapsed"
      >
        <span aria-hidden="true">{{ collapsed ? '›' : '‹' }}</span>
      </button>
    </div>

    <SystemPageSearch
        :collapsed="collapsed"
        :menus="menus"
        :system="selectedSystem"
        @select="selectSearchResult"
    />

    <nav aria-label="系统菜单" class="permission-sidebar__nav">
      <SystemFavoritePages
          :collapsed="collapsed"
          :favorites="visibleFavorites"
          :loading="favoritesLoading"
          @contextmenu="handleFavoriteContextMenu"
      />
      <section
          v-for="entry in visibleMenus"
          :key="entry.menu.menuId"
          :style="{ '--permission-menu-depth': entry.depth }"
          class="permission-menu"
      >
        <button
            :aria-expanded="!isMenuCollapsed(entry.menu)"
            :title="collapsed ? entry.menu.name : undefined"
            class="permission-menu__trigger"
            type="button"
            @click="toggleMenu(entry.menu)"
        >
          <SystemIcon :value="entry.menu.icon || entry.menu.path || entry.menu.name" class="permission-menu__icon"/>
          <span class="permission-menu__title">{{ entry.menu.name }}</span>
          <span :class="{ 'is-collapsed': isMenuCollapsed(entry.menu) }" class="permission-menu__chevron">⌄</span>
        </button>

        <Transition name="permission-submenu">
          <div v-show="!collapsed && !isMenuCollapsed(entry.menu)" class="permission-menu__pages">
            <div
                v-for="item in entry.pages"
                :key="item.page.pageId"
                :class="{
                  'permission-page-row--child': item.depth > 0,
                  'permission-page-row--located': locatedPageId === String(item.page.pageId)
                }"
                :data-menu-id="entry.menu.menuId"
                :data-page-id="item.page.pageId"
                :style="{ '--permission-page-depth': item.depth }"
                class="permission-page-row"
            >
              <RouterLink
                  :class="{
                'permission-page--active': isActive(item.page)
              }"
                  :title="collapsed ? item.page.name : undefined"
                  :to="permissionPageLocation({ system: selectedSystem!, menu: entry.menu, page: item.page })"
                  class="permission-page"
                  @contextmenu.prevent.stop="openPageContextMenu($event, selectedSystem!.systemId, entry.menu.menuId, item.page.pageId)"
              >
                <SystemIcon :value="item.page.icon || item.page.path || item.page.name" class="permission-page__icon"/>
                <span class="permission-page__text">{{ item.page.name }}</span>
              </RouterLink>
              <button
                  v-if="item.hasChildren"
                  :aria-expanded="!isPageCollapsed(item.page)"
                  :aria-label="isPageCollapsed(item.page) ? `展开${item.page.name}` : `收拢${item.page.name}`"
                  :title="isPageCollapsed(item.page) ? '展开子页面' : '收拢子页面'"
                  class="permission-page__toggle"
                  type="button"
                  @click="togglePage(item.page)"
              >
                <span :class="{ 'is-collapsed': isPageCollapsed(item.page) }" aria-hidden="true">⌄</span>
              </button>
            </div>
          </div>
        </Transition>
      </section>
      <p v-if="!visibleMenus.length" class="permission-sidebar__empty">暂无可访问页面</p>
    </nav>
  </aside>

  <SystemPageContextMenu
      :favorited="isFavorite(contextMenu.systemId, contextMenu.menuId, contextMenu.pageId)"
      :loading="mutatingKey === `${contextMenu.systemId}:${contextMenu.menuId}:${contextMenu.pageId}`"
      :open="contextMenu.open"
      :x="contextMenu.x"
      :y="contextMenu.y"
      @action="toggleFavoriteFromContext"
      @close="closePageContextMenu"
  />
</template>

<style scoped>
.permission-sidebar {
  flex: 0 0 278px;
  width: 278px;
  height: 100%;
  min-height: 0;
  max-height: none;
  padding: 18px 16px 22px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow: hidden;
  background: var(--hk-sidebar-bg, #07111f);
  color: var(--hk-sidebar-text, #dbeafe);
  box-shadow: 18px 0 45px rgba(15, 23, 42, 0.16);
  transition: width 0.2s ease, flex-basis 0.2s ease, padding 0.2s ease;
}

.permission-sidebar__header {
  min-height: 48px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid var(--hk-sidebar-border, rgba(226, 232, 240, .1));
}

.permission-sidebar__system-name {
  min-width: 0;
  flex: 1;
  margin: 0;
  padding: 0 4px 8px 10px;
  color: var(--hk-sidebar-text, #dbeafe);
  font-size: 20px;
  font-weight: 800;
  line-height: 1.35;
}

.permission-sidebar__mark {
  flex: 1;
  color: var(--hk-primary, #0788b5);
  font-size: 15px;
  font-weight: 900;
  text-align: center;
}

.permission-sidebar__collapse {
  width: 32px;
  height: 32px;
  flex: 0 0 32px;
  display: grid;
  place-items: center;
  padding: 0;
  border: 1px solid var(--hk-sidebar-border, rgba(226, 232, 240, .1));
  border-radius: 9px;
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .08));
  color: var(--hk-sidebar-text, #dbeafe);
  font-size: 22px;
  cursor: pointer;
}

.permission-sidebar__collapse:hover {
  background: var(--hk-sidebar-active, rgba(7, 136, 181, .14));
  color: var(--hk-primary, #0788b5);
}

.permission-sidebar__nav {
  min-height: 0;
  margin-right: -6px;
  padding-right: 6px;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(148, 163, 184, 0.42) transparent;
}

.permission-menu {
  display: grid;
  gap: 6px;
  margin-bottom: 10px;
}

.permission-menu__trigger {
  width: 100%;
  min-height: 46px !important;
  height: auto !important;
  display: grid;
  grid-template-columns: 30px 1fr 18px;
  align-items: center;
  gap: 10px;
  padding: 0 10px !important;
  border: 0;
  border-radius: 14px !important;
  background: transparent;
  color: var(--hk-sidebar-text, #dbeafe);
  cursor: pointer;
  text-align: left;
}

.permission-menu__trigger:hover {
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .08));
  color: var(--hk-primary, #0788b5);
}

.permission-menu__icon {
  font-size: 14px;
}

.permission-menu__title {
  min-width: 0;
  overflow: hidden;
  color: inherit;
  font-size: 16px;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.permission-menu__chevron {
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
  font-size: 16px;
  transition: transform 0.18s ease;
}

.permission-menu__chevron.is-collapsed {
  transform: rotate(-90deg);
}

.permission-menu__pages {
  display: grid;
  gap: 4px;
  padding-left: 16px;
}

.permission-page-row {
  min-width: 0;
  display: flex;
  align-items: center;
  margin-left: calc(var(--permission-page-depth, 0) * 18px);
}

.permission-page-row--located .permission-page {
  animation: permission-page-locate 1.6s ease;
}

@keyframes permission-page-locate {
  0%, 100% {
    box-shadow: inset 3px 0 0 var(--hk-primary, #0788b5);
  }
  35%, 70% {
    background: rgba(56, 189, 248, 0.22);
    box-shadow: inset 3px 0 0 #38bdf8, 0 0 0 2px rgba(56, 189, 248, 0.18);
  }
}

.permission-page {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 38px;
  padding: 0 10px 0 calc(10px + var(--permission-menu-depth, 0) * 14px);
  border-radius: 12px;
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
  font-size: 13px;
  font-weight: 700;
  text-decoration: none;
  transition: background 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.permission-page-row--child .permission-page {
  min-height: 34px;
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
  font-size: 12px;
}

.permission-page__toggle {
  width: 30px;
  min-width: 30px;
  height: 30px;
  flex: 0 0 30px;
  display: grid;
  place-items: center;
  padding: 0;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
  cursor: pointer;
}

.permission-page__toggle:hover {
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .08));
  color: var(--hk-primary, #0788b5);
}

.permission-page__toggle span {
  font-size: 15px;
  transition: transform 0.18s ease;
}

.permission-page__toggle span.is-collapsed {
  transform: rotate(-90deg);
}

.permission-page:hover {
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .08));
  color: var(--hk-primary, #0788b5);
  transform: translateX(2px);
}

.permission-page--active {
  background: var(--hk-sidebar-active, rgba(7, 136, 181, .14));
  color: var(--hk-primary, #0788b5);
  box-shadow: inset 3px 0 0 var(--hk-primary, #0788b5);
}

.permission-page:focus-visible,
.permission-page__toggle:focus-visible,
.permission-menu__trigger:focus-visible {
  outline: 2px solid #38bdf8;
  outline-offset: 2px;
}

.permission-page__icon {
  flex: 0 0 auto;
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
}

.permission-page__text {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.permission-page:hover .permission-page__icon,
.permission-page--active .permission-page__icon {
  color: var(--hk-primary, #0788b5);
}

.permission-sidebar__empty {
  margin: 8px 10px;
  color: var(--hk-sidebar-text-soft, rgba(219, 234, 254, .68));
  font-size: 13px;
}

.permission-submenu-enter-active,
.permission-submenu-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.permission-submenu-enter-from,
.permission-submenu-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (prefers-reduced-motion: reduce) {
  .permission-sidebar,
  .permission-page,
  .permission-menu__chevron,
  .permission-submenu-enter-active,
  .permission-submenu-leave-active {
    transition: none;
  }

  .permission-page:hover,
  .permission-submenu-enter-from,
  .permission-submenu-leave-to {
    transform: none;
  }

  .permission-page-row--located .permission-page {
    animation: none;
  }
}

@media (min-width: 961px) {
  .permission-sidebar.is-collapsed {
    flex-basis: 78px;
    width: 78px;
    padding-inline: 10px;
  }

  .permission-sidebar.is-collapsed .permission-sidebar__header {
    gap: 2px;
  }

  .permission-sidebar.is-collapsed .permission-sidebar__collapse {
    width: 28px;
    flex-basis: 28px;
  }

  .permission-sidebar.is-collapsed .permission-menu__trigger {
    grid-template-columns: 1fr;
    justify-items: center;
    padding-inline: 0 !important;
  }

  .permission-sidebar.is-collapsed .permission-menu__title,
  .permission-sidebar.is-collapsed .permission-menu__chevron,
  .permission-sidebar.is-collapsed .permission-page__text {
    display: none;
  }

  .permission-sidebar.is-collapsed .permission-menu__pages {
    padding-left: 0;
  }

  .permission-sidebar.is-collapsed .permission-page {
    justify-content: center;
    padding-inline: 0;
  }

  .permission-sidebar.is-collapsed .permission-page-row {
    margin-left: 0;
  }

  .permission-sidebar.is-collapsed .permission-page__toggle {
    display: none;
  }
}

@media (max-width: 960px) {
  .permission-sidebar {
    flex-basis: auto;
    width: 100%;
    height: auto;
    min-height: auto;
    max-height: none;
  }

  .permission-sidebar__collapse {
    display: none;
  }
}
</style>
