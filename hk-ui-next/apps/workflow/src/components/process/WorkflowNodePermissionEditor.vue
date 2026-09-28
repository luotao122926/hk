<script setup lang="ts">
import type {WorkflowFormField, WorkflowProcessNode} from '@hk/core'

const props = defineProps<{node: WorkflowProcessNode; fields: WorkflowFormField[]}>()
const permissions = [
  {value: 'VISIBLE', label: '只读'},
  {value: 'HIDDEN', label: '隐藏'}
]

function update(key: string, value: string) {
  props.node.fieldPermissions = {...props.node.fieldPermissions, [key]: value}
}
</script>

<template>
  <section class="workflow-permission-editor">
    <header><strong>字段权限</strong></header>
    <div v-for="field in fields" :key="field.key" class="workflow-permission-editor__row">
      <span>{{ field.label }}</span>
      <select class="workflow-select" :value="node.fieldPermissions?.[field.key] || 'VISIBLE'" @change="update(field.key, ($event.target as HTMLSelectElement).value)">
        <option v-for="permission in permissions" :key="permission.value" :value="permission.value">{{ permission.label }}</option>
      </select>
    </div>
  </section>
</template>

<style scoped>
.workflow-permission-editor { display: grid; gap: 8px; padding-top: 12px; border-top: 1px solid #e1e9ec; }
.workflow-permission-editor__row { display: grid; grid-template-columns: minmax(0, 1fr) 112px; align-items: center; gap: 8px; color: #47606e; font-size: 12px; }
.workflow-permission-editor__row .workflow-select { min-height: 32px; padding-block: 4px; }
</style>
