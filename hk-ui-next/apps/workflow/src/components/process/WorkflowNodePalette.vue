<script setup lang="ts">
import {SystemButton} from '@hk/ui'
import type {WorkflowProcessNode} from '@hk/core'

defineEmits<{add: [type: WorkflowProcessNode['nodeType']]}>()

const nodes: Array<{type: WorkflowProcessNode['nodeType']; label: string}> = [
  {type: 'APPROVAL', label: '审批节点'},
  {type: 'COUNTERSIGN', label: '会签节点'},
  {type: 'CC', label: '抄送节点'}
]
</script>

<template>
  <aside class="workflow-designer-pane">
    <div class="workflow-designer-pane__header"><h2>节点工具</h2></div>
    <div class="workflow-node-palette">
      <SystemButton v-for="node in nodes" :key="node.type" variant="secondary" @click="$emit('add', node.type)">
        {{ node.label }}
      </SystemButton>
    </div>
  </aside>
</template>

<style scoped>
.workflow-node-palette { padding: 13px; display: grid; gap: 9px; }
</style>
