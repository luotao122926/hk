<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {ToolRow} from '@hk/core'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ToolRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ToolRow] }>()
const localModel = reactive<ToolRow>({toolCode: '', toolName: '', arrivalTime: '', status: '0', remark: ''})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, toolCode: '', toolName: '', status: '0', remark: '',
      ...value, arrivalTime: toInputTime(value.arrivalTime)
    }),
    {immediate: true, deep: true}
)

function toInputTime(value?: string) {
  if (!value) return ''
  return value.replace(' ', 'T').slice(0, 16)
}

function toApiTime(value: string) {
  if (!value) return ''
  const normalized = value.replace('T', ' ')
  return normalized.length === 16 ? `${normalized}:00` : normalized
}

function handleSubmit() {
  emit('submit', {...localModel, arrivalTime: toApiTime(localModel.arrivalTime)})
}
</script>

<template>
  <div v-if="open" class="tool-dialog-mask" role="presentation">
    <section aria-modal="true" class="tool-dialog" role="dialog">
      <header class="tool-dialog__header">
        <div><span>工具资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="tool-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="tool-dialog__body">
        <p v-if="errorMessage" class="tool-dialog__error">{{ errorMessage }}</p>
        <div class="tool-dialog__grid">
          <label><span>工具代码</span><input v-model.trim="localModel.toolCode" maxlength="64"
                                             placeholder="请输入工具代码"/></label>
          <label><span>工具名称</span><input v-model.trim="localModel.toolName" maxlength="100"
                                             placeholder="请输入工具名称"/></label>
          <label><span>到货时间</span><SystemDatePicker v-model="localModel.arrivalTime" type="datetime-local"/></label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="tool-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                      placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="tool-dialog__footer">
        <button class="tool-btn tool-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="tool-btn tool-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.tool-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.tool-dialog {
  width: min(700px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.tool-dialog__header, .tool-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.tool-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.tool-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.tool-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.tool-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.tool-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.tool-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.tool-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.tool-dialog__grid input, .tool-dialog__grid select, .tool-dialog__grid textarea {
  width: 100%;
  min-height: 42px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 9px 12px;
  background: #fff;
  color: #0f172a;
  font: inherit;
  font-weight: 500;
  outline: none;
}

.tool-dialog__grid input:focus, .tool-dialog__grid select:focus, .tool-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.tool-dialog__full {
  grid-column: 1 / -1;
}

.tool-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.tool-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.tool-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.tool-btn--ghost {
  background: #fff;
  color: #334155;
}

.tool-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.tool-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .tool-dialog__grid {
    grid-template-columns: 1fr;
  }

  .tool-dialog__full {
    grid-column: auto;
  }
}
</style>
