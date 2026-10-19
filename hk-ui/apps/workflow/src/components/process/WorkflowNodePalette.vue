<script lang="ts" setup>
import type {WorkflowProcessNode} from '@hk/core'

defineEmits<{ add: [type: WorkflowProcessNode['nodeType']] }>()

const nodes: Array<{ type: WorkflowProcessNode['nodeType']; label: string }> = [
  {type: 'APPROVAL', label: '审批节点'},
  {type: 'COUNTERSIGN', label: '会签节点'},
  {type: 'CC', label: '抄送节点'},
  {type: 'CONDITION', label: '条件分支'},
  {type: 'PARALLEL', label: '并行分支'}
]

function startDrag(event: DragEvent, type: WorkflowProcessNode['nodeType']) {
  if (!event.dataTransfer) {
    return
  }
  event.dataTransfer.effectAllowed = 'copy'
  event.dataTransfer.setData('application/x-hk-workflow-node', type)
}
</script>

<template>
  <aside class="workflow-designer-pane">
    <div class="workflow-designer-pane__header"><h2>节点工具</h2></div>
    <div class="workflow-node-palette" data-button-access-managed>
      <button v-for="node in nodes" :key="node.type" class="workflow-node-palette__item"
              draggable="true" type="button" @click="$emit('add', node.type)"
              @dragstart="startDrag($event, node.type)">
        <span><i aria-hidden="true">⋮⋮</i>{{ node.label }}</span>
        <small>{{ node.type }}</small>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.workflow-node-palette {
  padding: 13px;
  display: grid;
  align-content: start;
  gap: 9px;
}

.workflow-node-palette__item {
  min-height: 54px;
  display: grid;
  align-content: center;
  gap: 3px;
  padding: 8px 10px;
  border: 1px solid #d6e2e7;
  border-radius: 6px;
  background: #fff;
  color: #284454;
  text-align: left;
  cursor: grab;
  transition: border-color .15s ease, background-color .15s ease, box-shadow .15s ease;
}

.workflow-node-palette__item:active {
  cursor: grabbing;
}

.workflow-node-palette__item:hover, .workflow-node-palette__item:focus-visible {
  border-color: var(--hk-primary, #07877b);
  background: var(--hk-primary-soft, #f1faf8);
  box-shadow: 0 0 0 2px color-mix(in srgb, var(--hk-primary, #07877b) 11%, transparent);
  outline: none;
}

.workflow-node-palette__item span {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  font-weight: 650;
}

.workflow-node-palette__item i {
  color: #8ca1ab;
  font-style: normal;
  font-size: 12px;
  letter-spacing: -2px;
}

.workflow-node-palette__item small {
  color: #78909b;
  font-size: 10px;
}
</style>
