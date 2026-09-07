<script lang="ts" setup>
withDefaults(defineProps<{
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger'
  type?: 'button' | 'submit' | 'reset'
  disabled?: boolean
}>(), {variant: 'secondary', type: 'button', disabled: false})
</script>

<template>
  <button :class="`system-btn system-btn--${variant}`" :disabled="disabled" :type="type">
    <slot />
  </button>
</template>
