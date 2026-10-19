<script lang="ts" setup>
import type {
  WorkflowBranchCondition,
  WorkflowConditionField,
  WorkflowDataField,
  WorkflowProcessEdge,
  WorkflowProcessNode
} from '@hk/core'
import {DataType} from '@hk/core'
import {computed} from 'vue'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue'
import WorkflowDynamicField from '../form/WorkflowDynamicField.vue'
import WorkflowUserSelect from './WorkflowUserSelect.vue'

const edges = defineModel<WorkflowProcessEdge[]>('edges', {required: true})
const props = defineProps<{
  node: WorkflowProcessNode;
  selectedEdgeId?: string;
  nodes: WorkflowProcessNode[];
  fields: WorkflowConditionField[];
  enumServicePrefix: string
}>()
const branches = computed(() => edges.value.filter(edge => edge.source === props.node.nodeId && (!props.selectedEdgeId || edge.id === props.selectedEdgeId)))
const priorityOptions = computed(() => edges.value.filter(edge => edge.source === props.node.nodeId && !edge.defaultFlow).map((_, index) => ({
  value: index,
  label: `优先级${index + 1}`
})))

function priority(edge: WorkflowProcessEdge) {
  return edges.value.filter(item => item.source === edge.source && !item.defaultFlow).indexOf(edge)
}

function setPriority(edge: WorkflowProcessEdge, value: unknown) {
  const routes = edges.value.filter(item => item.source === edge.source)
  routes.splice(routes.indexOf(edge), 1)
  routes.splice(Number(value), 0, edge)
  let index = 0
  edges.value = edges.value.map(item => item.source === edge.source ? routes[index++] : item)
}

const fieldOptions = computed(() => props.fields.filter(field => !['description', 'date-range', 'datetime-range'].includes(field.component))
    .map(field => ({value: field.key, label: field.label})))
const labels: Record<string, string> = {
  EQ: '等于',
  NE: '不等于',
  GT: '大于',
  GTE: '大于等于',
  LT: '小于',
  LTE: '小于等于',
  CONTAINS: '包含',
  NOT_CONTAINS: '不包含'
}

function field(edge: WorkflowProcessEdge) {
  return props.fields.find(item => item.key === edge.condition?.field)
}

function operators(edge: WorkflowProcessEdge) {
  const selected = field(edge)
  const values = selected && new Set<string>([DataType.NUMBER, DataType.DATE, DataType.DATETIME]).has(selected.dataType)
      ? ['EQ', 'NE', 'GT', 'GTE', 'LT', 'LTE']
      : selected && (selected.dataType === DataType.STRING || ['user', 'users', 'checkbox', 'departments'].includes(selected.component))
          ? ['EQ', 'NE', 'CONTAINS', 'NOT_CONTAINS'] : ['EQ', 'NE']
  return values.map(value => ({value, label: labels[value]}))
}

function update(edge: WorkflowProcessEdge, changes: Partial<WorkflowProcessEdge>) {
  edges.value = edges.value.map(item => item === edge ? {...item, ...changes} : item)
}

function selectField(edge: WorkflowProcessEdge, key: unknown) {
  update(edge, {
    defaultFlow: false,
    condition: key ? {field: String(key), operator: 'EQ', value: undefined} : undefined
  })
}

function setCondition(edge: WorkflowProcessEdge, changes: Partial<WorkflowBranchCondition>) {
  if (edge.condition) {
    update(edge, {condition: {...edge.condition, ...changes}})
  }
}

function valueField(edge: WorkflowProcessEdge): WorkflowDataField {
  const selected = field(edge)!
  const component = ['users', 'user', 'checkbox', 'radio', 'departments', 'department'].includes(selected.component)
      ? 'select'
      : selected.component
  return {
    key: selected.key,
    label: selected.label,
    dataType: selected.dataType as WorkflowDataField['dataType'],
    component,
    dataSource: selected.dataSource,
    props: {...selected.props, min: undefined, max: undefined, minLength: undefined, maxLength: undefined}
  }
}

function setDefault(edge: WorkflowProcessEdge, checked: boolean) {
  edges.value = edges.value.map(item => item.source === edge.source
      ? {
        ...item,
        defaultFlow: item === edge && checked,
        condition: item === edge && checked ? undefined : item.condition
      } : item)
}
</script>

<template>
  <section class="workflow-branch-editor">
    <strong>分支条件</strong>
    <p class="workflow-branch-editor__hint">{{
        node.nodeType === 'PARALLEL' ? '执行所有匹配的分支；未配置条件的分支始终执行。' : '按连线顺序执行首个匹配分支；可设置一条默认分支。'
      }}</p>
    <p v-if="!branches.length" class="workflow-branch-editor__hint">请先在画布上连接后续节点。</p>
    <section v-for="edge in branches" :key="edge.target" class="workflow-branch-editor__route">
      <strong>→ {{
          nodes.find(item => item.branchEdgeId === edge.id)?.label || edge.label || nodes.find(item => item.nodeId === edge.target)?.label || edge.target
        }}</strong>
      <label v-if="node.nodeType === 'CONDITION' && !edge.defaultFlow" class="workflow-field"><span>优先级</span>
        <SystemSelectField :clearable="false" :model-value="priority(edge)" :options="priorityOptions"
                           @update:model-value="setPriority(edge, $event)"/>
      </label>
      <label v-if="node.nodeType === 'CONDITION'" class="workflow-branch-editor__default">
        <input :checked="edge.defaultFlow" type="checkbox"
               @change="setDefault(edge, ($event.target as HTMLInputElement).checked)">默认分支
      </label>
      <template v-if="!edge.defaultFlow">
        <label class="workflow-field"><span>表单字段</span>
          <SystemSelectField :model-value="edge.condition?.field" :options="fieldOptions" placeholder="请选择判断字段"
                             @update:model-value="selectField(edge, $event)"/>
        </label>
        <template v-if="field(edge)">
          <label class="workflow-field"><span>比较方式</span>
            <SystemSelectField :clearable="false" :model-value="edge.condition?.operator" :options="operators(edge)"
                               @update:model-value="setCondition(edge, {operator: $event as WorkflowBranchCondition['operator']})"/>
          </label>
          <label class="workflow-field"><span>比较值</span>
            <WorkflowUserSelect v-if="['user', 'users'].includes(field(edge)!.component)"
                                :model-value="edge.condition?.value as string | number | null"
                                @update:model-value="setCondition(edge, {value: $event})"/>
            <SystemDatePicker v-else-if="new Set<string>([DataType.DATE, DataType.DATETIME]).has(field(edge)!.dataType)"
                              :model-value="String(edge.condition?.value ?? '')"
                              :type="field(edge)!.dataType === DataType.DATE ? 'date' : 'datetime-local'"
                              @update:model-value="setCondition(edge, {value: $event})"/>
            <WorkflowDynamicField v-else :enum-service-prefix="enumServicePrefix" :field="valueField(edge)"
                                  :model-value="edge.condition?.value"
                                  @update:model-value="setCondition(edge, {value: $event})"/>
          </label>
        </template>
      </template>
    </section>
  </section>
</template>

<style scoped>
.workflow-branch-editor {
  display: grid;
  gap: 12px;
  color: #47606e;
  font-size: 13px;
}

.workflow-branch-editor__route {
  display: grid;
  gap: 12px;
  padding: 12px;
  border: 1px solid var(--theme-border, #dce6ec);
  border-radius: 10px;
  min-width: 0;
}

.workflow-branch-editor__hint {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
}

.workflow-branch-editor__default {
  display: flex;
  align-items: center;
  gap: 7px;
}
</style>
