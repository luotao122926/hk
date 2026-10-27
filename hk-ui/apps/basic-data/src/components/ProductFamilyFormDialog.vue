<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {ProductFamilyRow} from '@hk/core'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ProductFamilyRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ProductFamilyRow] }>()
const localModel = reactive<ProductFamilyRow>({
  productFamilyCode: '', productFamilyName: '', aggLevel: 1, enabledFlag: '是', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined,
      productFamilyCode: '',
      productFamilyName: '',
      aggLevel: 1, enabledFlag: '是',
      status: '0',
      remark: '',
      ...value
    }),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage" :loading="loading" :open="open" :title="title"
                       eyebrow="产品组资料" @close="emit('close')" @submit="handleSubmit">
    <div class="product-family-dialog__grid system-dialog-grid">
      <label class="system-dialog-field" data-column-code="productFamilyCode"><span>产品组编码</span><input v-model.trim="localModel.productFamilyCode" maxlength="20"
                                           placeholder="请输入产品组编码"/></label>
      <label class="system-dialog-field" data-column-code="productFamilyName"><span>产品组名称</span><input v-model.trim="localModel.productFamilyName" maxlength="50"
                                           placeholder="请输入产品组名称"/></label>
      <label class="system-dialog-field" data-column-code="aggLevel"><span>聚合层级</span><input v-model.number="localModel.aggLevel" type="number"
                                              min="1" max="99" step="1" placeholder="请输入1至99的整数"/></label>
      <label class="product-family-switch-field system-dialog-field" data-column-code="enabledFlag">
        <span>是否启用</span>
        <SystemBooleanSwitch v-model="localModel.enabledFlag" active-label="已启用" active-value="是"
                             inactive-label="未启用" inactive-value="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span>
        <BasicDataStatusSwitch v-model="localModel.status"/>
      </label>
      <label class="product-family-dialog__full system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="localModel.remark"
                                                                           maxlength="500" placeholder="请输入备注"
                                                                           rows="3"/></label>
    </div>
  </BasicDataFormDialog>
</template>

<style scoped>
.product-family-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.product-family-dialog {
  width: min(720px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.product-family-dialog__header, .product-family-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.product-family-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.product-family-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.product-family-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.product-family-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.product-family-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.product-family-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.product-family-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.product-family-dialog__grid input, .product-family-dialog__grid select, .product-family-dialog__grid textarea {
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

.product-family-dialog__grid input:focus, .product-family-dialog__grid select:focus, .product-family-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.product-family-dialog__full {
  grid-column: 1 / -1;
}

.product-family-switch-field {
  align-content: start;
}

.product-family-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.product-family-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.product-family-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.product-family-btn--ghost {
  background: #fff;
  color: #334155;
}

.product-family-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.product-family-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .product-family-dialog__grid {
    grid-template-columns: 1fr;
  }

  .product-family-dialog__full {
    grid-column: auto;
  }
}
</style>
