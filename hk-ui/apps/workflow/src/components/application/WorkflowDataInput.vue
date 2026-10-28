<script lang="ts" setup>
import type {WorkflowFieldDefinition} from '@hk/core'
import {DataType} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue'

const props = defineProps<{
  fields: WorkflowFieldDefinition[];
  modelValue: Record<string, unknown>;
  disabled?: boolean
}>()
const emit = defineEmits<{ 'update:modelValue': [value: Record<string, unknown>] }>()

function update(key: string, value: unknown) {
  emit('update:modelValue', {...props.modelValue, [key]: value})
}

function object(key: string): Record<string, unknown> {
  const value = props.modelValue[key]
  return value && typeof value === 'object' && !Array.isArray(value) ? value as Record<string, unknown> : {}
}

function rows(key: string): Record<string, unknown>[] {
  return Array.isArray(props.modelValue[key]) ? props.modelValue[key] as Record<string, unknown>[] : []
}

function updateRow(key: string, index: number, row: Record<string, unknown>) {
  update(key, rows(key).map((item, i) => i === index ? row : item))
}
</script>

<template>
  <div class="system-dialog-grid">
    <div v-for="field in fields" :key="field.key"
         :class="{'workflow-data-input__wide': ['OBJECT', 'DATASET'].includes(field.dataType)}"
         class="system-dialog-field">
      <span>{{ field.label }}<b v-if="field.required"> *</b></span>
      <WorkflowDataInput v-if="field.dataType === 'OBJECT'" :disabled="disabled" :fields="field.children"
                         :model-value="object(field.key)" @update:model-value="update(field.key, $event)"/>
      <div v-else-if="field.dataType === 'DATASET'" class="workflow-data-input__rows">
        <div v-for="(row, index) in rows(field.key)" :key="index" class="workflow-data-input__row">
          <WorkflowDataInput :disabled="disabled" :fields="field.children" :model-value="row"
                             @update:model-value="updateRow(field.key, index, $event)"/>
          <SystemButton :disabled="disabled" data-button-access-ignore="true" variant="danger"
                        @click="update(field.key, rows(field.key).filter((_, i) => i !== index))">删除明细
          </SystemButton>
        </div>
        <SystemButton :disabled="disabled" data-button-access-ignore="true" variant="secondary"
                      @click="update(field.key, [...rows(field.key), {}])">新增明细
        </SystemButton>
      </div>
      <SystemSelectField v-else-if="field.options.length" :disabled="disabled"
                         :model-value="modelValue[field.key] as string | null" :multiple="field.multiple"
                         :options="field.options"
                         @update:model-value="update(field.key, $event)"/>
      <SystemDatePicker v-else-if="new Set<string>([DataType.DATE, DataType.DATETIME]).has(field.dataType)"
                        :disabled="disabled"
                        :model-value="String(modelValue[field.key] ?? '')"
                        :type="field.dataType === DataType.DATE ? 'date' : 'datetime-local'"
                        @update:model-value="update(field.key, $event || null)"/>
      <SystemSelectField v-else-if="field.dataType === DataType.BOOLEAN"
                         :disabled="disabled"
                         :model-value="modelValue[field.key] == null ? null : String(modelValue[field.key])"
                         :options="[{value: 'true', label: '是'}, {value: 'false', label: '否'}]"
                         @update:model-value="update(field.key, $event == null ? null : $event === 'true')"/>
      <input v-else :disabled="disabled" :type="field.dataType === DataType.NUMBER ? 'number' : 'text'"
             :value="modelValue[field.key] ?? ''" class="workflow-input"
             @input="update(field.key, ($event.target as HTMLInputElement).value === '' ? null : field.dataType === DataType.NUMBER ? Number(($event.target as HTMLInputElement).value) : ($event.target as HTMLInputElement).value)">
    </div>
  </div>
</template>
<style scoped>
.workflow-data-input__wide {
  grid-column: 1 / -1;
}

.workflow-data-input__rows {
  display: grid;
  gap: 15px;
}

.workflow-data-input__row {
  display: grid;
  gap: 15px;
  padding: 12px;
  border: 1px solid var(--theme-border, #dce6ec);
  border-radius: 6px;
}

b {
  color: var(--hk-danger, #c23934);
}
</style>
