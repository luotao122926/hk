<script lang="ts" setup>
import {computed, watch} from 'vue'
import type {ApprovalRuleDescriptor, WorkflowProcessNode} from '@hk/core'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import WorkflowUserSelect from './WorkflowUserSelect.vue'

const props = defineProps<{ node: WorkflowProcessNode; rules: ApprovalRuleDescriptor[] }>()
const userIds = computed(() => (props.node.assigneeRuleParams?.userIds as Array<string | number> || []).map(String))

function updateUsers(value: string | number | Array<string | number> | null) {
  if (!props.node.assigneeRuleParams) {
    props.node.assigneeRuleParams = {}
  }
  const ids = value == null ? [] : (Array.isArray(value) ? value : [value]).map(String)
  props.node.assigneeRuleParams.userIds = props.node.nodeType === 'APPROVAL' ? ids.slice(0, 1) : ids
}

watch(() => [props.node, props.node.assigneeRuleCode] as const, () => {
  if (props.node.nodeType === 'APPROVAL' && props.node.assigneeRuleCode === 'SPECIFIED_USERS' && userIds.value.length > 1) {
    updateUsers(userIds.value[0])
  }
}, {immediate: true})

function changeRule() {
  const rule = props.rules.find(item => item.code === props.node.assigneeRuleCode)
  if (!rule) {
    return
  }
  const params: Record<string, unknown> = {}
  Object.entries(rule.parameterSchema).forEach(([key, type]) => {
    params[key] = type === 'string[]' ? [] : type === 'integer' ? 1 : type === 'boolean' ? true
        : key === 'emptyStrategy' ? 'FAIL' : key === 'source' ? 'APPLICANT' : ''
  })
  props.node.assigneeRuleParams = params
  props.node.assigneeDisplay = rule.name
}

function updateArray(key: string, value: string) {
  if (!props.node.assigneeRuleParams) {
    props.node.assigneeRuleParams = {}
  }
  props.node.assigneeRuleParams[key] = value.split(',').map(item => item.trim()).filter(Boolean)
}
</script>

<template>
  <div class="workflow-rule-editor">
    <label class="workflow-field"><span>人员规则</span>
      <SystemSelectField v-model="node.assigneeRuleCode"
                         :options="rules.filter(item => item.supportedNodes.includes(node.nodeType)).map(rule => ({value: rule.code, label: rule.name}))"
                         @change="changeRule"/>
    </label>
    <template v-for="(type, key) in rules.find(item => item.code === node.assigneeRuleCode)?.parameterSchema || {}"
              :key="key">
      <label v-if="type === 'boolean'" class="workflow-rule-editor__check"><input
          v-model="node.assigneeRuleParams![key]" type="checkbox"> {{ key }}</label>
      <label v-else class="workflow-field"><span>{{ key === 'userIds' ? '指定人员' : key }}</span>
        <WorkflowUserSelect v-if="key === 'userIds'"
                            :model-value="node.nodeType === 'APPROVAL' ? userIds[0] || null : userIds"
                            :multiple="node.nodeType !== 'APPROVAL'" @update:model-value="updateUsers"/>
        <input v-else-if="type === 'integer'" v-model.number="node.assigneeRuleParams![key]" class="workflow-input"
               min="0" type="number">
        <input v-else-if="type === 'string[]'" :value="(node.assigneeRuleParams?.[key] as string[] || []).join(',')"
               class="workflow-input"
               placeholder="多个值使用逗号分隔"
               @input="updateArray(String(key), ($event.target as HTMLInputElement).value)">
        <SystemSelectField v-else-if="key === 'emptyStrategy'" v-model="node.assigneeRuleParams![key]"
                           :options="[{value: 'FAIL', label: '无人时失败'}, {value: 'SKIP', label: '无人时跳过'}]"/>
        <SystemSelectField v-else-if="key === 'source'" v-model="node.assigneeRuleParams![key]"
                           :options="[{value: 'APPLICANT', label: '发起人'}, {value: 'APPLICANT_DEPARTMENT', label: '发起人部门'}]"/>
        <input v-else v-model.trim="node.assigneeRuleParams![key]" class="workflow-input">
      </label>
    </template>
  </div>
</template>

<style scoped>
.workflow-rule-editor {
  display: grid;
  gap: 12px;
}

.workflow-rule-editor__check {
  display: flex;
  gap: 7px;
  align-items: center;
  color: #47606e;
  font-size: 13px;
}
</style>
