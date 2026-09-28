<script setup lang="ts">
import type {WorkflowFormField} from '@hk/core'
import WorkflowFieldRenderer from './WorkflowFieldRenderer.vue'

defineProps<{
  fields: WorkflowFormField[]
  selectedKey?: string
  readOnly?: boolean
}>()

defineEmits<{
  select: [key: string]
  remove: [key: string]
  move: [payload: {key: string; offset: number}]
}>()
</script>

<template>
  <section class="workflow-designer-pane workflow-form-canvas">
    <div class="workflow-designer-pane__header"><h2>填写布局</h2><span>{{ fields.length }} 个字段</span></div>
    <div v-if="fields.length" class="workflow-form-canvas__body">
      <article v-for="(field, index) in fields" :key="field.key" class="workflow-form-canvas__field"
               :class="{'workflow-form-canvas__field--selected': selectedKey === field.key}"
               @click="$emit('select', field.key)">
        <header><strong>{{ field.label }}</strong><small>{{ field.key }} · {{ field.component }}</small></header>
        <label class="workflow-field">
          <span>{{ field.label }} <b v-if="field.required">*</b></span>
          <WorkflowFieldRenderer :disabled="true" :field="field"/>
        </label>
        <footer v-if="!readOnly">
          <button :disabled="index === 0" title="上移" type="button" @click.stop="$emit('move', {key: field.key, offset: -1})">↑</button>
          <button :disabled="index === fields.length - 1" title="下移" type="button" @click.stop="$emit('move', {key: field.key, offset: 1})">↓</button>
          <button class="workflow-form-canvas__remove" title="删除字段" type="button" @click.stop="$emit('remove', field.key)">×</button>
        </footer>
      </article>
    </div>
    <div v-else class="workflow-empty">从左侧字段库添加字段</div>
  </section>
</template>

<style scoped>
.workflow-form-canvas__body { display: grid; gap: 10px; padding: 14px; }
.workflow-form-canvas__field { position: relative; display: grid; gap: 12px; padding: 14px; border: 1px solid #dbe5e8; border-radius: 6px; background: #fff; cursor: pointer; }
.workflow-form-canvas__field:hover, .workflow-form-canvas__field--selected { border-color: #07877b; box-shadow: 0 0 0 2px rgba(7, 135, 123, .11); }
.workflow-form-canvas__field header { display: flex; justify-content: space-between; gap: 12px; }
.workflow-form-canvas__field header small { color: #78909b; }
.workflow-form-canvas__field footer { position: absolute; top: 42px; right: 10px; display: flex; gap: 4px; }
.workflow-form-canvas__field footer button { width: 28px; height: 28px; border: 1px solid #c9d8de; border-radius: 5px; background: #fff; color: #425f6e; }
.workflow-form-canvas__remove { color: #b8322d !important; }
.workflow-field { padding-right: 90px; }
.workflow-field b { color: #c23934; }
</style>
