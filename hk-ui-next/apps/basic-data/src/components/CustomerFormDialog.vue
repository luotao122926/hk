<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {CustomerRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: CustomerRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: CustomerRow] }>()
const localModel = reactive<CustomerRow>({
  customerCode: '', customerName: '', customerLevel: '', contactPhone: '',
  address: '', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, customerCode: '', customerName: '', customerLevel: '', contactPhone: '',
      address: '', status: '0', remark: '', ...value
    }),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="customer-dialog-mask" role="presentation">
    <section aria-modal="true" class="customer-dialog" role="dialog">
      <header class="customer-dialog__header">
        <div><span>客户资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="customer-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="customer-dialog__body">
        <p v-if="errorMessage" class="customer-dialog__error">{{ errorMessage }}</p>
        <div class="customer-dialog__grid">
          <label><span>客户编码</span><input v-model.trim="localModel.customerCode" maxlength="64"
                                             placeholder="请输入客户编码"/></label>
          <label><span>客户名称</span><input v-model.trim="localModel.customerName" maxlength="100"
                                             placeholder="请输入客户名称"/></label>
          <label><span>客户等级</span><input v-model.trim="localModel.customerLevel" maxlength="20"
                                             placeholder="请输入客户等级"/></label>
          <label>
            <span>联系方式</span>
            <input v-model.trim="localModel.contactPhone" inputmode="tel" maxlength="32"
                   placeholder="例如 +86-13800138000"/>
            <small>支持区号与手机号组合，也可直接填写手机号</small>
          </label>
          <label class="customer-dialog__full"><span>地址</span><input v-model.trim="localModel.address" maxlength="500"
                                                                       placeholder="请输入客户地址"/></label>
          <label><span>状态</span><select v-model="localModel.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select></label>
          <label class="customer-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                          placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="customer-dialog__footer">
        <button class="customer-btn customer-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="customer-btn customer-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.customer-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.customer-dialog {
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

.customer-dialog__header, .customer-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.customer-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.customer-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.customer-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.customer-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.customer-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.customer-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.customer-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.customer-dialog__grid input, .customer-dialog__grid select, .customer-dialog__grid textarea {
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

.customer-dialog__grid input:focus, .customer-dialog__grid select:focus, .customer-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.customer-dialog__grid small {
  color: #64748b;
  font-size: 12px;
  font-weight: 500;
}

.customer-dialog__full {
  grid-column: 1 / -1;
}

.customer-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.customer-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.customer-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.customer-btn--ghost {
  background: #fff;
  color: #334155;
}

.customer-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.customer-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .customer-dialog__grid {
    grid-template-columns: 1fr;
  }

  .customer-dialog__full {
    grid-column: auto;
  }
}
</style>
