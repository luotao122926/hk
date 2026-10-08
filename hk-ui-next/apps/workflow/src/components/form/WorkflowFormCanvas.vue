<script setup lang="ts">
import {ref} from 'vue'
import type {
  ColumnDataType,
  WorkflowFieldComponent,
  WorkflowFormField,
  WorkflowFormLayoutItem
} from '@hk/core'
import WorkflowFieldRenderer from './WorkflowFieldRenderer.vue'

interface FieldPreset {
  label: string
  dataType: ColumnDataType
  component: WorkflowFieldComponent
}

type DropPosition = 'before' | 'after'

const props = withDefaults(defineProps<{
  fields: WorkflowFormField[]
  layoutItems?: WorkflowFormLayoutItem[]
  fillColumns?: number
  selectedKey?: string
  readOnly?: boolean
}>(), {layoutItems: () => [], fillColumns: 2, readOnly: false})

const emit = defineEmits<{
  select: [key: string]
  remove: [key: string]
  move: [payload: {key: string; offset: number}]
  insert: [payload: {preset: FieldPreset; targetKey?: string; position?: DropPosition}]
  reorder: [payload: {key: string; targetKey?: string; position?: DropPosition}]
}>()

const draggedKey = ref('')
const dropTargetKey = ref('')
const dropPosition = ref<DropPosition>('after')
const canvasActive = ref(false)

function fieldSpan(key: string) {
  const configured = props.layoutItems.find(item => item.key === key)?.span || 1
  return Math.max(1, Math.min(configured, props.fillColumns))
}

function hasSupportedDrag(event: DragEvent) {
  const types = Array.from(event.dataTransfer?.types || [])
  return types.includes('application/x-hk-workflow-field-preset')
    || types.includes('application/x-hk-workflow-field-key')
}

function startFieldDrag(event: DragEvent, key: string) {
  if (props.readOnly || !event.dataTransfer) {
    event.preventDefault()
    return
  }
  draggedKey.value = key
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('application/x-hk-workflow-field-key', key)
}

function setDropTarget(event: DragEvent, key: string) {
  if (props.readOnly || !hasSupportedDrag(event)) return
  event.preventDefault()
  const target = event.currentTarget as HTMLElement
  const bounds = target.getBoundingClientRect()
  dropTargetKey.value = key
  dropPosition.value = event.clientY < bounds.top + bounds.height / 2 ? 'before' : 'after'
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = event.dataTransfer.types.includes('application/x-hk-workflow-field-preset')
      ? 'copy'
      : 'move'
  }
}

function enterDropTarget(event: DragEvent, key: string) {
  setDropTarget(event, key)
  if (!draggedKey.value || draggedKey.value === key) return
  emit('reorder', {key: draggedKey.value, targetKey: key, position: dropPosition.value})
}

function setCanvasActive(event: DragEvent) {
  if (props.readOnly || !hasSupportedDrag(event)) return
  event.preventDefault()
  canvasActive.value = true
}

function parsePreset(event: DragEvent) {
  const value = event.dataTransfer?.getData('application/x-hk-workflow-field-preset')
  if (!value) return undefined
  try {
    return JSON.parse(value) as FieldPreset
  } catch {
    return undefined
  }
}

function drop(event: DragEvent, targetKey?: string, position?: DropPosition) {
  if (props.readOnly) return
  event.preventDefault()
  const preset = parsePreset(event)
  if (preset) {
    emit('insert', {preset, targetKey, position})
  } else {
    const key = event.dataTransfer?.getData('application/x-hk-workflow-field-key') || draggedKey.value
    if (key) emit('reorder', {key, targetKey, position})
  }
  clearDragState()
}

function clearDragState() {
  draggedKey.value = ''
  dropTargetKey.value = ''
  dropPosition.value = 'after'
  canvasActive.value = false
}
</script>

