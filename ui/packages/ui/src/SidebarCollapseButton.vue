<script lang="ts" setup>
const collapsed = defineModel<boolean>('collapsed', {default: false})

withDefaults(defineProps<{
  expandedLabel?: string
  collapsedLabel?: string
}>(), {
  expandedLabel: '收拢左侧菜单',
  collapsedLabel: '展开左侧菜单'
})
</script>

<template>
  <button
      :aria-label="collapsed ? collapsedLabel : expandedLabel"
      :title="collapsed ? collapsedLabel : expandedLabel"
      class="sidebar-collapse-button"
      type="button"
      @click="collapsed = !collapsed"
  >
    <span :class="{ 'is-collapsed': collapsed }" aria-hidden="true">‹</span>
  </button>
</template>

<style scoped>
.sidebar-collapse-button {
  width: 32px;
  height: 32px;
  flex: 0 0 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 1px solid var(--hk-sidebar-border, rgba(226, 232, 240, .1));
  border-radius: 9px;
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .08));
  color: var(--hk-sidebar-text, #dbeafe);
  font: inherit;
  cursor: pointer;
}

.sidebar-collapse-button span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  font-size: 22px;
  line-height: 18px;
  transition: transform .18s ease;
}

.sidebar-collapse-button span.is-collapsed {
  transform: rotate(180deg);
}

.sidebar-collapse-button:hover {
  background: var(--hk-sidebar-hover, rgba(7, 136, 181, .14));
  color: var(--hk-primary, #0788b5);
}

.sidebar-collapse-button:focus-visible {
  outline: 2px solid var(--hk-primary, #0788b5);
  outline-offset: 2px;
}
</style>
