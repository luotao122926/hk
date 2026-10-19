<script lang="ts" setup>
import {SystemPromptHost} from '@hk/ui'
import {computed, provide, watch} from 'vue'
import {RouterView, useRoute} from 'vue-router'
import {getPermissionContext, usePagePermissions} from '@hk/core'
import {getCachedPermissionResource, getPermissionResource} from '@hk/core/permission'
import {findPermissionPage} from '../../system/src/composables/usePermissionNavigation'
import {
  SYSTEM_BUTTON_ACCESS_KEY,
  SYSTEM_PAGE_ACCESS_KEY,
  vSystemButtonAccess,
  vSystemColumnAccess,
  vSystemTableLayout,
  vSystemTableSort,
  vSystemTableTruncate
} from '../../shared/systemPageRuntime'

const route = useRoute()
const pagePermissions = usePagePermissions()
const buttonAccess = computed(() => ({
  buttonIds: pagePermissions.buttonIds.value,
  buttons: pagePermissions.buttons.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.unrestricted.value
}))
const pageAccess = computed(() => ({
  columns: pagePermissions.columns.value,
  columnCodes: pagePermissions.columnCodes.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: pagePermissions.columnUnrestricted.value,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
}))

provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess)
provide(SYSTEM_PAGE_ACCESS_KEY, pageAccess)

watch(() => route.fullPath, async () => {
  try {
    const resource = getCachedPermissionResource() || (await getPermissionResource()).data
    const context = getPermissionContext()
    const currentSystem = resource.systems.filter(system => String(system.systemId) === String(context.systemId))
    const routeName = String(route.name || route.path.replace(/^\//, ''))
    const item = findPermissionPage({systems: currentSystem}, route.path, routeName)
        || findPermissionPage(resource, route.path, routeName)
    await pagePermissions.load(item ? {
      systemId: item.system.systemId,
      menuId: item.menu.menuId,
      pageId: item.page.pageId
    } : {})
  } catch {
    // 请求错误由公共请求层弹框提示，宿主清空旧页面的权限状态。
    await pagePermissions.load({})
  }
}, {immediate: true})

function handleTableSortChange(event: Event) {
  const table = event.target instanceof HTMLTableElement ? event.target : null
  const pageRoot = table?.closest<HTMLElement>('.basic-data-content')
  const searchButton = Array.from(
      pageRoot?.querySelectorAll<HTMLButtonElement>('[data-button-name="查询"]') || []
  ).find(button => !button.disabled && button.offsetParent !== null)
  searchButton?.click()
}
</script>

<template>
  <div class="basic-data-app system-main">
    <main v-system-button-access="buttonAccess" v-system-column-access="pageAccess"
          v-system-table-layout v-system-table-sort v-system-table-truncate class="basic-data-content system-content"
          @system-table-sort-change="handleTableSortChange">
      <RouterView/>
    </main>
  </div>
  <SystemPromptHost/>
</template>

<style scoped>
.basic-data-app {
  height: 100vh;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: transparent;
}

.basic-data-content {
  width: 100%;
  flex: 1 1 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 8px 12px;
}

.basic-data-content :deep(.basic-data-page) {
  flex: 1 1 auto;
  min-height: 0;
  overflow: hidden;
}

@media (max-width: 720px) {
  .basic-data-content {
    padding: 14px 12px;
  }
}
</style>
