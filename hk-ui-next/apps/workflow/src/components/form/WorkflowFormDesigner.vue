<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import type {
  WorkflowFieldComponent,
  WorkflowFormField,
  WorkflowFormFieldCapabilities,
  WorkflowFormLayoutItem,
  WorkflowFormSchema
} from '@hk/core'
import WorkflowDynamicForm from './WorkflowDynamicForm.vue'
import WorkflowFieldPalette from './WorkflowFieldPalette.vue'
import WorkflowFieldPropertyPanel from './WorkflowFieldPropertyPanel.vue'
import WorkflowFormCanvas from './WorkflowFormCanvas.vue'
import WorkflowFormDetail from './WorkflowFormDetail.vue'

const fields = defineModel<WorkflowFormField[]>('fields', {required: true})
const props = withDefaults(defineProps<{
  readOnly?: boolean
  fillColumns?: number
  fillLayoutItems?: WorkflowFormLayoutItem[]
  detailColumns?: number
  enumServicePrefix?: string
  fieldCapabilities?: WorkflowFormFieldCapabilities
}>(), {
  readOnly: false,
  fillColumns: 2,
  fillLayoutItems: () => [],
  detailColumns: 2,
  enumServicePrefix: '/system',
  fieldCapabilities: () => ({})
})
const emit = defineEmits<{
  'update:fillColumns': [value: number]
  'update:fillLayoutItems': [value: WorkflowFormLayoutItem[]]
  'update:detailColumns': [value: number]
}>()

const selectedIndex = ref(0)
const previewMode = ref<'DESIGN' | 'FILL' | 'DETAIL'>('DESIGN')
const previewData = ref<Record<string, unknown>>({})
const previewDisplayData = ref<Record<string, unknown>>({})
const selectedField = computed<WorkflowFormField | undefined>({
  get: () => fields.value[selectedIndex.value],
  set: value => {
    if (!value) return
    fields.value = fields.value.map((field, index) => index === selectedIndex.value ? value : field)
  }
})
const selectedKey = computed(() => selectedField.value?.key)
const selectedSpan = computed(() => props.fillLayoutItems.find(item => item.key === selectedKey.value)?.span || 1)
const schema = computed<WorkflowFormSchema>(() => ({schemaVersion: '1.0', fields: fields.value}))

function uniqueKey(base: string) {
  const used = new Set(fields.value.map(field => field.key))
  let key = base
  let suffix = 2
  while (used.has(key)) key = `${base}${suffix++}`
  return key
}

type DropPosition = 'before' | 'after'
type FieldPreset = {label: string; dataType: WorkflowFormField['dataType']; component: WorkflowFieldComponent}

function insertIndex(targetKey?: string, position: DropPosition = 'after') {
  if (!targetKey) return fields.value.length
  const target = fields.value.findIndex(field => field.key === targetKey)
  if (target < 0) return fields.value.length
  return position === 'before' ? target : target + 1
}

function syncLayoutItems(nextFields = fields.value, source = props.fillLayoutItems) {
  const configured = new Map(source.map(item => [item.key, item.span]))
  emit('update:fillLayoutItems', nextFields.map((field, index) => ({
    key: field.key,
    span: Math.max(1, Math.min(configured.get(field.key) || source[index]?.span || 1, props.fillColumns))
  })))
}

function addField(preset: FieldPreset, targetKey?: string, position?: DropPosition) {
  if (props.readOnly) return
  const sequence = fields.value.length + 1
  const key = uniqueKey(`field${sequence}`)
  const dataSource = preset.dataType === 'ARRAY' ? '[]' : undefined
  const next = [...fields.value]
  const index = insertIndex(targetKey, position)
  next.splice(index, 0, {
    key,
    label: preset.label,
    dataType: preset.dataType,
    component: preset.component,
    required: false,
    orderNum: sequence * 10,
    dataSource,
    props: {}
  })
  const span = ['textarea', 'description', 'date-range', 'datetime-range'].includes(preset.component)
    ? props.fillColumns
    : 1
  const items = [...props.fillLayoutItems]
  items.splice(index, 0, {key, span})
  normalizeOrder(next, items)
  selectedIndex.value = index
}

function insertField(payload: {preset: FieldPreset; targetKey?: string; position?: DropPosition}) {
  addField(payload.preset, payload.targetKey, payload.position)
}

function selectField(key: string) {
  const index = fields.value.findIndex(field => field.key === key)
  if (index >= 0) selectedIndex.value = index
}

function removeField(key: string) {
  if (props.readOnly) return
  const index = fields.value.findIndex(field => field.key === key)
  if (index < 0) return
  const next = fields.value.filter((_, current) => current !== index)
  normalizeOrder(next, props.fillLayoutItems.filter(item => item.key !== key))
  selectedIndex.value = Math.max(0, Math.min(index, next.length - 1))
}

function moveField({key, offset}: {key: string; offset: number}) {
  if (props.readOnly) return
  const index = fields.value.findIndex(field => field.key === key)
  const target = index + offset
  if (index < 0 || target < 0 || target >= fields.value.length) return
  const next = [...fields.value]
  ;[next[index], next[target]] = [next[target], next[index]]
  selectedIndex.value = target
  normalizeOrder(next)
}

function reorderField({key, targetKey, position = 'after'}: {key: string; targetKey?: string; position?: DropPosition}) {
  if (props.readOnly || key === targetKey) return
  const sourceIndex = fields.value.findIndex(field => field.key === key)
  if (sourceIndex < 0) return
  const next = [...fields.value]
  const [field] = next.splice(sourceIndex, 1)
  let targetIndex = targetKey ? next.findIndex(item => item.key === targetKey) : next.length
  if (targetIndex < 0) targetIndex = next.length
  if (targetKey && position === 'after') targetIndex += 1
  if (targetIndex === sourceIndex) return
  next.splice(targetIndex, 0, field)
  selectedIndex.value = targetIndex
  normalizeOrder(next)
}

