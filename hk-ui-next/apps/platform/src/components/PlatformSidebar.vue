<script lang="ts" setup>
import {computed, reactive} from 'vue'
import type {FavoritePage, PermissionMenu, PermissionPage, PermissionSystem} from '@hk/core'
import PlatformIcon from './PlatformIcon.vue'
import PlatformFavorites from './PlatformFavorites.vue'
import PlatformPageSearch from './PlatformPageSearch.vue'
import type {PlatformPageSearchItem} from '../composables/usePlatformPageSearch'

const props = defineProps<{
  systems: PermissionSystem[]
  selectedSystemId: string
  selectedPageId: string
  menus: PermissionMenu[]
  favorites: readonly FavoritePage[]
  favoritesLoading?: boolean
}>()

const emit = defineEmits<{
  selectSystem: [systemId: string | number]
  selectPage: [menu: PermissionMenu, page: PermissionPage]
  selectFavorite: [favorite: FavoritePage]
  favoriteContextmenu: [event: MouseEvent, favorite: FavoritePage]
}>()

const collapsed = defineModel<boolean>('collapsed', {default: false})
const collapsedMenus = reactive<Record<string, boolean>>({})
const selectedSystem = computed(() => props.systems.find(
    (item) => String(item.systemId) === props.selectedSystemId
))

interface SidebarMenu {
  menu: PermissionMenu
  depth: number
  pages: Array<{page: PermissionPage, depth: number}>
}

function flattenPages(pages: PermissionPage[], depth = 0): Array<{page: PermissionPage, depth: number}> {
  return pages.flatMap(page => [
    {page, depth},
    ...flattenPages(page.children || [], depth + 1)
  ])
}

function flattenMenus(menus: PermissionMenu[], depth = 0): SidebarMenu[] {
  return menus.flatMap(menu => [
    {menu, depth, pages: flattenPages(menu.pages || [])},
    ...flattenMenus(menu.children || [], depth + 1)
  ])
}

const visibleMenus = computed(() => flattenMenus(props.menus || []))

function isMenuCollapsed(menu: PermissionMenu) {
  return Boolean(collapsedMenus[String(menu.menuId)])
}

function toggleMenu(menu: PermissionMenu) {
  const key = String(menu.menuId)
  collapsedMenus[key] = !collapsedMenus[key]
}

function selectSearchResult(item: PlatformPageSearchItem) {
  collapsedMenus[String(item.menu.menuId)] = false
  emit('selectPage', item.menu, item.page)
}

function emitFavoriteContextmenu(event: MouseEvent, favorite: FavoritePage) {
  emit('favoriteContextmenu', event, favorite)
}

function emitPageContextmenu(event: MouseEvent, menu: PermissionMenu, page: PermissionPage) {
  if (!selectedSystem.value) return
  emit('favoriteContextmenu', event, {
    favoriteId: '',
    systemId: selectedSystem.value.systemId,
    systemName: selectedSystem.value.name,
    systemType: '1',
    menuId: menu.menuId,
    menuName: menu.name,
    pageId: page.pageId,
    pageName: page.name
  })
}
</script>

