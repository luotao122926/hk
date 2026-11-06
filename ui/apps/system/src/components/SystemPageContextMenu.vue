<script lang="ts" setup>
import {onBeforeUnmount, onMounted, useTemplateRef} from 'vue'

const props = defineProps<{
  open: boolean
  x: number
  y: number
  favorited: boolean
  loading?: boolean
}>()

const emit = defineEmits<{
  action: []
  close: []
}>()

const menu = useTemplateRef<HTMLElement>('menu')

function closeOnOutsidePointer(event: PointerEvent) {
  if (!props.open || menu.value?.contains(event.target as Node)) {
    return
  }
  emit('close')
}

function closeOnEscape(event: KeyboardEvent) {
  if (props.open && event.key === 'Escape') {
    emit('close')
  }
}

function closeOnViewportChange() {
  if (props.open) {
    emit('close')
  }
}

onMounted(() => {
  document.addEventListener('pointerdown', closeOnOutsidePointer)
  window.addEventListener('keydown', closeOnEscape)
  window.addEventListener('resize', closeOnViewportChange)
  window.addEventListener('scroll', closeOnViewportChange, true)
})

onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', closeOnOutsidePointer)
  window.removeEventListener('keydown', closeOnEscape)
  window.removeEventListener('resize', closeOnViewportChange)
  window.removeEventListener('scroll', closeOnViewportChange, true)
})
</script>

<template>
  <Teleport to="body">
    <div
        v-if="open"
        ref="menu"
        :style="{left: `${x}px`, top: `${y}px`}"
        class="system-page-context-menu"
        role="menu"
        @contextmenu.prevent
        @pointerdown.stop
    >
      <button :disabled="loading" role="menuitem" type="button" @click="emit('action')">
        <span aria-hidden="true" class="system-page-context-menu__icon">{{ favorited ? '★' : '☆' }}</span>
        <span>{{ favorited ? '取消收藏' : '添加到收藏夹' }}</span>
      </button>
    </div>
  </Teleport>
</template>

<style scoped>
.system-page-context-menu {
  position: fixed;
  z-index: 2200;
  width: 176px;
  padding: 6px;
  border: 1px solid rgba(148, 163, 184, 0.3);
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.18);
}

.system-page-context-menu button {
  width: 100%;
  height: 36px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  gap: 9px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
}

.system-page-context-menu button:hover:not(:disabled) {
  background: #f0fdf4;
  color: #15803d;
}

.system-page-context-menu button:disabled {
  color: #94a3b8;
  cursor: not-allowed;
}

.system-page-context-menu__icon {
  width: 18px;
  color: #eab308;
  font-size: 16px;
  text-align: center;
}
</style>