function updateSelectedSpan(value: number) {
  if (!selectedKey.value || props.readOnly) return
  const span = Math.max(1, Math.min(Number(value) || 1, props.fillColumns))
  const items = props.fillLayoutItems.map(item => item.key === selectedKey.value ? {...item, span} : item)
  if (!items.some(item => item.key === selectedKey.value)) items.push({key: selectedKey.value, span})
  syncLayoutItems(fields.value, items)
}

function updateFillColumns(value: number) {
  const columns = Math.max(1, Math.min(Number(value) || 1, 3))
  emit('update:fillColumns', columns)
  emit('update:fillLayoutItems', props.fillLayoutItems.map(item => ({...item, span: Math.min(item.span, columns)})))
}

function normalizeOrder(nextFields = fields.value, layoutItems = props.fillLayoutItems) {
  const normalized = nextFields.map((field, index) => ({...field, orderNum: (index + 1) * 10}))
  fields.value = normalized
  syncLayoutItems(normalized, layoutItems)
}

watch(() => fields.value.length, length => {
  selectedIndex.value = length === 0 ? 0 : Math.max(0, Math.min(selectedIndex.value, length - 1))
})
watch(() => fields.value.map(field => field.key).join('\u0000'), () => syncLayoutItems())
</script>

<template>
  <div class="workflow-form-designer">
    <div class="workflow-form-designer__bar">
      <div class="workflow-tabs workflow-tabs--segmented" role="tablist">
        <button :class="{active: previewMode === 'DESIGN'}" :aria-selected="previewMode === 'DESIGN'" role="tab" type="button" @click="previewMode = 'DESIGN'">设计</button>
        <button :class="{active: previewMode === 'FILL'}" :aria-selected="previewMode === 'FILL'" role="tab" type="button" @click="previewMode = 'FILL'">填写预览</button>
        <button :class="{active: previewMode === 'DETAIL'}" :aria-selected="previewMode === 'DETAIL'" role="tab" type="button" @click="previewMode = 'DETAIL'">详情预览</button>
      </div>
      <div class="workflow-form-designer__layout">
        <label>填写列数 <input :disabled="readOnly" max="3" min="1" type="number" :value="fillColumns" @input="updateFillColumns(Number(($event.target as HTMLInputElement).value))"></label>
        <label>详情列数 <input :disabled="readOnly" max="3" min="1" type="number" :value="detailColumns" @input="emit('update:detailColumns', Number(($event.target as HTMLInputElement).value))"></label>
      </div>
    </div>
    <div v-if="previewMode === 'DESIGN'" class="workflow-form-designer__workspace">
      <WorkflowFieldPalette :capabilities="fieldCapabilities" @add="addField"/>
      <WorkflowFormCanvas :fields="fields" :fill-columns="fillColumns" :layout-items="fillLayoutItems"
                          :read-only="readOnly" :selected-key="selectedKey" @insert="insertField"
                          @move="moveField" @remove="removeField" @reorder="reorderField" @select="selectField"/>
      <WorkflowFieldPropertyPanel v-model:field="selectedField" :layout-columns="fillColumns"
                                  :layout-span="selectedSpan" :read-only="readOnly"
                                  @update:layout-span="updateSelectedSpan"/>
    </div>
    <section v-else class="workflow-designer-preview">
      <WorkflowDynamicForm v-if="previewMode === 'FILL'" v-model="previewData" v-model:display-data="previewDisplayData"
                           :columns="fillColumns" :enum-service-prefix="enumServicePrefix" :layout-items="fillLayoutItems"
                           :schema="schema"/>
      <WorkflowFormDetail v-else :columns="detailColumns" :data="previewData" :display-data="previewDisplayData" :schema="schema"/>
    </section>
  </div>
</template>

<style scoped>
.workflow-form-designer { display: flex; min-height: 0; height: 100%; flex-direction: column; gap: 10px; }
.workflow-form-designer__bar { flex: 0 0 44px; min-height: 44px; display: flex; justify-content: space-between; align-items: center; gap: 16px; padding-bottom: 8px; border-bottom: 1px solid #dce5e8; }
.workflow-form-designer__layout { display: flex; gap: 12px; color: #607681; font-size: 12px; }
.workflow-form-designer__layout label { display: flex; align-items: center; gap: 6px; }
.workflow-form-designer__layout input { width: 52px; height: 30px; border: 1px solid #c8d6dc; border-radius: 8px; padding: 4px 6px; }
.workflow-form-designer__workspace { flex: 1 1 0; display: grid; grid-template-columns: minmax(210px, 250px) minmax(360px, 1fr) minmax(280px, 340px); gap: 12px; align-items: stretch; min-height: 0; }
.workflow-designer-preview { flex: 1 1 0; min-height: 0; overflow: auto; padding: 14px; border: 1px solid #d7e1e5; border-radius: 7px; background: #fff; }
@media (max-width: 1100px) { .workflow-form-designer__workspace { grid-template-columns: 220px minmax(0, 1fr); } .workflow-form-designer__workspace > :last-child { grid-column: 1 / -1; } }
@media (max-width: 720px) { .workflow-form-designer__bar { flex-basis: auto; min-height: 0; align-items: flex-start; flex-direction: column; } .workflow-form-designer__workspace { grid-template-columns: 1fr; overflow: auto; } .workflow-form-designer__workspace > :last-child { grid-column: auto; } }
</style>
