<script lang="ts" setup>
import {SystemButton as SharedSystemButton} from '@hk/ui'

withDefaults(defineProps<{
  variant?: 'primary' | 'query' | 'secondary' | 'ghost' | 'danger'
  size?: 'compact' | 'dialog'
  type?: 'button' | 'submit' | 'reset'
  disabled?: boolean
}>(), {variant: 'secondary', size: 'compact', type: 'button', disabled: false})
</script>

<template>
  <SharedSystemButton :disabled="disabled" :size="size" :type="type" :variant="variant">
    <slot/>
  </SharedSystemButton>
</template>

<style scoped>
:deep(.is-danger),
:deep(.system-btn--danger),
:deep(button.is-danger),
:deep(button.system-btn--danger) {
  color: #dc2626 !important;
}

:deep(.is-danger:hover:not(:disabled)),
:deep(.system-btn--danger:hover:not(:disabled)),
:deep(button.is-danger:hover:not(:disabled)),
:deep(button.system-btn--danger:hover:not(:disabled)) {
  color: #b91c1c !important;
}
</style>
