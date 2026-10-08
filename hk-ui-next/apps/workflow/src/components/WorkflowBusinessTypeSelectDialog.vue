<script setup lang="ts">
import {shallowRef, watch} from 'vue'
import type {LabelValue} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const props = withDefaults(defineProps<{
  open: boolean
  title: string
  options: LabelValue<string>[]
  loading?: boolean
  confirmText?: string
}>(), {options: () => [], loading: false, confirmText: '进入设计'})

const emit = defineEmits<{
  close: []
  confirm: [businessType: string]
}>()

const selectedBusinessType = shallowRef<string | null>(null)
const errorMessage = shallowRef('')
function confirm() {
  if (!selectedBusinessType.value) {
    errorMessage.value = '请选择业务类型'
    return
  }
  emit('confirm', selectedBusinessType.value)
}

watch(() => props.open, open => {
  if (!open) return
  selectedBusinessType.value = null
  errorMessage.value = ''
})
</script>

<template>
  <SystemDialog :open="open" :title="title" width="min(560px, 100%)"
                @close="emit('close')" @submit="confirm">
    <div class="system-dialog-grid system-dialog-grid--single">
      <label class="system-dialog-field">
        <span>业务类型</span>
        <SystemSelectField v-model="selectedBusinessType" :disabled="loading" :options="options"
                           placeholder="请选择业务类型"/>
      </label>
    </div>
    <p v-if="!loading && options.length === 0" class="system-dialog-empty">暂无可用的业务类型枚举</p>
    <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
    <template #footer>
      <SystemButton size="dialog" variant="ghost" @click="emit('close')">取消</SystemButton>
      <SystemButton :disabled="loading || selectedBusinessType === null || options.length === 0" size="dialog" variant="primary"
                    @click="confirm">
        {{ confirmText }}
      </SystemButton>
    </template>
  </SystemDialog>
</template>
