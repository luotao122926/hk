<script lang="ts" setup>
import {computed, nextTick, shallowRef, useId, useTemplateRef} from 'vue'
import {SystemButton} from '@hk/ui'
import type {ApprovalRuleDescriptor, WorkflowProcessEdge, WorkflowProcessNode} from '@hk/core'
import {nodeHeight, PROCESS_CARD_WIDTH} from '../../utils/workflow-process-graph'
import WorkflowConnectionMenu from './WorkflowConnectionMenu.vue'
import type {WorkflowApprovalNodeProgress} from '../../utils/workflow-approval-path'

const props = defineProps<{
  nodes: WorkflowProcessNode[]
  edges: WorkflowProcessEdge[]
  rules: ApprovalRuleDescriptor[]
  selectedIndex: number
  readOnly?: boolean
  overview?: boolean
  progress?: Record<string, WorkflowApprovalNodeProgress>
}>()
const emit = defineEmits<{
  select: [index: number]
  'add-node': [payload: { type: WorkflowProcessNode['nodeType']; position: { x: number; y: number } }]
  'insert-node': [payload: { edgeIndex: number; type: WorkflowProcessNode['nodeType']; label?: string }]
  'add-branch': [id: string]
  layout: []
  'update-edges': [edges: WorkflowProcessEdge[]]
  'update:nodes': [nodes: WorkflowProcessNode[]]
}>()
const canvasRef = useTemplateRef<HTMLElement>('canvasRef')
const arrowId = `workflow-arrow-${useId()}`
const zoom = shallowRef(100)
const scale = computed(() => zoom.value / 100)
const dropActive = shallowRef(false)
const dragging = shallowRef<{ nodeId: string; offsetX: number; offsetY: number; element: HTMLElement } | null>(null)
const connecting = shallowRef(false)
const connectSource = shallowRef<string>()
const menu = shallowRef<{ edgeIndex: number; x: number; y: number } | null>(null)
const nodeMap = computed(() => new Map(props.nodes.map(node => [node.nodeId, node])))
const bounds = computed(() => ({
  width: Math.max(640, ...props.nodes.map(node => position(node).x + PROCESS_CARD_WIDTH + 80)),
  height: Math.max(540, ...props.nodes.map(node => position(node).y + nodeHeight(node) + 100))
}))
const connections = computed(() => props.edges.flatMap((edge, index) => {
  const source = nodeMap.value.get(edge.source), target = nodeMap.value.get(edge.target)
  if (!source || !target) {
    return []
  }
  const a = position(source), b = position(target)
  const x1 = a.x + PROCESS_CARD_WIDTH / 2, y1 = a.y + nodeHeight(source)
  const x2 = b.x + PROCESS_CARD_WIDTH / 2, y2 = b.y
  const middle = (y1 + y2) / 2
  const split = source.gatewayRole === 'SPLIT', join = target.gatewayRole === 'JOIN'
  const turn = split ? y1 + 24 : join ? y2 - 24 : middle
  return [{
    edge, index, path: `M ${x1} ${y1} V ${turn} H ${x2} V ${y2}`,
    x: split ? x2 : join ? x1 : (x1 + x2) / 2,
    y: split ? (turn + y2) / 2 : join ? (y1 + turn) / 2 : middle
  }]
}))
const names: Record<string, string> = {
  START: '申请人',
  END: '流程结束',
  APPROVAL: '审批人',
  COUNTERSIGN: '会签',
  CC: '抄送人',
  CONDITION: '条件分支',
  PARALLEL: '并行分支'
}
const operators: Record<string, string> = {
  EQ: '等于',
  NE: '不等于',
  GT: '大于',
  GTE: '大于等于',
  LT: '小于',
  LTE: '小于等于',
  CONTAINS: '包含',
  NOT_CONTAINS: '不包含'
}

function position(node: WorkflowProcessNode) {
  return node.position || {x: 40, y: 40}
}

