<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {ProductionLineRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ProductionLineRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ProductionLineRow] }>()
const localModel = reactive<ProductionLineRow>({
  lineCode: '', lineName: '', orgId: undefined, orgName: '', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined,
      lineCode: '',
      lineName: '',
      orgId: undefined,
      orgName: '',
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
  <div v-if="open" class="item-dialog-mask" role="presentation">
    <section aria-modal="true" class="item-dialog" role="dialog">
      <header class="item-dialog__header">
        <div><span>产线资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="item-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="item-dialog__body">
        <p v-if="errorMessage" class="item-dialog__error">{{ errorMessage }}</p>
        <div class="item-dialog__grid">
          <label><span>产线编码</span><input v-model.trim="localModel.lineCode" maxlength="64"
                                             placeholder="请输入产线编码"/></label>
          <label><span>产线名称</span><input v-model.trim="localModel.lineName" maxlength="100"
                                             placeholder="请输入产线名称"/></label>
          <label><span>组织ID</span><input v-model.number="localModel.orgId" min="1" placeholder="请输入组织ID"
                                           type="number"/></label>
          <label><span>组织名称</span><input v-model.trim="localModel.orgName" maxlength="100"
                                             placeholder="请输入组织名称"/></label>
          <label><span>状态</span><select v-model="localModel.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select></label>
          <label class="item-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                      placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="item-dialog__footer">
        <button class="item-btn item-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="item-btn item-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.item-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.item-dialog {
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

.item-dialog__header, .item-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.item-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.item-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.item-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.item-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.item-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.item-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.item-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.item-dialog__grid input, .item-dialog__grid select, .item-dialog__grid textarea {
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

.item-dialog__grid input:focus, .item-dialog__grid select:focus, .item-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.item-dialog__full {
  grid-column: 1 / -1;
}

.item-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.item-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.item-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.item-btn--ghost {
  background: #fff;
  color: #334155;
}

.item-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.item-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .item-dialog__grid {
    grid-template-columns: 1fr;
  }

  .item-dialog__full {
    grid-column: auto;
  }
}
</style>
