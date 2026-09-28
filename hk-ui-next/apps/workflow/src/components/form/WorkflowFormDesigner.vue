<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import type {
  WorkflowFieldComponent,
  WorkflowFormField,
  WorkflowFormFieldCapabilities,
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
  detailColumns?: number
  enumServicePrefix?: string
  fieldCapabilities?: WorkflowFormFieldCapabilities
}>(), {
  readOnly: false,
  fillColumns: 2,
  detailColumns: 2,
  enumServicePrefix: '/system',
  fieldCapabilities: () => ({})
})
const emit = defineEmits<{
  'update:fillColumns': [value: number]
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
const schema = computed<WorkflowFormSchema>(() => ({schemaVersion: '1.0', fields: fields.value}))

function uniqueKey(base: string) {
  const used = new Set(fields.value.map(field => field.key))
  let key = base
  let suffix = 2
  while (used.has(key)) key = `${base}${suffix++}`
  return key
}

function addField(preset: {label: string; dataType: WorkflowFormField['dataType']; component: WorkflowFieldComponent}) {
  if (props.readOnly) return
  const sequence = fields.value.length + 1
  const key = uniqueKey(`field${sequence}`)
  const dataSource = preset.dataType === 'ARRAY' ? '[]' : undefined
  fields.value = [...fields.value, {
    key,
    label: preset.label,
    dataType: preset.dataType,
    component: preset.component,
    required: false,
    orderNum: sequence * 10,
    dataSource,
    props: {}
  }]
  selectedIndex.value = fields.value.length - 1
}

function selectField(key: string) {
  const index = fields.value.findIndex(field => field.key === key)
  if (index >= 0) selectedIndex.value = index
}

function removeField(key: string) {
  if (props.readOnly) return
  const index = fields.value.findIndex(field => field.key === key)
  if (index < 0) return
  fields.value = fields.value.filter((_, current) => current !== index)
  selectedIndex.value = Math.max(0, Math.min(index, fields.value.length - 1))
  normalizeOrder()
}

function moveField({key, offset}: {key: string; offset: number}) {
  if (props.readOnly) return
  const index = fields.value.findIndex(field => field.key === key)
  const target = index + offset
  if (index < 0 || target < 0 || target >= fields.value.length) return
  const next = [...fields.value]
  ;[next[index], next[target]] = [next[target], next[index]]
  fields.value = next
  selectedIndex.value = target
  normalizeOrder()
}

function normalizeOrder() {
  fields.value = fields.value.map((field, index) => ({...field, orderNum: (index + 1) * 10}))
}

watch(() => fields.value.length, length => {
  selectedIndex.value = Math.max(0, Math.min(selectedIndex.value, length - 1))
})
</script>

<template>
  <div class="workflow-form-designer">
    <div class="workflow-form-designer__bar">
      <div class="workflow-tabs" role="tablist">
        <button :class="{active: previewMode === 'DESIGN'}" type="button" @click="previewMode = 'DESIGN'">设计</button>
        <button :class="{active: previewMode === 'FILL'}" type="button" @click="previewMode = 'FILL'">填写预览</button>
        <button :class="{active: previewMode === 'DETAIL'}" type="button" @click="previewMode = 'DETAIL'">详情预览</button>
      </div>
      <div class="workflow-form-designer__layout">
        <label>填写列数 <input :disabled="readOnly" max="3" min="1" type="number" :value="fillColumns" @input="emit('update:fillColumns', Number(($event.target as HTMLInputElement).value))"></label>
        <label>详情列数 <input :disabled="readOnly" max="3" min="1" type="number" :value="detailColumns" @input="emit('update:detailColumns', Number(($event.target as HTMLInputElement).value))"></label>
      </div>
    </div>
    <div v-if="previewMode === 'DESIGN'" class="workflow-form-designer__workspace">
      <WorkflowFieldPalette :capabilities="fieldCapabilities" @add="addField"/>
      <WorkflowFormCanvas :fields="fields" :read-only="readOnly" :selected-key="selectedKey"
                          @move="moveField" @remove="removeField" @select="selectField"/>
      <WorkflowFieldPropertyPanel v-model:field="selectedField" :read-only="readOnly"/>
    </div>
    <section v-else class="workflow-designer-preview">
      <WorkflowDynamicForm v-if="previewMode === 'FILL'" v-model="previewData" v-model:display-data="previewDisplayData"
                           :columns="fillColumns" :enum-service-prefix="enumServicePrefix" :schema="schema"/>
      <WorkflowFormDetail v-else :columns="detailColumns" :data="previewData" :display-data="previewDisplayData" :schema="schema"/>
    </section>
  </div>
</template>

<style scoped>
.workflow-form-designer { display: grid; gap: 12px; }
.workflow-form-designer__bar { min-height: 48px; display: flex; justify-content: space-between; align-items: center; gap: 16px; border-bottom: 1px solid #dce5e8; }
.workflow-form-designer__layout { display: flex; gap: 12px; color: #607681; font-size: 12px; }
.workflow-form-designer__layout label { display: flex; align-items: center; gap: 6px; }
.workflow-form-designer__layout input { width: 48px; min-height: 30px; border: 1px solid #c8d6dc; border-radius: 5px; padding: 4px 6px; }
.workflow-form-designer__workspace { display: grid; grid-template-columns: minmax(210px, 250px) minmax(360px, 1fr) minmax(280px, 340px); gap: 12px; align-items: start; }
.workflow-designer-preview { padding: 18px; border: 1px solid #d7e1e5; border-radius: 7px; background: #fff; }
@media (max-width: 1100px) { .workflow-form-designer__workspace { grid-template-columns: 220px minmax(0, 1fr); } .workflow-form-designer__workspace > :last-child { grid-column: 1 / -1; } }
@media (max-width: 720px) { .workflow-form-designer__bar { align-items: flex-start; flex-direction: column; padding-bottom: 10px; } .workflow-form-designer__workspace { grid-template-columns: 1fr; } .workflow-form-designer__workspace > :last-child { grid-column: auto; } }
</style>
