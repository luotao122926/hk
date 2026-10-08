<script setup lang="ts">
import {computed} from 'vue'
import type {WorkflowFormField, WorkflowFormLayoutItem, WorkflowFormSchema} from '@hk/core'
import WorkflowDynamicField from './WorkflowDynamicField.vue'

const props = withDefaults(defineProps<{
  schema: WorkflowFormSchema
  modelValue: Record<string, unknown>
  displayData?: Record<string, unknown>
  mode?: 'FILL' | 'APPROVAL'
  fieldPermissions?: Record<string, string>
  enumServicePrefix?: string
  columns?: number
  layoutItems?: WorkflowFormLayoutItem[]
}>(), {
  displayData: () => ({}),
  mode: 'FILL',
  fieldPermissions: () => ({}),
  enumServicePrefix: '/system',
  columns: 2,
  layoutItems: () => []
})

const emit = defineEmits<{
  'update:modelValue': [value: Record<string, unknown>]
  'update:displayData': [value: Record<string, unknown>]
}>()
const fields = computed(() => {
  const layoutOrder = new Map(props.layoutItems.map((item, index) => [item.key, index]))
  return [...props.schema.fields]
  .sort((left, right) => {
    const leftIndex = layoutOrder.get(left.key)
    const rightIndex = layoutOrder.get(right.key)
    if (leftIndex !== undefined || rightIndex !== undefined) {
      return (leftIndex ?? Number.MAX_SAFE_INTEGER) - (rightIndex ?? Number.MAX_SAFE_INTEGER)
    }
    return (left.orderNum || 0) - (right.orderNum || 0)
  })
  .filter(field => props.fieldPermissions[field.key] !== 'HIDDEN')
})

function fieldSpan(field: WorkflowFormField) {
  const configured = props.layoutItems.find(item => item.key === field.key)?.span
  if (configured) return Math.max(1, Math.min(configured, props.columns))
  return ['textarea', 'description', 'date-range', 'datetime-range'].includes(field.component) ? props.columns : 1
}

function updateField(field: WorkflowFormField, value: unknown) {
  emit('update:modelValue', {...props.modelValue, [field.key]: value})
}

function updateDisplay(field: WorkflowFormField, value: unknown) {
  emit('update:displayData', {...props.displayData, [field.key]: value})
}
</script>

<template>
  <div class="workflow-dynamic-form" :style="{gridTemplateColumns: `repeat(${Math.max(1, Math.min(columns, 3))}, minmax(0, 1fr))`}">
    <label v-for="field in fields" :key="field.key" class="workflow-field"
           :style="{gridColumn: `span ${fieldSpan(field)}`}">
      <span v-if="field.component !== 'description'">{{ field.label }} <b v-if="field.required">*</b></span>
      <WorkflowDynamicField :disabled="fieldPermissions[field.key] === 'VISIBLE'" :enum-service-prefix="enumServicePrefix"
                            :field="field" :form-data="modelValue" :model-value="modelValue[field.key]"
                            @update:display-value="updateDisplay(field, $event)"
                            @update:model-value="updateField(field, $event)"/>
    </label>
  </div>
</template>

<style scoped>
.workflow-dynamic-form { display: grid; gap: 16px; }
.workflow-field > span b { color: #c23934; }
@media (max-width: 720px) { .workflow-dynamic-form { grid-template-columns: 1fr !important; } }
</style>