function point(event: MouseEvent | DragEvent) {
  const element = canvasRef.value!, rect = element.getBoundingClientRect()
  return {
    x: (event.clientX - rect.left + element.scrollLeft) / scale.value,
    y: (event.clientY - rect.top + element.scrollTop) / scale.value
  }
}

async function changeZoom(value: number) {
  const element = canvasRef.value, oldScale = scale.value
  const center = element ? {
    x: (element.scrollLeft + element.clientWidth / 2) / oldScale,
    y: (element.scrollTop + element.clientHeight / 2) / oldScale
  } : null
  zoom.value = Math.max(25, Math.min(200, value))
  menu.value = null
  await nextTick()
  if (element && center) {
    element.scrollTo(Math.max(0, center.x * scale.value - element.clientWidth / 2), Math.max(0, center.y * scale.value - element.clientHeight / 2))
  }
}

function activateDrop(event: DragEvent) {
  if (props.readOnly || !Array.from(event.dataTransfer?.types || []).includes('application/x-hk-workflow-node')) {
    return
  }
  event.preventDefault();
  dropActive.value = true
}

function dropNode(event: DragEvent) {
  if (props.readOnly || !canvasRef.value) {
    return
  }
  const type = event.dataTransfer?.getData('application/x-hk-workflow-node') as WorkflowProcessNode['nodeType']
  if (!['APPROVAL', 'COUNTERSIGN', 'CC', 'CONDITION', 'PARALLEL'].includes(type)) {
    return
  }
  event.preventDefault()
  const p = point(event)
  emit('add-node', {type, position: {x: Math.max(8, p.x - 100), y: Math.max(8, p.y - 42)}})
  dropActive.value = false
}

function beginDrag(event: PointerEvent, node: WorkflowProcessNode) {
  if (props.readOnly || connecting.value || event.button !== 0 || !canvasRef.value) {
    return
  }
  const p = point(event), current = position(node), element = event.currentTarget as HTMLElement
  dragging.value = {nodeId: node.nodeId, offsetX: p.x - current.x, offsetY: p.y - current.y, element}
  element.setPointerCapture(event.pointerId)
}

function drag(event: PointerEvent) {
  if (!dragging.value || !canvasRef.value) {
    return
  }
  const p = point(event), state = dragging.value
  emit('update:nodes', props.nodes.map(node => node.nodeId === state.nodeId ? {
    ...node,
    position: {x: Math.max(8, p.x - state.offsetX), y: Math.max(8, p.y - state.offsetY)}
  } : node))
}

function endDrag(event: PointerEvent) {
  if (dragging.value?.element.hasPointerCapture(event.pointerId)) {
    dragging.value.element.releasePointerCapture(event.pointerId)
  }
  dragging.value = null
}

function selectNode(index: number, node: WorkflowProcessNode) {
  menu.value = null
  if (connecting.value) {
    if (!connectSource.value) {
      connectSource.value = node.nodeId;
      emit('select', index);
      return
    }
    if (connectSource.value !== node.nodeId && !props.edges.some(edge => edge.source === connectSource.value && edge.target === node.nodeId)) {
      emit('update-edges', [...props.edges, {source: connectSource.value, target: node.nodeId}])
    }
    connecting.value = false;
    connectSource.value = undefined
  }
  emit('select', index)
}

function summary(node: WorkflowProcessNode) {
  if (props.overview) {
    return props.progress?.[node.nodeId]?.participants || props.progress?.[node.nodeId]?.label || ''
  }
  if (node.gatewayRole === 'ROUTE') {
    const edge = props.edges.find(item => item.id === node.branchEdgeId)
    if (edge?.defaultFlow) {
      return '其他条件未满足时进入此路径'
    }
    return edge?.condition ? `${edge.condition.field} ${operators[edge.condition.operator]} ${String(edge.condition.value ?? '')}` : '请设置条件'
  }
  return props.rules.find(rule => rule.code === node.assigneeRuleCode)?.name || node.assigneeDisplay || '点击配置'
}

