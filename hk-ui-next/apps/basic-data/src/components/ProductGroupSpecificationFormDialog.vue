<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {ProductGroupRow, ProductGroupSpecificationRow} from '@hk/core'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ProductGroupSpecificationRow
  productGroups: ProductGroupRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: ProductGroupSpecificationRow] }>()
const localModel = reactive<ProductGroupSpecificationRow>({
  productGroupId: undefined, productGroupCode: '', productGroupName: '', specification: '',
  specificationData: '', status: '0', remark: ''
})
const productGroupSelectOptions = computed(() => props.productGroups.map(productGroup => ({
  value: productGroup.id || 0,
  label: `${productGroup.productGroupName}（${productGroup.productGroupCode}）`
})))

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, productGroupId: undefined, productGroupCode: '', productGroupName: '', specification: '',
      specificationData: '', status: '0', remark: '', ...value
    }),
    {immediate: true, deep: true}
)

function handleProductGroupChange(value?: string | number | Array<string | number> | null) {
  localModel.productGroupId = value == null || Array.isArray(value) ? undefined : Number(value)
  const productGroup = props.productGroups.find(option => option.id === localModel.productGroupId)
  localModel.productGroupCode = productGroup?.productGroupCode || ''
  localModel.productGroupName = productGroup?.productGroupName || ''
}

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="group-specification-dialog-mask" role="presentation">
    <section aria-modal="true" class="group-specification-dialog" role="dialog">
      <header class="group-specification-dialog__header">
        <div><span>BASIC DATA</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="group-specification-dialog__close" type="button" @click="emit('close')">×
        </button>
      </header>
      <div class="group-specification-dialog__body">
        <p v-if="errorMessage" class="group-specification-dialog__error">{{ errorMessage }}</p>
        <div class="group-specification-dialog__grid">
          <label>
            <span>产品组</span>
            <SystemSelectField :model-value="localModel.productGroupId" :options="productGroupSelectOptions"
                               placeholder="请选择产品组" @update:model-value="handleProductGroupChange"/>
          </label>
          <label><span>产品组代码</span><input :value="localModel.productGroupCode" disabled/></label>
          <label><span>产品组名称</span><input :value="localModel.productGroupName" disabled/></label>
          <label><span>规格</span><input v-model.trim="localModel.specification" maxlength="255"
                                         placeholder="请输入规格名称"/></label>
          <label class="group-specification-dialog__full"><span>规格数据</span><textarea
              v-model="localModel.specificationData" maxlength="10000" placeholder="请输入规格数据，可使用 JSON 格式"
              rows="6"/></label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="group-specification-dialog__full"><span>备注</span><textarea v-model="localModel.remark"
                                                                                     maxlength="500"
                                                                                     placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="group-specification-dialog__footer">
        <button class="group-specification-btn group-specification-btn--ghost" type="button" @click="emit('close')">
          取消
        </button>
        <button :disabled="loading" class="group-specification-btn group-specification-btn--primary" type="button"
                @click="handleSubmit">{{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.group-specification-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.group-specification-dialog {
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

.group-specification-dialog__header, .group-specification-dialog__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.group-specification-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.group-specification-dialog__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.group-specification-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.group-specification-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.group-specification-dialog__body {
  overflow-y: auto;
  padding: 24px;
}

.group-specification-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.group-specification-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.group-specification-dialog__grid input, .group-specification-dialog__grid select, .group-specification-dialog__grid textarea {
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

.group-specification-dialog__grid input:focus, .group-specification-dialog__grid select:focus, .group-specification-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.group-specification-dialog__grid input:disabled {
  background: #f8fafc;
  color: #64748b;
}

.group-specification-dialog__full {
  grid-column: 1 / -1;
}

.group-specification-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.group-specification-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.group-specification-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.group-specification-btn--ghost {
  background: #fff;
  color: #334155;
}

.group-specification-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.group-specification-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .group-specification-dialog__grid {
    grid-template-columns: 1fr;
  }

  .group-specification-dialog__full {
    grid-column: auto;
  }
}
</style>