<template>
  <aside :class="{'is-collapsed': collapsed}" class="platform-sidebar">
    <div class="platform-sidebar__header">
      <span v-if="collapsed" class="platform-sidebar__mark">HK</span>
      <p v-else class="platform-sidebar__system-name">{{ selectedSystem?.name || '业务管理平台' }}</p>
      <button
          :aria-label="collapsed ? '展开左侧菜单' : '收拢左侧菜单'"
          :title="collapsed ? '展开左侧菜单' : '收拢左侧菜单'"
          class="platform-sidebar__collapse"
          type="button"
          @click="collapsed = !collapsed"
      >
        <span
            :class="{'is-collapsed': collapsed}"
            aria-hidden="true"
            class="platform-sidebar__collapse-icon"
        >
          <svg viewBox="0 0 24 24">
            <path d="m15 18-6-6 6-6"/>
          </svg>
        </span>
      </button>
    </div>

    <PlatformPageSearch
        :collapsed="collapsed"
        :menus="menus"
        :system="selectedSystem"
        @select="selectSearchResult"
    />

    <nav aria-label="业务菜单" class="platform-sidebar__nav">
      <PlatformFavorites
          :collapsed="collapsed"
          :favorites="favorites"
          :loading="favoritesLoading"
          :selected-system-id="selectedSystemId"
          @contextmenu="emitFavoriteContextmenu"
          @select="emit('selectFavorite', $event)"
      />
      <section
          v-for="entry in visibleMenus"
          :key="entry.menu.menuId"
          :style="{ '--platform-menu-depth': entry.depth }"
          class="platform-menu"
      >
        <button
            :aria-expanded="!isMenuCollapsed(entry.menu)"
            :title="collapsed ? entry.menu.name : undefined"
            class="platform-menu__trigger"
            type="button"
            @click="toggleMenu(entry.menu)"
        >
          <PlatformIcon :value="entry.menu.icon || entry.menu.path || entry.menu.name"/>
          <span class="platform-menu__title">{{ entry.menu.name }}</span>
          <span
              :class="{'is-collapsed': isMenuCollapsed(entry.menu)}"
              aria-hidden="true"
              class="platform-menu__chevron"
          >
            <svg viewBox="0 0 24 24">
              <path d="m6 9 6 6 6-6"/>
            </svg>
          </span>
        </button>

        <Transition name="platform-submenu">
          <div v-show="!isMenuCollapsed(entry.menu)" class="platform-menu__pages">
            <button
                v-for="item in entry.pages"
                :key="item.page.pageId"
                :class="{'is-active': String(item.page.pageId) === selectedPageId}"
                :style="{ '--platform-page-depth': item.depth }"
                :title="collapsed ? item.page.name : undefined"
                class="platform-page-link"
                type="button"
                @click="emit('selectPage', entry.menu, item.page)"
                @contextmenu.prevent.stop="emitPageContextmenu($event, entry.menu, item.page)"
            >
              <PlatformIcon :value="item.page.icon || item.page.path || item.page.name" class="platform-page-link__icon"/>
              <span class="platform-page-link__text">{{ item.page.name }}</span>
            </button>
          </div>
        </Transition>
      </section>
      <p v-if="!menus.length" class="platform-sidebar__empty">暂无可访问页面</p>
    </nav>

    <div aria-label="可访问系统" class="platform-systems">
      <button
          v-for="system in systems"
          :key="system.systemId"
          :class="{'is-active': String(system.systemId) === selectedSystemId}"
          :title="system.name"
          type="button"
          @click="emit('selectSystem', system.systemId)"
      >
        <PlatformIcon :value="system.icon || system.code || system.name"/>
        <small>{{ system.code }}</small>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.platform-sidebar {
  flex: 0 0 278px;
  width: 278px;
  height: 100vh;
  height: 100dvh;
  min-height: 100vh;
  min-height: 100dvh;
  max-height: 100vh;
  max-height: 100dvh;
  align-self: stretch;
  padding: 18px 16px 22px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow: hidden;
  background: radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%),
  linear-gradient(180deg, #07111f 0%, #0b1726 62%, #111827 100%);
  color: #dbeafe;
  box-shadow: 18px 0 45px rgba(15, 23, 42, 0.16);
  transition: width 0.2s ease, flex-basis 0.2s ease, padding 0.2s ease;
}

.platform-sidebar__header {
  min-height: 48px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.1);
}

.platform-sidebar__system-name {
  min-width: 0;
  flex: 1;
  margin: 0;
  padding: 0 4px 8px 10px;
  overflow: hidden;
  color: #f8fafc;
  font-size: 20px;
  font-weight: 800;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-sidebar__mark {
  flex: 1;
  color: #fff;
  font-size: 15px;
  font-weight: 900;
  text-align: center;
}

.platform-sidebar__collapse {
  width: 32px;
  height: 32px;
  flex: 0 0 32px;
  display: grid;
  place-items: center;
  padding: 0;
  border: 1px solid rgba(226, 232, 240, 0.14);
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.06);
  color: #dbeafe;
  cursor: pointer;
}

.platform-sidebar__collapse-icon,
.platform-menu__chevron {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  line-height: 0;
}

.platform-sidebar__collapse-icon {
  transition: transform 0.18s ease;
}

.platform-sidebar__collapse-icon.is-collapsed {
  transform: rotate(180deg);
}

