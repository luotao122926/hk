<script setup lang="ts">
import {ref} from 'vue'
import {SystemButton} from '@hk/ui'
import type {ApprovalRuleDescriptor, WorkflowProcessEdge, WorkflowProcessNode} from '@hk/core'

const props = defineProps<{
  nodes: WorkflowProcessNode[]
  edges: WorkflowProcessEdge[]
  rules: ApprovalRuleDescriptor[]
  selectedIndex: number
}>()
const emit = defineEmits<{
  select: [index: number]
  'add-node': [payload: {type: WorkflowProcessNode['nodeType']; position: {x: number; y: number}}]
  'update-edges': [edges: WorkflowProcessEdge[]]
  'update:nodes': [nodes: WorkflowProcessNode[]]
}>()

const canvasRef = ref<HTMLElement | null>(null)
const dropActive = ref(false)
const dragging = ref<{nodeId: string; offsetX: number; offsetY: number} | null>(null)
const dragTarget = ref<HTMLElement | null>(null)
const connectSource = ref<string>()
const connecting = ref(false)

function position(node: WorkflowProcessNode) {
  return node.position || {x: 40, y: 40}
}

function hasNodeDrag(event: DragEvent) {
  return Array.from(event.dataTransfer?.types || []).includes('application/x-hk-workflow-node')
}

function activateDrop(event: DragEvent) {
  if (!hasNodeDrag(event)) return
  event.preventDefault()
  dropActive.value = true
  if (event.dataTransfer) event.dataTransfer.dropEffect = 'copy'
}

function dropNode(event: DragEvent) {
  if (!hasNodeDrag(event) || !canvasRef.value) return
  event.preventDefault()
  const type = event.dataTransfer?.getData('application/x-hk-workflow-node') as WorkflowProcessNode['nodeType']
  if (!['APPROVAL', 'COUNTERSIGN', 'CC', 'CONDITION', 'PARALLEL'].includes(type)) return
  const rect = canvasRef.value.getBoundingClientRect()
  emit('add-node', {
    type,
    position: {
      x: Math.max(8, event.clientX - rect.left + canvasRef.value.scrollLeft - 86),
      y: Math.max(8, event.clientY - rect.top + canvasRef.value.scrollTop - 38)
    }
  })
  dropActive.value = false
}

function beginDrag(event: PointerEvent, node: WorkflowProcessNode) {
  if (event.button !== 0) return
  const rect = canvasRef.value?.getBoundingClientRect()
  const current = position(node)
  if (!rect) return
  dragging.value = {
    nodeId: node.nodeId,
    offsetX: event.clientX - rect.left + (canvasRef.value?.scrollLeft || 0) - current.x,
    offsetY: event.clientY - rect.top + (canvasRef.value?.scrollTop || 0) - current.y
  }
  dragTarget.value = event.currentTarget as HTMLElement
  dragTarget.value.setPointerCapture(event.pointerId)
}

function drag(event: PointerEvent) {
  if (!dragging.value || !canvasRef.value) return
  const rect = canvasRef.value.getBoundingClientRect()
  const node = props.nodes.find(item => item.nodeId === dragging.value?.nodeId)
  if (!node) return
  const next = {
    x: Math.max(8, event.clientX - rect.left + canvasRef.value.scrollLeft - dragging.value.offsetX),
    y: Math.max(8, event.clientY - rect.top + canvasRef.value.scrollTop - dragging.value.offsetY)
  }
  emit('update:nodes', props.nodes.map(item => item.nodeId === node.nodeId
    ? {...item, position: next}
    : item))
}

function endDrag(event?: PointerEvent) {
  if (event && dragTarget.value?.hasPointerCapture(event.pointerId)) {
    dragTarget.value.releasePointerCapture(event.pointerId)
  }
  dragging.value = null
  dragTarget.value = null
}

function selectNode(index: number, node: WorkflowProcessNode) {
  if (connecting.value && !connectSource.value) {
    connectSource.value = node.nodeId
    emit('select', index)
    return
  }
  if (connecting.value && connectSource.value && connectSource.value !== node.nodeId) {
    const exists = props.edges.some(edge => edge.source === connectSource.value && edge.target === node.nodeId)
    if (!exists) emit('update-edges', [...props.edges, {source: connectSource.value, target: node.nodeId}])
    connectSource.value = undefined
    connecting.value = false
    return
  }
  emit('select', index)
}

