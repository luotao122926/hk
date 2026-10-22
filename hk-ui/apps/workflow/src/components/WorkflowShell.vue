<script lang="ts" setup>
import {computed, provide, watch} from 'vue'
import {RouterLink, RouterView, useRoute} from 'vue-router'
import {
  getCachedPermissionResource,
  getPermissionContext,
  getPermissionResource,
  type PermissionContext,
  type PermissionMenu,
  type PermissionPage,
  type PermissionResource,
  type PermissionSystem,
  setPermissionContext,
  usePagePermissions
} from '@hk/core'
import {
  SYSTEM_BUTTON_ACCESS_KEY,
  SYSTEM_PAGE_ACCESS_KEY,
  vSystemButtonAccess,
  vSystemColumnAccess,
  vSystemTableLayout,
  vSystemTableSort,
  vSystemTableTruncate
} from '../../../shared/systemPageRuntime'

const route = useRoute()

function normalize(value: unknown) {
  return String(value || '').trim().replace(/^\/+|\/+$/g, '').toLowerCase()
}

function pageMatchesRoute(page: PermissionPage, routePath: string) {
  const routeValue = normalize(routePath)
  const routeTail = routeValue.split('/').filter(Boolean).at(-1) || ''
  const identifiers = [page.routeName, page.path, page.component]
      .map(normalize)
      .filter(Boolean)
  return identifiers.some(identifier => identifier === routeValue
      || identifier.endsWith(`/${routeValue}`)
      || (routeTail && (identifier === routeTail || identifier.endsWith(`-${routeTail}`))))
}

function findPageContext(resource: PermissionResource | null | undefined, routePath: string): PermissionContext | null {
  if (!resource) {
    return null
  }
  const visitPages = (pages: PermissionPage[], system: PermissionSystem, menu: PermissionMenu): PermissionContext | null => {
    for (const page of pages) {
      if (pageMatchesRoute(page, routePath)) {
        return {systemId: system.systemId, menuId: menu.menuId, pageId: page.pageId}
      }
      const nested = visitPages(page.children || [], system, menu)
      if (nested) {
        return nested
      }
    }
    return null
  }
  const visitMenus = (menus: PermissionMenu[], system: PermissionSystem): PermissionContext | null => {
    for (const menu of menus) {
      const match = visitPages(menu.pages || [], system, menu)
      if (match) {
        return match
      }
      const nested = visitMenus(menu.children || [], system)
      if (nested) {
        return nested
      }
    }
    return null
  }
  for (const system of resource.systems || []) {
    const match = visitMenus(system.menus || [], system)
    if (match) {
      return match
    }
  }
  return null
}

const pagePermissions = usePagePermissions(getPermissionContext())
const buttonAccess = computed(() => ({
  buttonIds: pagePermissions.buttonIds.value,
  buttons: pagePermissions.buttons.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.unrestricted.value
}))
const columnAccess = computed(() => ({
  columns: pagePermissions.columns.value,
  columnCodes: pagePermissions.columnCodes.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.columnUnrestricted.value,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
}))

provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess)
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
  columns: pagePermissions.columns.value,
  columnCodes: pagePermissions.columnCodes.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.columnUnrestricted.value,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
})))

async function loadPagePermissions() {
  try {
    const resource = getCachedPermissionResource() || (await getPermissionResource()).data
    const context = findPageContext(resource, route.path)
    if (context) {
      setPermissionContext(context)
      await pagePermissions.load(context)
      return
    }
  } catch {
    // 页面请求本身负责展示错误；权限上下文加载失败时保留空权限状态。
  }
  await pagePermissions.load({})
}

watch(() => route.path, () => void loadPagePermissions(), {immediate: true})

const navigation = [
  {to: '/tasks', label: '任务中心'},
  {to: '/applications', label: '我的申请'},
  {to: '/notifications', label: '通知'},
  {to: '/business-types', label: '流程定义'},
  {to: '/processes', label: '流程设计'},
  {to: '/outbox', label: '事件投递'}
]
</script>

<template>
  <div class="workflow-app">
    <header class="workflow-topbar">
      <a class="workflow-brand" href="/hk">HK <strong>Workflow</strong></a>
      <nav aria-label="工作流导航">
        <RouterLink v-for="item in navigation" :key="item.to" :to="item.to">{{ item.label }}</RouterLink>
      </nav>
    </header>
    <main v-system-button-access="buttonAccess"
          v-system-column-access="columnAccess"
          v-system-table-layout
          v-system-table-sort
          v-system-table-truncate
          class="workflow-main system-content">
      <RouterView/>
    </main>
  </div>
</template>