.platform-sidebar__collapse-icon svg,
.platform-menu__chevron svg {
  display: block;
  width: 16px;
  height: 16px;
  fill: none;
  stroke: currentColor;
  stroke-width: 2.2;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.platform-sidebar__collapse:hover,
.platform-menu__trigger:hover,
.platform-page-link:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.platform-sidebar__nav {
  min-height: 0;
  margin-right: -6px;
  padding-right: 6px;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(148, 163, 184, 0.42) transparent;
}

.platform-menu {
  display: grid;
  gap: 6px;
  margin-bottom: 10px;
}

.platform-menu__trigger {
  width: 100%;
  min-height: 46px;
  display: grid;
  grid-template-columns: 30px 1fr 18px;
  align-items: center;
  gap: 10px;
  padding: 0 10px 0 calc(10px + var(--platform-menu-depth, 0) * 14px);
  border: 0;
  border-radius: 14px;
  background: transparent;
  color: rgba(219, 234, 254, 0.9);
  cursor: pointer;
  text-align: left;
}

.platform-menu__title {
  min-width: 0;
  overflow: hidden;
  color: inherit;
  font-size: 16px;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-menu__chevron {
  justify-self: center;
  color: rgba(219, 234, 254, 0.62);
  transition: transform 0.18s ease;
}

.platform-menu__chevron.is-collapsed {
  transform: rotate(-90deg);
}

.platform-menu__pages {
  display: grid;
  gap: 4px;
  padding-left: 16px;
}

.platform-page-link {
  width: 100%;
  min-height: 38px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 10px 0 calc(10px + var(--platform-page-depth, 0) * 14px);
  border: 0;
  border-radius: 12px;
  background: transparent;
  color: rgba(219, 234, 254, 0.76);
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  text-align: left;
  transition: background 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.platform-page-link:hover {
  transform: translateX(2px);
}

.platform-page-link.is-active {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  box-shadow: inset 3px 0 0 #22c55e;
}

.platform-page-link__icon {
  flex: 0 0 auto;
  color: rgba(219, 234, 254, 0.68);
}

.platform-page-link:hover .platform-page-link__icon,
.platform-page-link.is-active .platform-page-link__icon {
  color: #bbf7d0;
}

.platform-page-link__text {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-sidebar__empty {
  margin: 8px 10px;
  color: rgba(219, 234, 254, 0.62);
  font-size: 13px;
}

.platform-systems {
  margin-top: auto;
  padding-top: 14px;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 7px;
  border-top: 1px solid rgba(226, 232, 240, 0.1);
}

.platform-systems button {
  min-width: 0;
  height: 52px;
  padding: 5px 3px;
  display: grid;
  place-items: center;
  border: 1px solid transparent;
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.06);
  color: rgba(219, 234, 254, 0.76);
  cursor: pointer;
}

.platform-systems button:hover,
.platform-systems button.is-active {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

.platform-systems button.is-active {
  border-color: rgba(74, 222, 128, 0.72);
}

.platform-systems small {
  max-width: 100%;
  overflow: hidden;
  font-size: 9px;
  text-overflow: ellipsis;
}

.platform-sidebar button:focus-visible {
  outline: 2px solid #38bdf8;
  outline-offset: 2px;
}

.platform-submenu-enter-active,
.platform-submenu-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.platform-submenu-enter-from,
.platform-submenu-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (prefers-reduced-motion: reduce) {
  .platform-sidebar,
  .platform-page-link,
  .platform-sidebar__collapse-icon,
  .platform-menu__chevron,
  .platform-submenu-enter-active,
  .platform-submenu-leave-active {
    transition: none;
  }

  .platform-page-link:hover,
  .platform-submenu-enter-from,
  .platform-submenu-leave-to {
    transform: none;
  }
}

@media (min-width: 961px) {
  .platform-sidebar.is-collapsed {
    flex-basis: 78px;
    width: 78px;
    padding-inline: 10px;
  }

  .platform-sidebar.is-collapsed .platform-sidebar__header {
    gap: 2px;
  }

  .platform-sidebar.is-collapsed .platform-sidebar__collapse {
    width: 28px;
    flex-basis: 28px;
  }

  .platform-sidebar.is-collapsed .platform-menu__trigger {
    grid-template-columns: 1fr;
    justify-items: center;
    padding-inline: 0;
  }

  .platform-sidebar.is-collapsed .platform-menu__title,
  .platform-sidebar.is-collapsed .platform-menu__chevron,
  .platform-sidebar.is-collapsed .platform-page-link__text,
  .platform-sidebar.is-collapsed .platform-systems small {
    display: none;
  }

  .platform-sidebar.is-collapsed .platform-menu__pages {
    padding-left: 0;
  }

  .platform-sidebar.is-collapsed .platform-page-link {
    justify-content: center;
    padding-inline: 0;
  }

  .platform-sidebar.is-collapsed .platform-systems {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 960px) {
  .platform-systems {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
