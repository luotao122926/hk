<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {EquipmentRow} from '@hk/core'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: EquipmentRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: EquipmentRow] }>()
const localModel = reactive<EquipmentRow>({
  equipmentCode: '', equipmentName: '', arrivalTime: '', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, equipmentCode: '', equipmentName: '', status: '0', remark: '',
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
  <div v-if="open" class="equipment-dialog-mask" role="presentation">
    <section aria-modal="true" class="equipment-dialog" role="dialog">
      <header class="equipment-dialog__header">
        <div><span>设备资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="equipment-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="equipment-dialog__body">
        <p v-if="errorMessage" class="equipment-dialog__error">{{ errorMessage }}</p>
        <div class="equipment-dialog__grid">
          <label><span>设备代码</span><input v-model.trim="localModel.equipmentCode" maxlength="64"
                                             placeholder="请输入设备代码"/></label>
          <label><span>设备名称</span><input v-model.trim="localModel.equipmentName" maxlength="100"
                                             placeholder="请输入设备名称"/></label>
          <label><span>到货时间</span><SystemDatePicker v-model="localModel.arrivalTime" type="datetime-local"/></label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="equipment-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                           placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="equipment-dialog__footer">
        <button class="equipment-btn equipment-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="equipment-btn equipment-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.equipment-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.equipment-dialog {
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

.equipment-dialog__header, .equipment-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.equipment-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.equipment-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.equipment-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.equipment-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.equipment-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.equipment-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.equipment-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.equipment-dialog__grid input, .equipment-dialog__grid select, .equipment-dialog__grid textarea {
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

.equipment-dialog__grid input:focus, .equipment-dialog__grid select:focus, .equipment-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.equipment-dialog__full {
  grid-column: 1 / -1;
}

.equipment-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.equipment-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.equipment-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.equipment-btn--ghost {
  background: #fff;
  color: #334155;
}

.equipment-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.equipment-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .equipment-dialog__grid {
    grid-template-columns: 1fr;
  }

  .equipment-dialog__full {
    grid-column: auto;
  }
}
</style>