function openMenu(event: MouseEvent, edgeIndex: number) {
  if (props.readOnly) {
    return
  }
  const rect = (event.currentTarget as HTMLElement).getBoundingClientRect()
  menu.value = {edgeIndex, x: rect.right + 8, y: rect.top}
}

function routePriority(node: WorkflowProcessNode) {
  const routes = props.edges.filter(edge => edge.source === node.branchOwnerId)
  const index = routes.findIndex(edge => edge.id === node.branchEdgeId)
  return routes[index]?.defaultFlow ? '默认' : `优先级${index + 1}`
}
</script>

<template>
  <section :class="{'workflow-designer-pane--overview': overview}" class="workflow-designer-pane">
    <div class="workflow-designer-pane__header"><h2>{{ overview ? '审批路径' : '流程画布' }}</h2>
      <div class="workflow-process-canvas__tools" data-button-access-managed>
        <SystemButton :disabled="zoom <= 25" aria-label="缩小画布" size="compact" @click="changeZoom(zoom - 10)">−
        </SystemButton>
        <label class="workflow-process-zoom"><input :value="zoom" aria-label="画布缩放百分比" max="200" min="25"
                                                    type="number"
                                                    @change="changeZoom(Number(($event.target as HTMLInputElement).value) || 100)"><span>%</span></label>
        <SystemButton :disabled="zoom >= 200" aria-label="放大画布" size="compact" @click="changeZoom(zoom + 10)">＋
        </SystemButton>
        <SystemButton size="compact" variant="ghost" @click="changeZoom(100)">重置缩放</SystemButton>
        <SystemButton v-if="!overview" :disabled="readOnly" size="compact" variant="ghost" @click="emit('layout')">
          自动排版
        </SystemButton>
        <SystemButton v-if="!overview" :disabled="readOnly" :variant="connecting ? 'primary' : 'ghost'" size="compact"
                      @click="connecting = !connecting; connectSource = undefined">{{
            connecting ? '取消连线' : '连线模式'
          }}
        </SystemButton>
      </div>
    </div>
    <div ref="canvasRef" :class="{'workflow-process-canvas--drop-active': dropActive}" class="workflow-process-canvas"
         @dragenter="activateDrop" @dragover="activateDrop" @drop="dropNode" @pointercancel="endDrag"
         @pointermove="drag" @pointerup="endDrag" @scroll="menu = null" @dragleave.self="dropActive = false">
      <div :style="{width: `${bounds.width * scale}px`, height: `${bounds.height * scale}px`}"
           class="workflow-process-space"
           data-button-access-managed>
        <div :style="{width: `${bounds.width}px`, height: `${bounds.height}px`, transform: `scale(${scale})`}"
             class="workflow-process-stage">
          <svg aria-hidden="true" class="workflow-process-canvas__edges">
            <defs>
              <marker :id="arrowId" markerHeight="8" markerWidth="8" orient="auto" refX="6" refY="3">
                <path d="M0,0 L0,6 L6,3 z" fill="currentColor"/>
              </marker>
            </defs>
            <path v-for="connection in connections" :key="`${connection.edge.source}-${connection.edge.target}`"
                  :d="connection.path" :marker-end="`url(#${arrowId})`"/>
          </svg>
          <template v-if="!readOnly">
            <button v-for="connection in connections"
                    :key="`insert-${connection.edge.source}-${connection.edge.target}`"
                    :aria-label="`在${nodeMap.get(connection.edge.source)?.label}之后插入节点`"
                    :style="{left: `${connection.x}px`, top: `${connection.y}px`}"
                    class="workflow-connection-add"
                    @click.stop="openMenu($event, connection.index)">＋
            </button>
          </template>
          <article v-for="(node, index) in nodes" :key="node.nodeId"
                   :aria-label="overview ? `${node.label}，${progress?.[node.nodeId]?.label || ''}，${progress?.[node.nodeId]?.participants || ''}` : undefined"
                   :class="[`workflow-process-node--${node.nodeType.toLowerCase()}`, `workflow-process-node--${node.gatewayRole?.toLowerCase() || 'task'}`, {'workflow-process-node--selected': selectedIndex === index}, overview && `workflow-process-node--${progress?.[node.nodeId]?.state.toLowerCase()}`]"
                   :role="overview ? 'group' : 'button'"
                   :style="{left: `${position(node).x}px`, top: `${position(node).y}px`, height: `${nodeHeight(node)}px`}"
                   :tabindex="overview ? -1 : 0"
                   class="workflow-process-node"
                   @click="selectNode(index, node)" @pointerdown="beginDrag($event, node)"
                   @keydown.enter="selectNode(index, node)">
            <template v-if="node.gatewayRole === 'SPLIT'"><span>{{ node.label }}</span><span v-if="overview"
                                                                                             class="workflow-process-node__status">{{
                progress?.[node.nodeId]?.label
              }}</span>
              <button v-else-if="!readOnly" class="workflow-branch-add" @pointerdown.stop
                      @click.stop="emit('add-branch', node.nodeId)">
                ＋添加{{ node.nodeType === 'CONDITION' ? '条件' : '路径' }}
              </button>
            </template>
            <template v-else-if="node.gatewayRole === 'JOIN'"><span class="workflow-join-label">汇合<span
                v-if="overview"> · {{ progress?.[node.nodeId]?.label }}</span></span></template>
            <template v-else>
              <div class="workflow-process-node__heading">
                <strong>{{ ['START', 'END'].includes(node.nodeType) ? names[node.nodeType] : node.label }}</strong><span
                  v-if="overview">{{ progress?.[node.nodeId]?.label }}</span><span
                  v-else-if="node.gatewayRole === 'ROUTE'">{{ routePriority(node) }}</span></div>
              <div class="workflow-process-node__body"><span>{{
                  !overview && ['START', 'END'].includes(node.nodeType) ? node.label : summary(node)
                }}</span><span v-if="!overview && node.nodeType !== 'END'" aria-hidden="true">›</span></div>
            </template>
          </article>
        </div>
      </div>
    </div>
    <WorkflowConnectionMenu v-if="menu && !readOnly" :x="menu.x" :y="menu.y" @close="menu = null"
                            @select="emit('insert-node', {edgeIndex: menu!.edgeIndex, ...$event}); menu = null"/>
  </section>
