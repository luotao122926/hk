<script lang="ts" setup>
import SystemDialog from '../../../system/src/components/SystemDialog.vue'

withDefaults(defineProps<{
  open: boolean
  title: string
  eyebrow: string
  loading: boolean
  errorMessage?: string
  width?: string
}>(), {
  errorMessage: '',
  width: 'min(760px, 100%)'
})

const emit = defineEmits<{
  close: []
  submit: []
}>()
</script>

<template>
  <SystemDialog :eyebrow="eyebrow" :loading="loading" :open="open" :title="title" :width="width"
                @close="emit('close')" @submit="emit('submit')">
    <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
    <div class="system-dialog-slot">
      <slot/>
    </div>
  </SystemDialog>
</template>
