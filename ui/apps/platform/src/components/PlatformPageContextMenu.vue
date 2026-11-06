<script lang="ts" setup>
import {onBeforeUnmount, onMounted, useTemplateRef} from 'vue'

const props = defineProps<{ open: boolean; x: number; y: number; favorited: boolean; loading?: boolean }>()
const emit = defineEmits<{ action: []; close: [] }>()
const menu = useTemplateRef<HTMLElement>('menu')

function closeOutside(event: PointerEvent) {
  if (props.open && !menu.value?.contains(event.target as Node)) {
    emit('close')
  }
}

function closeEscape(event: KeyboardEvent) {
  if (props.open && event.key === 'Escape') {
    emit('close')
  }
}

function closeViewport() {
  if (props.open) {
    emit('close')
  }
}

onMounted(() => {
  document.addEventListener('pointerdown', closeOutside)
  window.addEventListener('keydown', closeEscape)
  window.addEventListener('resize', closeViewport)
  window.addEventListener('scroll', closeViewport, true)
})
onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', closeOutside)
  window.removeEventListener('keydown', closeEscape)
  window.removeEventListener('resize', closeViewport)
  window.removeEventListener('scroll', closeViewport, true)
})
</script>

<template>
  <Teleport to="body">
    <div v-if="open" ref="menu" :style="{left: `${x}px`, top: `${y}px`}" class="platform-page-context-menu"
         role="menu" @contextmenu.prevent @pointerdown.stop>
      <button :disabled="loading" role="menuitem" type="button" @click="emit('action')">
        <span aria-hidden="true">{{ favorited ? '★' : '☆' }}</span>{{ favorited ? '取消收藏' : '添加到收藏夹' }}
      </button>
    </div>
  </Teleport>
</template>

<style scoped>
.platform-page-context-menu {
  position: fixed;
  z-index: 2500;
  width: 176px;
  padding: 6px;
  border: 1px solid rgba(148, 163, 184, .3);
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, .18);
}

.platform-page-context-menu button {
  width: 100%;
  height: 36px;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 10px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #334155;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.platform-page-context-menu button:hover:not(:disabled) {
  background: #f0fdf4;
  color: #15803d;
}

.platform-page-context-menu button span {
  width: 18px;
  color: #eab308;
  font-size: 16px;
  text-align: center;
}

.platform-page-context-menu button:disabled {
  color: #94a3b8;
  cursor: not-allowed;
}
</style>
