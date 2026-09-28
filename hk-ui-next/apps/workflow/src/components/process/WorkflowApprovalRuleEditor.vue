<script setup lang="ts">
import type {ApprovalRuleDescriptor, WorkflowProcessNode} from '@hk/core'

const props = defineProps<{node: WorkflowProcessNode; rules: ApprovalRuleDescriptor[]}>()

function changeRule() {
  const rule = props.rules.find(item => item.code === props.node.assigneeRuleCode)
  if (!rule) return
  const params: Record<string, unknown> = {}
  Object.entries(rule.parameterSchema).forEach(([key, type]) => {
    params[key] = type === 'string[]' ? [] : type === 'integer' ? 1 : type === 'boolean' ? true
      : key === 'emptyStrategy' ? 'FAIL' : key === 'source' ? 'APPLICANT' : ''
  })
  props.node.assigneeRuleParams = params
  props.node.assigneeDisplay = rule.name
}

function updateArray(key: string, value: string) {
  if (!props.node.assigneeRuleParams) props.node.assigneeRuleParams = {}
  props.node.assigneeRuleParams[key] = value.split(',').map(item => item.trim()).filter(Boolean)
}
</script>

<template>
  <div class="workflow-rule-editor">
    <label class="workflow-field"><span>人员规则</span><select v-model="node.assigneeRuleCode" class="workflow-select" @change="changeRule"><option v-for="rule in rules.filter(item => item.supportedNodes.includes(node.nodeType))" :key="rule.code" :value="rule.code">{{ rule.name }}</option></select></label>
    <template v-for="(type, key) in rules.find(item => item.code === node.assigneeRuleCode)?.parameterSchema || {}" :key="key">
      <label v-if="type === 'boolean'" class="workflow-rule-editor__check"><input v-model="node.assigneeRuleParams![key]" type="checkbox"> {{ key }}</label>
      <label v-else class="workflow-field"><span>{{ key }}</span>
        <input v-if="type === 'integer'" v-model.number="node.assigneeRuleParams![key]" class="workflow-input" min="0" type="number">
        <input v-else-if="type === 'string[]'" class="workflow-input" placeholder="多个值使用逗号分隔" :value="(node.assigneeRuleParams?.[key] as string[] || []).join(',')" @input="updateArray(String(key), ($event.target as HTMLInputElement).value)">
        <select v-else-if="key === 'emptyStrategy'" v-model="node.assigneeRuleParams![key]" class="workflow-select"><option value="FAIL">无人时失败</option><option value="SKIP">无人时跳过</option></select>
        <select v-else-if="key === 'source'" v-model="node.assigneeRuleParams![key]" class="workflow-select"><option value="APPLICANT">发起人</option><option value="APPLICANT_DEPARTMENT">发起人部门</option></select>
        <input v-else v-model.trim="node.assigneeRuleParams![key]" class="workflow-input">
      </label>
    </template>
  </div>
</template>

<style scoped>
.workflow-rule-editor { display: grid; gap: 12px; }
.workflow-rule-editor__check { display: flex; gap: 7px; align-items: center; color: #47606e; font-size: 13px; }
</style>
