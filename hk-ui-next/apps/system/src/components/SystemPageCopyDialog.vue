<script lang="ts" setup>
import {computed, shallowRef, watch} from 'vue'
import type {SystemModuleRow} from '@hk/core'
import SystemDialog from './SystemDialog.vue'
import SystemSelectField from './SystemSelectField.vue'

interface MenuOption {
  value: string | number
  label: string
}

const props = defineProps<{
  open: boolean
  loading: boolean
  errorMessage: string
  pageName: string
  sourceSystemId: string | number
  systems: SystemModuleRow[]
  menus: MenuOption[]
}>()

const emit = defineEmits<{
  close: []
  systemChange: [systemId: string | number | null]
  submit: [payload: { targetSystemId: string | number; targetMenuId: string | number }]
}>()

const targetSystemId = shallowRef<string | number>('')
const targetMenuId = shallowRef<string | number>('')
const sourceSystemName = computed(() => props.systems.find(
    (system) => String(system.systemId) === String(props.sourceSystemId)
)?.systemName || '-')
const canSubmit = computed(() => targetSystemId.value !== '' && targetMenuId.value !== '')

watch(() => props.open, (open) => {
  if (open) {
    targetSystemId.value = ''
    targetMenuId.value = ''
  }
})

function handleSystemChange(value: string | number | Array<string | number> | null) {
  const systemId = Array.isArray(value) ? null : value
  targetSystemId.value = systemId ?? ''
  targetMenuId.value = ''
  emit('systemChange', systemId)
}

function handleSubmit() {
  if (!canSubmit.value) return
  emit('submit', {
    targetSystemId: targetSystemId.value,
    targetMenuId: targetMenuId.value
  })
}
</script>

<template>
  <SystemDialog
      :loading="loading"
      :open="open"
      confirm-text="确定复制"
      eyebrow="页面管理"
      title="复制页面关联"
      width="min(560px, 100%)"
      @close="emit('close')"
      @submit="handleSubmit"
  >
    <div class="system-dialog-grid system-dialog-grid--single">
      <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
      <label class="system-dialog-field">
        <span>来源页面</span>
        <input :value="pageName" class="system-input" disabled type="text"/>
      </label>
      <label class="system-dialog-field">
        <span>来源系统</span>
        <input :value="sourceSystemName" class="system-input" disabled type="text"/>
      </label>
      <label class="system-dialog-field">
        <span>目标系统</span>
        <SystemSelectField
            :model-value="targetSystemId"
            :options="systems"
            option-label="systemName"
            option-value="systemId"
            placeholder="请选择目标系统"
            @change="handleSystemChange"
        />
      </label>
      <label class="system-dialog-field">
        <span>目标菜单</span>
        <SystemSelectField
            v-model="targetMenuId"
            :disabled="targetSystemId === '' || menus.length === 0"
            :options="menus"
            :placeholder="targetSystemId === '' ? '请先选择目标系统' : menus.length ? '请选择目标菜单' : '当前系统暂无菜单'"
            option-label="label"
            option-value="value"
        />
      </label>
    </div>

    <template #footer="{close}">
      <button class="system-btn system-btn--ghost" type="button" @click="close">取消</button>
      <button
          :disabled="loading || !canSubmit"
          class="system-btn system-btn--primary"
          type="button"
          @click="handleSubmit"
      >
        {{ loading ? '复制中...' : '确定复制' }}
      </button>
    </template>
  </SystemDialog>
</template>

<style scoped>
.system-dialog-grid--single {
  grid-template-columns: 1fr;
}
</style>
