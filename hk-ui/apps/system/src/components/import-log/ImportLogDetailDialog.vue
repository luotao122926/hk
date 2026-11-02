<script setup lang="ts">
import type {ImportLogRow} from '@hk/core'
import SystemDialog from '../SystemDialog.vue'
import SystemButton from '../SystemButton.vue'
import {useImportLogColumns} from './useImportLogColumns'

defineProps<{log: ImportLogRow | null}>()
const emit = defineEmits<{close: []}>()
const {visibleColumns, displayValue} = useImportLogColumns()
</script>

<template>
  <SystemDialog :open="log !== null" title="导入日志详情" @close="emit('close')">
    <div v-if="log" class="system-dialog-grid system-dialog-grid--single">
      <div v-for="column in visibleColumns" :key="column.code" class="system-dialog-field"
           :data-column-code="column.code">
        <span>{{ column.label }}</span>
        <div class="import-log-detail-value">{{ displayValue(log, column.code) }}</div>
      </div>
      <p v-if="!visibleColumns.length">暂无可查看的日志字段</p>
    </div>
    <template #footer>
      <SystemButton size="dialog" variant="ghost" @click="emit('close')">关闭</SystemButton>
    </template>
  </SystemDialog>
</template>

<style scoped>
.import-log-detail-value {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  font-weight: 400;
}
</style>
