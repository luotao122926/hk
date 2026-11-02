<script setup lang="ts">
import type {ImportLogRow} from '@hk/core'
import SystemMoreActions from '../SystemMoreActions.vue'
import SystemButton from '../SystemButton.vue'
import {useImportLogColumns} from './useImportLogColumns'

defineProps<{rows: ImportLogRow[], loading: boolean}>()
const emit = defineEmits<{detail: [row: ImportLogRow]}>()
const {visibleColumns, displayValue} = useImportLogColumns()
</script>

<template>
  <div class="system-table-layout-wrap" :aria-busy="loading">
    <table class="system-table--managed">
      <thead>
      <tr>
        <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">
          {{ column.label }}
        </th>
        <th class="system-table-operation-column">操作</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="row in rows" :key="row.id">
        <td v-for="column in visibleColumns" :key="column.code">{{ displayValue(row, column.code) }}</td>
        <td class="system-table-operation-column">
          <div class="import-log-row-actions">
            <SystemMoreActions>
              <SystemButton data-button-name="详情" variant="ghost" @click="emit('detail', row)">详情</SystemButton>
            </SystemMoreActions>
          </div>
        </td>
      </tr>
      </tbody>
    </table>
    <p v-if="loading" class="import-log-empty" role="status">正在加载导入日志...</p>
    <p v-else-if="!rows.length" class="import-log-empty" role="status">暂无导入日志</p>
  </div>
</template>

<style scoped>
.import-log-empty {
  padding: 24px 0;
  text-align: center;
  color: var(--hk-text-muted, #64748b);
}
</style>
