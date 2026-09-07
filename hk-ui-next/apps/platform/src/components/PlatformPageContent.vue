<script lang="ts" setup>
import {computed, onMounted, provide} from 'vue'
import {type PermissionPage, usePagePermissions} from '@hk/core'
import {resolvePageComponent} from '../../../shared/pageComponentRegistry'
import {SYSTEM_PAGE_ACCESS_KEY} from '../../../system/src/composables/systemPageAccess'
import {SYSTEM_BUTTON_ACCESS_KEY, vSystemButtonAccess} from '../../../system/src/directives/systemButtonAccess'
import {vSystemColumnAccess} from '../../../system/src/directives/systemColumnAccess'
import {vSystemTableLayout} from '../../../system/src/directives/systemTableLayout'
import {vSystemTableSort} from '../../../system/src/directives/systemTableSort'
import {vSystemTableTruncate} from '../../../system/src/directives/systemTableTruncate'
import '../../../system/src/assets/system-ui.css'
import '../../../basic-data/src/assets/basic-data-ui.css'

const props = defineProps<{
  page: PermissionPage
  systemId?: string | number
  menuId?: string | number
}>()

const pageComponent = computed(() => resolvePageComponent(props.page))
const pageComponentKey = computed(() => `${String(props.page.pageId)}:${String(props.page.routeName || '')}`)
const pagePermissions = usePagePermissions({
  systemId: props.systemId,
  menuId: props.menuId,
  pageId: props.page.pageId
})
const unrestricted = pagePermissions.unrestricted
const buttonAccess = computed(() => ({
  buttonIds: pagePermissions.buttonIds.value,
  buttons: pagePermissions.buttons.value,
  loaded: pagePermissions.loaded.value,
  unrestricted: unrestricted.value
}))
const columnAccess = computed(() => ({
  columns: pagePermissions.columns.value,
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

onMounted(() => {
  void pagePermissions.load()
})

function handleTableSortChange(event: Event) {
  const table = event.target instanceof HTMLTableElement ? event.target : null
  const pageRoot = table?.closest<HTMLElement>('.platform-page-content__view')
  const searchButtons = Array.from(
      pageRoot?.querySelectorAll<HTMLButtonElement>('[data-button-name="查询"]') || []
  ).filter(button => !button.disabled && button.offsetParent !== null && button.getAttribute('aria-hidden') !== 'true')
  const precedingButtons = table
      ? searchButtons.filter(button => Boolean(button.compareDocumentPosition(table) & Node.DOCUMENT_POSITION_FOLLOWING))
      : searchButtons
  ;(precedingButtons.at(-1) || searchButtons[0])?.click()
}
</script>

<template>
  <div v-if="pageComponent" v-system-button-access="buttonAccess" v-system-column-access="columnAccess"
       v-system-table-layout v-system-table-sort v-system-table-truncate
       class="platform-page-content__view system-content"
       @system-table-sort-change="handleTableSortChange">
    <component :is="pageComponent" :key="pageComponentKey" embedded/>
  </div>
  <p v-else class="platform-page-content__empty">暂无页面数据</p>
</template>

<style scoped>
.platform-page-content__view {
  width: 100%;
  height: 100%;
  min-height: 100%;
  min-width: 0;
  box-sizing: border-box;
  flex: 1 1 auto;
  overflow: hidden;
}

.platform-page-content__empty {
  margin: 0;
}

/* System pages keep AppShell for standalone routing; the platform host owns the outer header. */
.platform-page-content__view :deep(.hk-page) {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1 1 auto;
  display: flex;
  overflow: auto;
  padding: 0;
  background: transparent;
}

.platform-page-content__view :deep(.hk-page:has(.system-pagination)),
.platform-page-content__view :deep(.hk-page:has(.roles-workspace)) {
  overflow: hidden;
}

.platform-page-content__view :deep(.hk-shell) {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  max-width: none;
  margin: 0;
  display: flex;
  flex-direction: column;
}

.platform-page-content__view :deep(.hk-hero) {
  display: none;
}

.platform-page-content__view :deep(.hk-shell > section:last-child) {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  margin-top: 0 !important;
  flex: 1 1 auto;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.platform-page-content__view :deep(.hk-shell > section:last-child > :first-child) {
  min-width: 0;
  min-height: 0;
  flex: 1 1 auto;
}

</style>