</template>

<style scoped>
.workflow-designer-pane {
  display: flex;
  flex-direction: column;
  min-height: 0;
  min-width: 0;
}

.workflow-designer-pane__header {
  flex: 0 0 auto;
  flex-wrap: wrap;
  gap: 8px;
}

.workflow-process-canvas__tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.workflow-process-zoom {
  display: flex;
  align-items: center;
  gap: 2px;
  color: var(--theme-text, #38566d);
  font-size: 13px;
}

.workflow-process-zoom input {
  width: 48px;
  border: 0;
  background: transparent;
  color: inherit;
  text-align: center;
  font: inherit;
  appearance: textfield;
}

.workflow-process-zoom input::-webkit-inner-spin-button {
  appearance: none;
}

.workflow-process-canvas {
  position: relative;
  flex: 1 1 0;
  min-height: 0;
  overflow: auto;
  background: var(--theme-page-bg, #f3f6f8);
}

.workflow-process-canvas--drop-active {
  outline: 2px dashed var(--hk-primary, #07877b);
  outline-offset: -4px;
}

.workflow-process-space {
  position: relative;
  min-width: 100%;
}

.workflow-process-stage {
  position: absolute;
  top: 0;
  left: 0;
  transform-origin: top left;
}

.workflow-process-canvas__edges {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: visible;
  color: #9aabb6;
}

.workflow-process-canvas__edges > path {
  stroke: currentColor;
  stroke-width: 1.5;
  fill: none;
}

.workflow-process-node {
  box-sizing: border-box;
  position: absolute;
  z-index: 1;
  width: 200px;
  border: 1px solid var(--theme-border, #cedbe3);
  border-top: 3px solid var(--hk-primary, #07877b);
  border-radius: 7px;
  background: var(--theme-panel-bg, #fff);
  color: var(--theme-text, #294756);
  text-align: left;
  cursor: grab;
  touch-action: none;
  user-select: none;
  overflow: hidden;
}

.workflow-process-node:focus-visible, .workflow-connection-add:focus-visible {
  outline: 2px solid var(--hk-primary, #07877b);
  outline-offset: 3px;
}

.workflow-process-node--selected {
  border-color: var(--hk-primary, #07877b);
  box-shadow: 0 0 0 2px color-mix(in srgb, var(--hk-primary, #07877b) 15%, transparent);
}

.workflow-process-node--start {
  border-top-color: #6589ce;
}

.workflow-process-node--approval, .workflow-process-node--countersign {
  border-top-color: #dba037;
}

.workflow-process-node--cc {
  border-top-color: #42a5a1;
}

.workflow-process-node--route {
  border-top-color: #91a0ae;
}

.workflow-process-node__heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 27px;
  padding: 0 12px;
  background: color-mix(in srgb, var(--hk-primary, #07877b) 7%, var(--theme-panel-bg, #fff));
  font-size: 13px;
}

.workflow-process-node__heading > span {
  font-size: 11px;
  color: #768996;
}

.workflow-process-node__body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  height: 50px;
  padding: 0 12px;
  font-size: 13px;
}

.workflow-process-node__body > span:first-child {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.workflow-process-node--split {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border-top-width: 1px;
  font-size: 12px;
  cursor: pointer;
}

.workflow-branch-add {
  border: 0;
  padding: 2px;
  background: transparent;
  color: var(--hk-primary, #07877b);
  font: inherit;
  cursor: pointer;
}

.workflow-process-node--join {
  overflow: visible;
  border: 0;
  background: transparent;
  text-align: center;
  cursor: default;
}

.workflow-join-label {
  display: inline-block;
  padding: 1px 10px;
  border-radius: 10px;
  background: var(--theme-page-bg, #f3f6f8);
  color: #8798a4;
  font-size: 11px;
}

.workflow-connection-add {
  position: absolute;
  z-index: 2;
  transform: translate(-50%, -50%);
  width: 26px;
  height: 26px;
  border: 1px solid #829aaa;
  border-radius: 50%;
  background: #829aaa;
  color: #fff;
  display: grid;
  place-items: center;
  padding: 0;
  font-size: 21px;
  line-height: 1;
  cursor: pointer;
}

.workflow-connection-add:hover {
  background: var(--hk-primary, #07877b);
  border-color: var(--hk-primary, #07877b);
}

.workflow-connection-add:disabled {
  opacity: .45;
  cursor: default;
}

.workflow-designer-pane--overview .workflow-process-node {
  cursor: default;
  touch-action: auto;
  user-select: text;
}

.workflow-designer-pane--overview .workflow-process-node--waiting {
  border-color: var(--hk-panel-border);
  border-top-color: var(--hk-text-soft);
}

.workflow-designer-pane--overview .workflow-process-node--visited {
  border-color: var(--hk-primary);
}

.workflow-designer-pane--overview .workflow-process-node--current {
  border-color: var(--hk-warning, #ca8a04);
  background: color-mix(in srgb, var(--hk-warning, #ca8a04) 8%, var(--theme-panel-bg, #fff));
}

.workflow-designer-pane--overview .workflow-process-node--join.workflow-process-node--current .workflow-join-label {
  color: var(--hk-warning, #ca8a04);
}

.workflow-designer-pane--overview .workflow-process-node--join.workflow-process-node--visited .workflow-join-label {
  color: var(--hk-primary);
}

.workflow-process-node__status {
  color: var(--hk-text-soft);
  font-size: 11px;
}
</style>