function edgePoints(edge: WorkflowProcessEdge) {
  const source = props.nodes.find(node => node.nodeId === edge.source)
  const target = props.nodes.find(node => node.nodeId === edge.target)
  if (!source || !target) return null
  const start = position(source)
  const end = position(target)
  return {x1: start.x + 86, y1: start.y + 72, x2: end.x + 86, y2: end.y}
}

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
    <div class="workflow-designer-pane__header"><h2>流程画布</h2><div class="workflow-process-canvas__tools"><span>{{ nodes.length }} 个节点 · {{ edges.length }} 条连线</span><SystemButton size="compact" :variant="connecting ? 'primary' : 'ghost'" @click="connecting = !connecting; connectSource = undefined">{{ connecting ? '取消连线' : '连线模式' }}</SystemButton></div></div>
    <div ref="canvasRef" class="workflow-process-canvas"
         :class="{'workflow-process-canvas--drop-active': dropActive}"
         @dragenter="activateDrop" @dragover="activateDrop" @dragleave.self="dropActive = false" @drop="dropNode"
         @pointermove="drag" @pointerup="endDrag" @pointercancel="endDrag">
      <svg class="workflow-process-canvas__edges" aria-hidden="true">
        <defs><marker id="workflow-arrow" markerHeight="8" markerWidth="8" orient="auto" refX="6" refY="3"><path d="M0,0 L0,6 L6,3 z" fill="#7a9aa5"/></marker></defs>
        <line v-for="edge in edges" :key="`${edge.source}-${edge.target}`" v-bind="edgePoints(edge) || {}" marker-end="url(#workflow-arrow)"/>
      </svg>
      <article v-for="(node, index) in nodes" :key="node.nodeId" class="workflow-process-node"
              :style="{left: `${position(node).x}px`, top: `${position(node).y}px`}"
              :class="[`workflow-process-node--${node.nodeType.toLowerCase()}`, {'workflow-process-node--selected': selectedIndex === index}]"
              role="button" tabindex="0" @pointerdown="beginDrag($event, node)" @click="selectNode(index, node)"
              @keydown.enter="selectNode(index, node)">
        <span class="workflow-process-node__type">{{ node.nodeType }}</span>
        <strong>{{ node.label }}</strong>
        <small v-if="!['START','END'].includes(node.nodeType)">{{ ruleName(node) }}</small>
        <small v-if="['APPROVAL','COUNTERSIGN'].includes(node.nodeType)">{{ permissionSummary(node) }}</small>
      </article>
    </div>
  </section>
</template>

<style scoped>
.workflow-process-canvas { position: relative; min-height: 520px; padding: 8px; overflow: auto; background: linear-gradient(90deg, rgba(148,163,184,.08) 1px, transparent 1px), linear-gradient(rgba(148,163,184,.08) 1px, transparent 1px); background-size: 24px 24px; }
.workflow-process-canvas::after { content: ''; position: absolute; inset: 7px; z-index: 3; border: 1px dashed transparent; border-radius: 6px; pointer-events: none; transition: border-color .15s ease, background-color .15s ease; }
.workflow-process-canvas--drop-active::after { border-color: var(--hk-primary, #07877b); background: color-mix(in srgb, var(--hk-primary, #07877b) 5%, transparent); }
.workflow-process-canvas__edges { position: absolute; inset: 0; width: 100%; height: 100%; pointer-events: none; overflow: visible; }
.workflow-process-canvas__edges line { stroke: #7a9aa5; stroke-width: 2; }
.workflow-process-canvas__tools { display: flex; align-items: center; gap: 8px; }
.workflow-process-node { position: absolute; z-index: 1; width: 172px; min-height: 76px; padding: 12px 14px 12px 18px; display: grid; gap: 5px; border: 1px solid #b9cbd1; border-left: 4px solid #07877b; border-radius: 6px; background: #fff; color: #294756; text-align: left; cursor: grab; touch-action: none; user-select: none; }
.workflow-process-node:active { cursor: grabbing; }
.workflow-process-node--selected { border-color: #07877b; box-shadow: 0 0 0 3px rgba(7, 135, 123, .14); }
.workflow-process-node--start, .workflow-process-node--end { border-left-color: #4b7187; }
.workflow-process-node--countersign { border-left-color: #a46d00; }
.workflow-process-node--cc { border-left-color: #7d58a6; }
.workflow-process-node__type { color: #718995; font-size: 10px; }
.workflow-process-node small { color: #6f838e; }
</style>
