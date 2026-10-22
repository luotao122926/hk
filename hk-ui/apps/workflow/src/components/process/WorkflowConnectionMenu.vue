<script lang="ts" setup>
import {computed, onMounted, onUnmounted} from 'vue'
import type {WorkflowProcessNode} from '@hk/core'

const props = defineProps<{ x: number; y: number }>()
const emit = defineEmits<{ close: []; select: [choice: { type: WorkflowProcessNode['nodeType']; label?: string }] }>()
const choices: Array<{ type: WorkflowProcessNode['nodeType']; label: string; icon: string }> = [
  {type: 'APPROVAL', label: '审批人', icon: '✓'}, {type: 'CC', label: '抄送人', icon: '↗'},
  {type: 'APPROVAL', label: '办理人', icon: '✎'}, {type: 'COUNTERSIGN', label: '会签', icon: '☷'},
  {type: 'CONDITION', label: '条件分支', icon: '⑂'}, {type: 'PARALLEL', label: '并行分支', icon: '⋔'}
]
const style = computed(() => ({
  left: `${Math.max(8, Math.min(props.x, window.innerWidth - 328))}px`,
  top: `${Math.max(8, Math.min(props.y, window.innerHeight - 168))}px`
}))

function outside(event: PointerEvent) {
  if (!(event.target as HTMLElement).closest('.workflow-connection-menu')) {
    emit('close')
  }
}

function key(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    emit('close')
  }
}

onMounted(() => {
  document.addEventListener('pointerdown', outside);
  document.addEventListener('keydown', key)
})
onUnmounted(() => {
  document.removeEventListener('pointerdown', outside);
  document.removeEventListener('keydown', key)
})
</script>
<template>
  <Teleport to="body">
    <div :style="style" aria-label="添加流程节点" class="workflow-connection-menu" data-button-access-managed
         role="menu">
      <button v-for="choice in choices" :key="choice.label" class="workflow-connection-menu__item" role="menuitem"
              @click="emit('select', {type: choice.type, label: choice.label})"><span aria-hidden="true">{{
          choice.icon
        }}</span>{{ choice.label }}
      </button>
    </div>
  </Teleport>
</template>
<style scoped>
.workflow-connection-menu {
  position: fixed;
  z-index: 12000;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  width: 312px;
  gap: 1px;
  padding: 6px;
  border: 1px solid var(--theme-border, #d7e2e9);
  border-radius: 10px;
  background: var(--theme-panel-bg, #fff);
  box-shadow: 0 6px 20px #2947561a;
}

.workflow-connection-menu__item {
  display: grid;
  place-items: center;
  gap: 7px;
  padding: 12px 6px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--theme-text, #38566d);
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.workflow-connection-menu__item > span {
  color: var(--hk-primary, #07877b);
  font-size: 24px;
  line-height: 1;
}

.workflow-connection-menu__item:hover, .workflow-connection-menu__item:focus-visible {
  background: color-mix(in srgb, var(--hk-primary, #07877b) 9%, transparent);
  outline: none;
}
</style>
