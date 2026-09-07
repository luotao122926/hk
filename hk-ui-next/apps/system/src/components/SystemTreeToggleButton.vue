<script lang="ts" setup>
defineProps<{
  expanded: boolean
  label: string
}>()

const emit = defineEmits<{
  toggle: []
}>()
</script>

<template>
  <button
      :aria-expanded="expanded"
      :aria-label="`${expanded ? '收起' : '展开'}${label}`"
      class="system-tree-toggle"
      type="button"
      @click="emit('toggle')"
  >
    <span aria-hidden="true" class="system-tree-toggle__symbol">{{ expanded ? '−' : '+' }}</span>
  </button>
</template>

<style scoped>
.system-tree-toggle.system-tree-toggle {
  box-sizing: border-box;
  width: var(--system-tree-toggle-size, var(--system-tree-node-line-height, 18px)) !important;
  min-width: var(--system-tree-toggle-size, var(--system-tree-node-line-height, 18px)) !important;
  height: var(--system-tree-toggle-size, var(--system-tree-node-line-height, 18px)) !important;
  min-height: var(--system-tree-toggle-size, var(--system-tree-node-line-height, 18px)) !important;
  padding: 0 !important;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  align-self: center;
  justify-self: center;
  border: 1px solid rgba(100, 116, 139, 0.35);
  border-radius: 5px !important;
  background: #fff;
  color: #334155;
  font-family: inherit;
  font-size: 14px !important;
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
  font-size: 14px;
  font-weight: 800;
  line-height: 1;
}
</style>
