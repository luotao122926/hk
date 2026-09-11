<script lang="ts" setup>
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'
import SystemButton from './SystemButton.vue'
import SystemDialog from './SystemDialog.vue'

import {reactive, watch} from 'vue'
import type {ConfigRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: ConfigRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: ConfigRow]
}>()

const localModel = reactive<ConfigRow>({
  configId: undefined,
  configName: '',
  configKey: '',
  configValue: '',
  configType: 'N',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        configId: undefined,
        configName: '',
        configKey: '',
        configValue: '',
        configType: 'N',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {
    ...localModel
  })
}
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="参数配置"
                @close="emit('close')" @submit="handleSubmit">
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>参数名称</span>
          <input v-model="localModel.configName" placeholder="请输入参数名称" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>参数键名</span>
          <input v-model="localModel.configKey" placeholder="请输入参数键名" type="text"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>参数键值</span>
          <textarea v-model="localModel.configValue" placeholder="请输入参数键值" rows="4"/>
        </label>

        <div class="system-dialog-field">
          <span>系统内置</span>
          <SystemBooleanSwitch v-model="localModel.configType" active-value="Y" aria-label="系统内置"
                               inactive-value="N"/>
        </div>

        <label class="system-dialog-field system-dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" placeholder="请输入备注" rows="3"/>
        </label>
      </div>
      <template #footer="{close, submit}">
        <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
        <SystemButton :disabled="loading" size="dialog" variant="primary" @click="submit">
          {{ loading ? '保存中...' : '保存' }}
        </SystemButton>
      </template>
  </SystemDialog>
</template>

