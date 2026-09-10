<script lang="ts" setup>
withDefaults(defineProps<{
  variant?: 'primary' | 'query' | 'secondary' | 'ghost' | 'danger'
  size?: 'compact' | 'dialog'
  type?: 'button' | 'submit' | 'reset'
  disabled?: boolean
}>(), {variant: 'secondary', size: 'compact', type: 'button', disabled: false})
</script>

<template>
  <button :class="[`system-btn--${variant}`, `system-btn--${size}`]" :disabled="disabled" :type="type"
          class="system-btn">
    <slot/>
  </button>
</template>

<style scoped>
.system-btn {
  box-sizing: border-box;
  min-width: max-content;
  min-height: var(--system-control-height, 34px);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 var(--system-control-padding-inline, 12px);
  border: 1px solid transparent;
  border-radius: var(--system-control-radius, 8px);
  font: inherit;
  font-size: var(--system-control-font-size, 13px);
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  cursor: pointer;
  transition: border-color .16s ease, background-color .16s ease, color .16s ease, box-shadow .16s ease, filter .16s ease;
}

.system-btn--primary {
  border-color: var(--hk-primary, #0788b5);
  background: var(--hk-primary, #0788b5);
  color: var(--hk-primary-text, #fff);
  box-shadow: 0 5px 14px color-mix(in srgb, var(--hk-primary, #0788b5) 22%, transparent);
}

.system-btn--query {
  border-color: var(--hk-query-border, var(--hk-primary, #0788b5));
  background: var(--hk-query-background, var(--hk-primary, #0788b5));
  color: #ffffff;
  box-shadow: var(--hk-query-shadow, 0 5px 14px rgba(15, 159, 143, .18));
}

.system-btn--dialog {
  min-height: 40px;
  padding-inline: 19px;
  border-radius: 10px;
  font-size: 14px;
}

.system-btn--secondary {
  border-color: color-mix(in srgb, var(--hk-primary, #0788b5) 38%, #fff);
  background: var(--hk-primary-soft, #e6f5fb);
  color: var(--hk-primary, #0788b5);
  box-shadow: 0 3px 10px color-mix(in srgb, var(--hk-primary, #0788b5) 10%, transparent);
}

.system-btn--ghost {
  border-color: var(--hk-ghost-border, #b9d0e1);
  background: var(--hk-ghost-background, #fff);
  color: var(--hk-text, #16324a);
  box-shadow: 0 3px 10px rgba(15, 53, 74, .08);
}

.system-btn--danger {
  border-color: #dc2626;
  background: #dc2626;
  color: #fff;
}

.system-btn:hover:not(:disabled) {
  filter: brightness(.94);
}

.system-btn:focus-visible {
  outline: 2px solid var(--hk-primary, #0788b5);
  outline-offset: 2px;
}

.system-btn:disabled {
  opacity: .62;
  cursor: not-allowed;
}

@media (prefers-reduced-motion: reduce) {
  .system-btn {
    transition: none;
  }
}
</style>
