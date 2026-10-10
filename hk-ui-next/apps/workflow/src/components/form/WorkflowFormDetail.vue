<script setup lang="ts">
import {computed} from 'vue'
import type {WorkflowFormSchema} from '@hk/core'

const props = withDefaults(defineProps<{
  schema: WorkflowFormSchema
  data: Record<string, unknown>
  displayData?: Record<string, unknown>
  fieldPermissions?: Record<string, string>
  columns?: number
  presentation?: 'table' | 'plain'
}>(), {displayData: () => ({}), fieldPermissions: () => ({}), columns: 2})

const fields = computed(() => [...props.schema.fields]
  .sort((left, right) => (left.orderNum || 0) - (right.orderNum || 0))
  .filter(field => props.fieldPermissions[field.key] !== 'HIDDEN'))
const gridColumnCount = computed(() => fields.value.length === 1
  ? 1
  : Math.max(1, Math.min(props.columns, 3)))

function read(source: Record<string, unknown>, path: string) {
  return path.split('.').reduce<unknown>((current, segment) => {
    if (!current || typeof current !== 'object' || Array.isArray(current)) return undefined
    return (current as Record<string, unknown>)[segment]
  }, source)
}

function displayValue(key: string) {
  const value = read(props.displayData, key) ?? read(props.data, key)
  if (Array.isArray(value)) return value.join('、')
  if (value === undefined || value === null || value === '') return '-'
  return typeof value === 'object' ? JSON.stringify(value) : String(value)
}
</script>

<template>
  <dl class="workflow-form-detail" :class="{'workflow-form-detail--plain': presentation === 'plain'}" :style="{gridTemplateColumns: `repeat(${gridColumnCount}, minmax(0, 1fr))`}">
    <div v-for="field in fields" :key="field.key" class="workflow-form-detail__item"
         :class="{'workflow-form-detail__item--wide': ['textarea','description'].includes(field.component)}">
      <dt>{{ field.label }}</dt><dd>{{ displayValue(field.key) }}</dd>
    </div>
  </dl>
</template>

<style scoped>
.workflow-form-detail { margin: 0; display: grid; border-top: 1px solid #e4ebee; border-left: 1px solid #e4ebee; }
.workflow-form-detail__item { min-width: 0; display: grid; grid-template-columns: minmax(110px, 35%) minmax(0, 1fr); border-right: 1px solid #e4ebee; border-bottom: 1px solid #e4ebee; }
.workflow-form-detail__item--wide { grid-column: 1 / -1; }
.workflow-form-detail dt, .workflow-form-detail dd { margin: 0; padding: 11px 13px; font-size: 13px; overflow-wrap: anywhere; }
.workflow-form-detail dt { background: #f5f8f9; color: #5d717c; }
.workflow-form-detail--plain { border: 0; }
.workflow-form-detail--plain .workflow-form-detail__item { grid-template-columns: 100px minmax(0, 1fr); gap: 12px; border: 0; padding: 9px 0; }
.workflow-form-detail--plain dt, .workflow-form-detail--plain dd { padding: 0; background: transparent; line-height: 1.6; white-space: pre-wrap; }
.workflow-form-detail--plain dt { color: var(--hk-text-soft); }
.workflow-form-detail--plain dd { color: var(--hk-text); }
@media (max-width: 720px) { .workflow-form-detail { grid-template-columns: 1fr !important; } }
</style>
