<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {ItemRow, ItemSubstituteRow} from '@hk/core'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ItemSubstituteRow
  items: ItemRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: ItemSubstituteRow] }>()
const localModel = reactive<ItemSubstituteRow>({
  itemId: undefined, itemCode: '', itemName: '', substituteItemId: undefined,
  substituteItemCode: '', substituteItemName: '', effectiveTime: '', status: '0', remark: ''
})
const substituteOptions = computed(() => props.items.filter(item => item.id !== localModel.itemId))
const itemSelectOptions = computed(() => props.items.map(item => ({
  value: item.id || 0,
  label: `${item.materialName}（${item.materialCode}）`
})))
const substituteSelectOptions = computed(() => substituteOptions.value.map(item => ({
  value: item.id || 0,
  label: `${item.materialName}（${item.materialCode}）`
})))

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, itemId: undefined, itemCode: '', itemName: '', substituteItemId: undefined,
      substituteItemCode: '', substituteItemName: '', status: '0', remark: '', ...value,
      effectiveTime: toInputTime(value.effectiveTime)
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

function handleItemChange(value?: string | number | Array<string | number> | null) {
  localModel.itemId = value == null || Array.isArray(value) ? undefined : Number(value)
  const item = props.items.find(option => option.id === localModel.itemId)
  localModel.itemCode = item?.materialCode || ''
  localModel.itemName = item?.materialName || ''
  if (localModel.itemId === localModel.substituteItemId) {
    localModel.substituteItemId = undefined
    localModel.substituteItemCode = ''
    localModel.substituteItemName = ''
  }
}

function handleSubstituteChange(value?: string | number | Array<string | number> | null) {
  localModel.substituteItemId = value == null || Array.isArray(value) ? undefined : Number(value)
  const item = props.items.find(option => option.id === localModel.substituteItemId)
  localModel.substituteItemCode = item?.materialCode || ''
  localModel.substituteItemName = item?.materialName || ''
}

function handleSubmit() {
  emit('submit', {...localModel, effectiveTime: toApiTime(localModel.effectiveTime)})
}
</script>

<template>
  <div v-if="open" class="substitute-dialog-mask" role="presentation">
    <section aria-modal="true" class="substitute-dialog" role="dialog">
      <header class="substitute-dialog__header">
        <div><span>BASIC DATA</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="substitute-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="substitute-dialog__body">
        <p v-if="errorMessage" class="substitute-dialog__error">{{ errorMessage }}</p>
        <div class="substitute-dialog__grid">
          <label>
            <span>物料</span>
            <SystemSelectField :model-value="localModel.itemId" :options="itemSelectOptions" placeholder="请选择物料"
                               @update:model-value="handleItemChange"/>
          </label>
          <label>
            <span>替代料</span>
            <SystemSelectField :model-value="localModel.substituteItemId" :options="substituteSelectOptions"
                               placeholder="请选择替代料" @update:model-value="handleSubstituteChange"/>
          </label>
          <label><span>物料代码</span><input :value="localModel.itemCode" disabled/></label>
          <label><span>替代料代码</span><input :value="localModel.substituteItemCode" disabled/></label>
          <label><span>生效时间</span><SystemDatePicker v-model="localModel.effectiveTime" type="datetime-local"/></label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="substitute-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                            placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="substitute-dialog__footer">
        <button class="substitute-btn substitute-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="substitute-btn substitute-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.substitute-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.substitute-dialog {
  width: min(760px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.substitute-dialog__header, .substitute-dialog__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.substitute-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.substitute-dialog__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.substitute-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.substitute-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.substitute-dialog__body {
  overflow-y: auto;
  padding: 24px;
}

.substitute-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.substitute-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.substitute-dialog__grid input, .substitute-dialog__grid select, .substitute-dialog__grid textarea {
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

.substitute-dialog__grid input:focus, .substitute-dialog__grid select:focus, .substitute-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.substitute-dialog__grid input:disabled {
  background: #f8fafc;
  color: #64748b;
}

.substitute-dialog__full {
  grid-column: 1 / -1;
}

.substitute-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.substitute-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.substitute-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.substitute-btn--ghost {
  background: #fff;
  color: #334155;
}

.substitute-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.substitute-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .substitute-dialog__grid {
    grid-template-columns: 1fr;
  }

  .substitute-dialog__full {
    grid-column: auto;
  }
}
</style>
