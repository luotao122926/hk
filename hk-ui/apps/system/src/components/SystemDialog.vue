<script lang="ts" setup>
import {SystemDialog as SharedSystemDialog} from '@hk/ui'

defineProps<{
  open: boolean
  title: string
  eyebrow?: string
  width?: string
  loading?: boolean
  confirmDisabled?: boolean
  statusText?: string
  confirmText?: string
  cancelText?: string
}>()

const emit = defineEmits<{
  close: []
  submit: []
}>()
</script>

<template>
  <SharedSystemDialog v-bind="$props" @close="emit('close')" @submit="emit('submit')">
    <slot/>
    <template v-if="$slots.footer" #footer="actions">
      <slot name="footer" v-bind="actions"/>
    </template>
  </SharedSystemDialog>
</template>
