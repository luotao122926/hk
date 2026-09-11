<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemButton from './SystemButton.vue'
import SystemDialog from './SystemDialog.vue'

import {reactive, watch} from 'vue'
import type {DictTypeRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: DictTypeRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: DictTypeRow]
}>()

const localModel = reactive<DictTypeRow>({
  dictId: undefined,
  dictName: '',
  dictType: '',
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        dictId: undefined,
        dictName: '',
        dictType: '',
        status: '0',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="字典类型"
                @close="emit('close')" @submit="handleSubmit">
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>字典名称</span>
          <input v-model="localModel.dictName" placeholder="请输入字典名称" type="text"/>
        </label>
        <label class="system-dialog-field">
          <span>字典类型</span>
          <input v-model="localModel.dictType" placeholder="请输入字典类型" type="text"/>
        </label>
        <label class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="localModel.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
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

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.32);
  display: grid;
  place-items: center;
  padding: 24px;
  z-index: 50;
}

.dialog-card {
  width: min(720px, 100%);
  border-radius: 28px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
  display: grid;
  gap: 20px;
}

.dialog-header, .dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #16a34a;
  font-weight: 700;
}

.dialog-header h3 {
  margin: 0;
  font-size: 24px;
}

.dialog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dialog-field input, .dialog-field select, .dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  font-family: inherit;
}

.dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
}

.dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}
</style>
