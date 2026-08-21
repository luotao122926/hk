<script lang="ts" setup>
import {computed, onMounted, reactive} from 'vue'
import {RouterLink} from 'vue-router'
import type {PermissionMenu, PermissionPage} from '@hk/core/permission'
import SystemIcon from './SystemIcon.vue'
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation'

const {menus, selectedSystem, isActive, load} = usePermissionNavigation()
const collapsed = defineModel<boolean>('collapsed', {default: false})
const collapsedMenus = reactive<Record<string, boolean>>({})
const collapsedPages = reactive<Record<string, boolean>>({})

interface SidebarPage {
  page: PermissionPage
  depth: number
  hasChildren: boolean
  ancestorIds: string[]
}

interface SidebarMenu {
  menu: PermissionMenu
  pages: SidebarPage[]
}

function orderPages(pages: PermissionPage[]) {
  const pageIds = new Set(pages.map(page => String(page.pageId)))
  const children = new Map<string, PermissionPage[]>()
  const roots: PermissionPage[] = []

  pages.forEach((page) => {
    const parentId = String(page.parentId || '0')
    if (parentId === '0' || !pageIds.has(parentId)) {
      roots.push(page)
      return
    }
    const siblings = children.get(parentId) || []
    siblings.push(page)
    children.set(parentId, siblings)
  })

  const result: SidebarPage[] = []
  const visited = new Set<string>()
  const append = (page: PermissionPage, depth: number, ancestorIds: string[]) => {
    const pageId = String(page.pageId)
    if (visited.has(pageId)) return
    visited.add(pageId)
    const pageChildren = children.get(pageId) || []
    result.push({page, depth, hasChildren: pageChildren.length > 0, ancestorIds})
    pageChildren.forEach(child => append(child, depth + 1, [...ancestorIds, pageId]))
  }

  roots.forEach(page => append(page, 0, []))
  pages.forEach(page => append(page, 0, []))
  return result
}

const visibleMenus = computed<SidebarMenu[]>(() => (menus.value || []).map(menu => ({
  menu,
  pages: orderPages(menu.pages || []).filter(item =>
      item.ancestorIds.every(ancestorId => !collapsedPages[ancestorId])
  )
})))

function menuKey(menu: PermissionMenu) {
  return String(menu.menuId)
}

function isMenuCollapsed(menu: PermissionMenu) {
  return Boolean(collapsedMenus[menuKey(menu)])
}

function toggleMenu(menu: PermissionMenu) {
  collapsedMenus[menuKey(menu)] = !isMenuCollapsed(menu)
}

function pageKey(page: PermissionPage) {
  return String(page.pageId)
}

function isPageCollapsed(page: PermissionPage) {
  return Boolean(collapsedPages[pageKey(page)])
}

function togglePage(page: PermissionPage) {
  collapsedPages[pageKey(page)] = !isPageCollapsed(page)
}

onMounted(() => load())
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

    <nav aria-label="系统菜单" class="permission-sidebar__nav">
      <section v-for="entry in visibleMenus" :key="entry.menu.menuId" class="permission-menu">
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
          <div v-show="!isMenuCollapsed(entry.menu)" class="permission-menu__pages">
            <div
                v-for="item in entry.pages"
                :key="item.page.pageId"
                :class="{ 'permission-page-row--child': item.depth > 0 }"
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
  background: radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%),
  linear-gradient(180deg, #07111f 0%, #0b1726 62%, #111827 100%);
  color: #dbeafe;
  box-shadow: 18px 0 45px rgba(15, 23, 42, 0.16);
  transition: width 0.2s ease, flex-basis 0.2s ease, padding 0.2s ease;
}

.permission-sidebar__header {
  min-height: 48px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.1);
}

.permission-sidebar__system-name {
  min-width: 0;
  flex: 1;
  margin: 0;
  padding: 0 4px 8px 10px;
  color: #f8fafc;
  font-size: 20px;
  font-weight: 800;
  line-height: 1.35;
}

.permission-sidebar__mark {
  flex: 1;
  color: #ffffff;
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
  border: 1px solid rgba(226, 232, 240, 0.14);
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.06);
  color: #dbeafe;
  font-size: 22px;
  cursor: pointer;
}

.permission-sidebar__collapse:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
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
  color: rgba(219, 234, 254, 0.9);
  cursor: pointer;
  text-align: left;
}

.permission-menu__trigger:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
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
  color: rgba(219, 234, 254, 0.62);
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

.permission-page {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 38px;
  padding: 0 10px;
  border-radius: 12px;
  color: rgba(219, 234, 254, 0.76);
  font-size: 13px;
  font-weight: 700;
  text-decoration: none;
  transition: background 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.permission-page-row--child .permission-page {
  min-height: 34px;
  color: rgba(219, 234, 254, 0.68);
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
  color: rgba(219, 234, 254, 0.62);
  cursor: pointer;
}

.permission-page__toggle:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.permission-page__toggle span {
  font-size: 15px;
  transition: transform 0.18s ease;
}

.permission-page__toggle span.is-collapsed {
  transform: rotate(-90deg);
}

.permission-page:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  transform: translateX(2px);
}

.permission-page--active {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  box-shadow: inset 3px 0 0 #22c55e;
}

.permission-page:focus-visible,
.permission-page__toggle:focus-visible,
.permission-menu__trigger:focus-visible {
  outline: 2px solid #38bdf8;
  outline-offset: 2px;
}

.permission-page__icon {
  flex: 0 0 auto;
  color: rgba(219, 234, 254, 0.68);
}

.permission-page__text {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.permission-page:hover .permission-page__icon,
.permission-page--active .permission-page__icon {
  color: #bbf7d0;
}

.permission-sidebar__empty {
  margin: 8px 10px;
  color: rgba(219, 234, 254, 0.62);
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
