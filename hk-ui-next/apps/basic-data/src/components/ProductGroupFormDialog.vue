<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {ProductGroupRow} from '@hk/core'
import ItemBooleanSwitch from './ItemBooleanSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ProductGroupRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ProductGroupRow] }>()
const localModel = reactive<ProductGroupRow>({
  productGroupCode: '', productGroupName: '', customSpecEnabled: '0', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined,
      productGroupCode: '',
      productGroupName: '',
      customSpecEnabled: '0',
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
  <div v-if="open" class="product-group-dialog-mask" role="presentation">
    <section aria-modal="true" class="product-group-dialog" role="dialog">
      <header class="product-group-dialog__header">
        <div><span>产品组资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="product-group-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="product-group-dialog__body">
        <p v-if="errorMessage" class="product-group-dialog__error">{{ errorMessage }}</p>
        <div class="product-group-dialog__grid">
          <label><span>产品组代码</span><input v-model.trim="localModel.productGroupCode" maxlength="64"
                                               placeholder="请输入产品组代码"/></label>
          <label><span>产品组名称</span><input v-model.trim="localModel.productGroupName" maxlength="100"
                                               placeholder="请输入产品组名称"/></label>
          <label class="product-group-switch-field">
            <span>自定义规格</span>
            <ItemBooleanSwitch v-model="localModel.customSpecEnabled" disabled-text="未启用" enabled-text="已启用"/>
          </label>
          <label><span>状态</span><select v-model="localModel.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select></label>
          <label class="product-group-dialog__full"><span>备注</span><textarea v-model="localModel.remark"
                                                                               maxlength="500" placeholder="请输入备注"
                                                                               rows="3"/></label>
        </div>
      </div>
      <footer class="product-group-dialog__footer">
        <button class="product-group-btn product-group-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="product-group-btn product-group-btn--primary" type="button"
                @click="handleSubmit">{{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.product-group-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.product-group-dialog {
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

.product-group-dialog__header, .product-group-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.product-group-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.product-group-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.product-group-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.product-group-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.product-group-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.product-group-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.product-group-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.product-group-dialog__grid input, .product-group-dialog__grid select, .product-group-dialog__grid textarea {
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

.product-group-dialog__grid input:focus, .product-group-dialog__grid select:focus, .product-group-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.product-group-dialog__full {
  grid-column: 1 / -1;
}

.product-group-switch-field {
  align-content: start;
}

.product-group-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.product-group-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.product-group-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.product-group-btn--ghost {
  background: #fff;
  color: #334155;
}

.product-group-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.product-group-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .product-group-dialog__grid {
    grid-template-columns: 1fr;
  }

  .product-group-dialog__full {
    grid-column: auto;
  }
}
</style>
