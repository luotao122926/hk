<script lang="ts" setup>
import {SystemPromptHost} from '@hk/ui'
import {RouterView} from 'vue-router'
import {vSystemTableLayout, vSystemTableSort, vSystemTableTruncate} from '../../shared/systemPageRuntime'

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
    <main v-system-table-layout v-system-table-sort v-system-table-truncate class="basic-data-content system-content"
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
