<script lang="ts" setup>
import {computed} from 'vue'
import type {WorkflowDataNode} from '@hk/core'

const props = withDefaults(defineProps<{
  fields: WorkflowDataNode[]
  permissions?: Record<string, string>
  prefix?: string
}>(), {permissions: () => ({}), prefix: ''})
const visible = computed(() => props.fields.filter(node => props.permissions[props.prefix + node.field.key] !== 'HIDDEN'))

function value(node: WorkflowDataNode): string {
  const data = node.displayValue
  if (data == null || data === '') {
    return '-'
  }
  if (Array.isArray(data)) {
    return data.map(String).join('、')
  }
  return String(data)
}
</script>

<template>
  <dl class="workflow-data-detail">
    <div v-for="node in visible" :key="node.field.key"
         :class="{'workflow-data-detail__field--wide': node.nodeType !== 'FIELD'}"
         class="workflow-data-detail__field">
      <dt>{{ node.field.label }}</dt>
      <dd v-if="node.nodeType === 'OBJECT'">
        <WorkflowDataDetail :fields="node.children" :permissions="permissions" :prefix="prefix + node.field.key + '.'"/>
      </dd>
      <dd v-else-if="node.nodeType === 'DATASET'" class="workflow-data-detail__dataset">
        <table>
          <thead>
          <tr>
            <th v-for="field in node.field.children.filter(field => permissions[prefix + node.field.key + '.' + field.key] !== 'HIDDEN')"
                :key="field.key">{{ field.label }}
            </th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, index) in node.children" :key="index">
            <td v-for="cell in row.children.filter(cell => permissions[prefix + node.field.key + '.' + cell.field.key] !== 'HIDDEN')"
                :key="cell.field.key">
              <WorkflowDataDetail v-if="cell.nodeType !== 'FIELD'" :fields="[cell]" :permissions="permissions"
                                  :prefix="prefix + node.field.key + '.'"/>
              <span v-else>{{ value(cell) }}</span>
            </td>
          </tr>
          </tbody>
        </table>
        <p v-if="!node.children.length" class="workflow-data-detail__empty">暂无明细</p>
      </dd>
      <dd v-else>{{ value(node) }}</dd>
    </div>
  </dl>
</template>

<style scoped>
.workflow-data-detail {
  margin: 0;
  display: grid;
  gap: 15px;
  font-size: 13px;
}

.workflow-data-detail__field {
  display: grid;
  grid-template-columns: minmax(100px, 25%) minmax(0, 1fr);
  gap: 18px;
  min-width: 0;
  line-height: 1.6;
}

dt {
  color: var(--hk-text-soft);
}

dd {
  margin: 0;
  min-width: 0;
  overflow-wrap: anywhere;
  white-space: pre-wrap;
}

.workflow-data-detail__field--wide {
  grid-template-columns: minmax(0, 1fr);
  gap: 7px;
}

.workflow-data-detail__dataset {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  text-align: left;
  padding: 8px 10px;
  border: 1px solid var(--theme-border, #dce6ec);
  background: transparent;
  font-weight: normal;
}

.workflow-data-detail__empty {
  color: var(--hk-text-soft);
}
</style>