<template>
  <section class="workflow-designer-pane workflow-form-canvas">
    <div class="workflow-designer-pane__header">
      <h2>填写布局</h2>
      <span>{{ fields.length }} 个字段 · {{ fillColumns }} 列画布</span>
    </div>
    <div class="workflow-form-canvas__viewport">
      <div class="workflow-form-canvas__grid"
           :class="{'workflow-form-canvas__grid--active': canvasActive}"
           :style="{gridTemplateColumns: `repeat(${fillColumns}, minmax(0, 1fr))`}"
           @dragenter="setCanvasActive" @dragover="setCanvasActive" @dragleave.self="canvasActive = false"
           @drop.self="drop($event)">
        <article v-for="(field, index) in fields" :key="field.key" class="workflow-form-canvas__field"
                 :class="{
                   'workflow-form-canvas__field--selected': selectedKey === field.key,
                   'workflow-form-canvas__field--dragging': draggedKey === field.key,
                   'workflow-form-canvas__field--drop-before': dropTargetKey === field.key && dropPosition === 'before',
                   'workflow-form-canvas__field--drop-after': dropTargetKey === field.key && dropPosition === 'after'
                 }"
                 :style="{gridColumn: `span ${fieldSpan(field.key)}`}"
                 @click="emit('select', field.key)"
                 @dragenter.stop="enterDropTarget($event, field.key)"
                 @dragover.stop="setDropTarget($event, field.key)"
                 @drop.stop="drop($event, field.key, dropPosition)">
          <header>
            <strong>
              <button v-if="!readOnly" class="workflow-form-canvas__drag-handle" draggable="true"
                      title="拖拽调整字段位置" type="button" @click.stop="emit('select', field.key)"
                      @dragend="clearDragState" @dragstart.stop="startFieldDrag($event, field.key)">⋮⋮</button>
              {{ field.label }}
            </strong>
            <small>{{ field.key }} · {{ field.component }} · {{ fieldSpan(field.key) }} 列</small>
          </header>
          <label class="workflow-field">
            <span>{{ field.label }} <b v-if="field.required">*</b></span>
            <WorkflowFieldRenderer :disabled="true" :field="field"/>
          </label>
          <footer v-if="!readOnly">
            <button :disabled="index === 0" title="上移" type="button" @click.stop="emit('move', {key: field.key, offset: -1})">↑</button>
            <button :disabled="index === fields.length - 1" title="下移" type="button" @click.stop="emit('move', {key: field.key, offset: 1})">↓</button>
            <button class="workflow-form-canvas__remove" title="删除字段" type="button" @click.stop="emit('remove', field.key)">×</button>
          </footer>
        </article>
        <div v-if="fields.length === 0" class="workflow-form-canvas__empty" @dragover="setCanvasActive" @drop="drop($event)">
          从左侧字段库拖入字段
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.workflow-form-canvas__viewport { min-height: 0; height: 100%; overflow: auto; padding: 14px; }
.workflow-form-canvas__grid { min-height: 100%; display: grid; align-content: start; gap: 12px; padding: 10px; border: 1px dashed #cbd9de; border-radius: 7px; background: rgba(248,251,252,.7); transition: border-color .15s ease, background .15s ease; }
.workflow-form-canvas__grid--active { border-color: #07877b; background: rgba(236,249,246,.8); }
.workflow-form-canvas__field { position: relative; min-width: 0; display: grid; gap: 12px; padding: 14px; border: 1px solid #dbe5e8; border-radius: 6px; background: #fff; cursor: pointer; transition: border-color .15s ease, box-shadow .15s ease, opacity .15s ease; }
.workflow-form-canvas__field:hover, .workflow-form-canvas__field--selected { border-color: #07877b; box-shadow: 0 0 0 2px rgba(7, 135, 123, .11); }
.workflow-form-canvas__field--dragging { opacity: .42; }
.workflow-form-canvas__field--drop-before::before,
.workflow-form-canvas__field--drop-after::after { content: ''; position: absolute; right: 0; left: 0; height: 3px; border-radius: 2px; background: #07877b; }
.workflow-form-canvas__field--drop-before::before { top: -7px; }
.workflow-form-canvas__field--drop-after::after { bottom: -7px; }
.workflow-form-canvas__field header { display: flex; justify-content: space-between; gap: 12px; }
.workflow-form-canvas__field header strong { display: flex; align-items: center; gap: 6px; min-width: 0; }
.workflow-form-canvas__drag-handle { width: 22px; height: 22px; display: inline-grid; place-items: center; padding: 0; border: 0; background: transparent; color: #8299a4; font-size: 12px; letter-spacing: -2px; cursor: grab; }
.workflow-form-canvas__drag-handle:active { cursor: grabbing; }
.workflow-form-canvas__field header small { color: #78909b; text-align: right; }
.workflow-form-canvas__field footer { position: absolute; top: 42px; right: 10px; display: flex; gap: 4px; }
.workflow-form-canvas__field footer button { width: 28px; height: 28px; border: 1px solid #c9d8de; border-radius: 5px; background: #fff; color: #425f6e; }
.workflow-form-canvas__remove { color: #b8322d !important; }
.workflow-form-canvas__empty { grid-column: 1 / -1; min-height: 240px; display: grid; place-items: center; border-radius: 6px; color: #738690; font-size: 13px; }
.workflow-field { padding-right: 90px; }
.workflow-field b { color: #c23934; }
@media (max-width: 720px) {
  .workflow-form-canvas__grid { grid-template-columns: minmax(0, 1fr) !important; }
  .workflow-form-canvas__field { grid-column: 1 / -1 !important; }
}
</style>
