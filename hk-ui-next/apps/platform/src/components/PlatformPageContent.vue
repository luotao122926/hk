<script lang="ts" setup>
import {computed} from 'vue'
import type {PermissionPage} from '@hk/core'
import {resolvePlatformPageComponent} from '../platformPageMapping'
import {vSystemTableLayout} from '../../../system/src/directives/systemTableLayout'

const props = defineProps<{
  page: PermissionPage
}>()

const pageComponent = computed(() => resolvePlatformPageComponent(props.page))
</script>

<template>
  <div v-if="pageComponent" v-system-table-layout class="platform-page-content__view">
    <component :is="pageComponent" embedded/>
  </div>
  <p v-else class="platform-page-content__empty">暂无页面数据</p>
</template>

<style scoped>
.platform-page-content__view {
  width: 100%;
  height: 100%;
  min-height: 100%;
  flex: 1 1 auto;
  overflow: hidden;
}

.platform-page-content__empty {
  margin: 0;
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
