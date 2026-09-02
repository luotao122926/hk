<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {reactive, watch} from 'vue'
import type {DeptRow} from '@hk/core'

interface ParentOption {
  value: string | number
  label: string
}

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: DeptRow
  parentOptions: ParentOption[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: DeptRow]
}>()

const localModel = reactive<DeptRow>({
  deptId: undefined,
  parentId: 0,
  deptName: '',
  orderNum: 0,
  leader: '',
  phone: '',
  email: '',
  status: '0'
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        deptId: undefined,
        parentId: 0,
        deptName: '',
        orderNum: 0,
        leader: '',
        phone: '',
        email: '',
        status: '0',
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
  <div v-if="open" class="dialog-mask">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">部门管理</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>上级部门</span>
          <SystemSelectField v-model="localModel.parentId" :options="parentOptions" option-label="label"
                             option-value="value" placeholder="请选择"/>
        </label>

        <label class="dialog-field">
          <span>部门名称</span>
          <input v-model="localModel.deptName" placeholder="请输入部门名称" type="text"/>
        </label>

        <label class="dialog-field">
          <span>显示顺序</span>
          <input v-model.number="localModel.orderNum" min="0" type="number"/>
        </label>

        <label class="dialog-field">
          <span>负责人</span>
          <input v-model="localModel.leader" placeholder="请输入负责人" type="text"/>
        </label>

        <label class="dialog-field">
          <span>联系电话</span>
          <input v-model="localModel.phone" placeholder="请输入联系电话" type="text"/>
        </label>

        <label class="dialog-field">
          <span>邮箱</span>
          <input v-model="localModel.email" placeholder="请输入邮箱" type="email"/>
        </label>

        <label class="dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="localModel.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
      </div>

      <footer class="dialog-footer">
        <button class="dialog-btn dialog-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="dialog-btn" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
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
  width: min(760px, 100%);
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

.dialog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dialog-field input, .dialog-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
}

.dialog-btn, .dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
}

.dialog-btn {
  background: #16a34a;
  color: white;
}

.dialog-btn--ghost, .dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>

