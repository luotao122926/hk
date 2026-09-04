<script lang="ts" setup>
import {computed, provide} from 'vue'
import {getUserProfile, type PermissionPage} from '@hk/core'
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
}>()

const pageComponent = computed(() => resolvePageComponent(props.page))
const pageComponentKey = computed(() => `${String(props.page.pageId)}:${String(props.page.routeName || '')}`)
const unrestricted = computed(() => String(getUserProfile()?.userId || '') === '1')
const buttonAccess = computed(() => ({
  buttonIds: props.page.btns.map(button => button.btnId),
  buttons: props.page.btns,
  loaded: true,
  unrestricted: unrestricted.value
}))
const columnAccess = computed(() => ({
  columns: props.page.columns,
  loaded: true,
  unrestricted: unrestricted.value || props.page.columnPermissionConfigured === false,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
}))

provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess)
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
  columns: props.page.columns,
  columnCodes: props.page.columns.map(column => column.code),
  loaded: true,
  unrestricted: unrestricted.value || props.page.columnPermissionConfigured === false,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
})))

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
       class="platform-page-content__view system-main system-content"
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

.platform-page-content__view :deep(.hk-panel) {
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.07);
  /* Keep embedded pages identical to pages rendered by SystemLayout. */
  padding: 24px;
}

.platform-page-content__view :deep(.system-table-layout-wrap) {
  width: 100%;
  overflow-x: hidden !important;
  container-type: inline-size;
}

.platform-page-content__view :deep(table.system-table--managed) {
  width: var(--system-table-width) !important;
  min-width: var(--system-table-width) !important;
}

.platform-page-content__view :deep(table.system-table--managed th),
.platform-page-content__view :deep(table.system-table--managed td) {
  box-sizing: border-box;
  width: var(--system-data-column-width);
  min-width: var(--system-data-column-width);
  max-width: var(--system-data-column-width);
}

.platform-page-content__view :deep(table.system-table--managed th.system-table-operation-column),
.platform-page-content__view :deep(table.system-table--managed td.system-table-operation-cell) {
  width: var(--system-operation-column-width);
  min-width: var(--system-operation-column-width);
  max-width: var(--system-operation-column-width);
}

.platform-page-content__view :deep(.system-table-layout-scrollbar) {
  width: 100%;
  flex: 0 0 auto;
  margin-top: auto;
  overflow-x: auto;
  overflow-y: hidden;
  container-type: inline-size;
  scrollbar-width: thin;
}

.platform-page-content__view :deep(.system-table-layout-scrollbar[hidden]) {
  display: none;
}

.platform-page-content__view :deep(.system-table-layout-scrollbar__track) {
  height: 1px;
}

.platform-page-content__view :deep(.system-table-layout-scrollbar:not([hidden]) + .system-pagination) {
  margin-top: 0;
}
</style>
