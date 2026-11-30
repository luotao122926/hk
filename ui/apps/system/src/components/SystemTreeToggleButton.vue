<script lang="ts" setup>
withDefaults(defineProps<{
  expanded: boolean
  label: string
  appearance?: 'box' | 'triangle'
}>(), {appearance: 'box'})

const emit = defineEmits<{
  toggle: []
}>()
</script>

<template>
  <button
      :aria-expanded="expanded"
      :aria-label="`${expanded ? '收起' : '展开'}${label}`"
      class="system-tree-toggle"
      :class="{'system-tree-toggle--triangle': appearance === 'triangle'}"
      type="button"
      @click="emit('toggle')"
  >
    <svg v-if="appearance === 'triangle'" aria-hidden="true" class="system-tree-toggle__triangle"
         :class="{'is-expanded': expanded}" width="12" height="12" viewBox="0 0 12 12" fill="currentColor">
      <path d="m4 2 4 4-4 4Z"/>
    </svg>
    <span v-else aria-hidden="true" class="system-tree-toggle__symbol">{{ expanded ? '−' : '+' }}</span>
  </button>
</template>

<style scoped>
.system-tree-toggle.system-tree-toggle.system-tree-toggle--triangle {
  border-color: transparent;
  background: transparent;
}
.system-tree-toggle.system-tree-toggle.system-tree-toggle--triangle:hover {
  border-color: transparent;
  background: var(--hk-primary-soft, #e6f5fb);
}
.system-tree-toggle__triangle { display: block; transition: transform .15s ease; }
.system-tree-toggle__triangle.is-expanded { transform: rotate(90deg); }
@media (prefers-reduced-motion: reduce) {
  .system-tree-toggle__triangle { transition: none; }
}
.system-tree-toggle.system-tree-toggle {
  box-sizing: border-box;
  width: var(--system-tree-toggle-size, 26px) !important;
  min-width: var(--system-tree-toggle-size, 26px) !important;
  height: var(--system-tree-toggle-size, 26px) !important;
  min-height: var(--system-tree-toggle-size, 26px) !important;
  padding: 0 !important;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  align-self: center;
  justify-self: center;
  border: 1px solid rgba(100, 116, 139, 0.35);
  border-radius: 6px !important;
  background: #fff;
  color: #334155;
  font-family: inherit;
  font-size: 13px !important;
  font-weight: 700;
  line-height: 1;
  cursor: pointer;
}

.system-tree-toggle.system-tree-toggle:hover {
  border-color: #2563eb;
  color: #1d4ed8;
}

.system-tree-toggle__symbol {
  display: block;
  font-size: 13px;
  font-weight: 800;
  line-height: 1;
}
</style>
