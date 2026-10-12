<script setup lang="ts">
import {computed} from 'vue'
import type {ColumnDataType, WorkflowFieldComponent, WorkflowFormFieldCapabilities} from '@hk/core'

interface FieldPreset {
  label: string
  dataType: ColumnDataType
  component: WorkflowFieldComponent
}

const props = defineProps<{capabilities: WorkflowFormFieldCapabilities}>()
defineEmits<{add: [preset: FieldPreset]}>()

const labels: Partial<Record<WorkflowFieldComponent, string>> = {
  input: '单行文本', text: '文本', textarea: '多行文本', description: '说明文本',
  number: '数字', currency: '金额', radio: '单选', checkbox: '多选', select: '下拉选择',
  switch: '开关', date: '日期', datetime: '日期时间', 'date-range': '日期区间',
  'datetime-range': '日期时间区间', user: '人员', users: '多人', department: '部门',
  departments: '多部门'
}
const componentOrder: WorkflowFieldComponent[] = [
  'input', 'textarea', 'text', 'description', 'number', 'currency', 'date', 'datetime',
  'date-range', 'datetime-range', 'switch', 'radio', 'checkbox', 'select',
  'user', 'users', 'department', 'departments'
]
const presets = computed<FieldPreset[]>(() => Object.entries(props.capabilities)
  .flatMap(([dataType, components]) => components.map(component => ({
    label: labels[component] || component,
    dataType: dataType as ColumnDataType,
    component
  })))
  .sort((left, right) => componentOrder.indexOf(left.component) - componentOrder.indexOf(right.component)))

function startDrag(event: DragEvent, preset: FieldPreset) {
  if (!event.dataTransfer) return
  event.dataTransfer.effectAllowed = 'copy'
  event.dataTransfer.setData('application/x-hk-workflow-field-preset', JSON.stringify(preset))
}
</script>

<template>
  <aside class="workflow-designer-pane workflow-field-palette">
    <div class="workflow-designer-pane__header"><h2>字段库</h2></div>
    <div class="workflow-field-palette__list">
      <button v-for="preset in presets" :key="`${preset.dataType}-${preset.component}`" data-button-access-ignore="true" draggable="true" type="button"
              @dragstart="startDrag($event, preset)"
              @click="$emit('add', preset)">
        <span><i aria-hidden="true">⋮⋮</i>{{ preset.label }}</span><small>{{ preset.dataType }}</small>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.workflow-field-palette__list { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; padding: 12px; }
.workflow-field-palette__list button { min-height: 54px; display: grid; align-content: center; gap: 3px; padding: 8px 10px; border: 1px solid #d6e2e7; border-radius: 6px; background: #fff; color: #284454; text-align: left; cursor: grab; }
.workflow-field-palette__list button:active { cursor: grabbing; }
.workflow-field-palette__list button span { display: flex; align-items: center; gap: 5px; font-size: 13px; font-weight: 650; }
.workflow-field-palette__list button i { color: #8ca1ab; font-style: normal; font-size: 12px; letter-spacing: -2px; }
.workflow-field-palette__list button:hover { border-color: #07877b; background: #f1faf8; }
.workflow-field-palette__list small { color: #78909b; font-size: 10px; }
</style>
