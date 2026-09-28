<script setup lang="ts">
import type {ApprovalRuleDescriptor, WorkflowProcessEdge, WorkflowProcessNode} from '@hk/core'

const props = defineProps<{
  nodes: WorkflowProcessNode[]
  edges: WorkflowProcessEdge[]
  rules: ApprovalRuleDescriptor[]
  selectedIndex: number
}>()
defineEmits<{select: [index: number]}>()

function ruleName(node: WorkflowProcessNode) {
  return props.rules.find(rule => rule.code === node.assigneeRuleCode)?.name || node.assigneeRuleCode || '无需人员规则'
}

function permissionSummary(node: WorkflowProcessNode) {
  const values = Object.values(node.fieldPermissions || {})
  return values.length ? `${values.length} 个字段权限` : '默认字段权限'
}
</script>

<template>
  <section class="workflow-designer-pane">
    <div class="workflow-designer-pane__header"><h2>流程画布</h2><span>{{ nodes.length }} 个节点 · {{ edges.length }} 条连线</span></div>
    <div class="workflow-process-canvas">
      <button v-for="(node, index) in nodes" :key="node.nodeId" class="workflow-process-node"
              :class="[`workflow-process-node--${node.nodeType.toLowerCase()}`, {'workflow-process-node--selected': selectedIndex === index}]"
              type="button" @click="$emit('select', index)">
        <span class="workflow-process-node__type">{{ node.nodeType }}</span>
        <strong>{{ node.label }}</strong>
        <small v-if="!['START','END'].includes(node.nodeType)">{{ ruleName(node) }}</small>
        <small v-if="['APPROVAL','COUNTERSIGN'].includes(node.nodeType)">{{ permissionSummary(node) }}</small>
      </button>
    </div>
  </section>
</template>

<style scoped>
.workflow-process-canvas { padding: 20px; display: grid; gap: 25px; justify-items: center; }
.workflow-process-node { position: relative; width: min(360px, 100%); min-height: 76px; padding: 12px 14px 12px 18px; display: grid; gap: 5px; border: 1px solid #b9cbd1; border-left: 4px solid #07877b; border-radius: 6px; background: #fff; color: #294756; text-align: left; }
.workflow-process-node:not(:last-child)::after { content: "↓"; position: absolute; left: 50%; bottom: -24px; color: #718995; font-weight: 800; }
.workflow-process-node--selected { border-color: #07877b; box-shadow: 0 0 0 3px rgba(7, 135, 123, .14); }
.workflow-process-node--start, .workflow-process-node--end { border-left-color: #4b7187; }
.workflow-process-node--countersign { border-left-color: #a46d00; }
.workflow-process-node--cc { border-left-color: #7d58a6; }
.workflow-process-node__type { color: #718995; font-size: 10px; }
.workflow-process-node small { color: #6f838e; }
</style>
