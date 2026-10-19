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
