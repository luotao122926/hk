<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {reactive, watch} from 'vue'
import type {RoleRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: RoleRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: RoleRow]
}>()

const form = reactive<RoleRow>({
  roleId: undefined,
  roleName: '',
  roleKey: '',
  roleSort: 0,
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      form.roleId = value.roleId
      form.roleName = value.roleName || ''
      form.roleKey = value.roleKey || ''
      form.roleSort = value.roleSort ?? 0
      form.status = value.status || '0'
      form.remark = value.remark || ''
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {
    ...form,
    roleName: form.roleName.trim(),
    roleKey: form.roleKey.trim(),
    remark: form.remark?.trim()
  })
}
</script>

<template>
  <div v-if="open" class="dialog-mask">
    <section class="dialog-panel">
      <div class="dialog-header">
        <div>
          <p class="dialog-eyebrow">角色管理</p>
          <h2 class="dialog-title">{{ title }}</h2>
        </div>
        <button class="dialog-close" @click="emit('close')">关闭</button>
      </div>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>角色名称</span>
          <input v-model="form.roleName" placeholder="请输入角色名称" type="text"/>
        </label>

        <label class="dialog-field">
          <span>权限字符</span>
          <input v-model="form.roleKey" placeholder="请输入权限字符" type="text"/>
        </label>

        <label class="dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.roleSort" min="0" type="number"/>
        </label>

        <label class="dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" placeholder="请输入备注" rows="4"></textarea>
        </label>
      </div>

      <div class="dialog-actions">
        <button :disabled="loading" class="dialog-submit" @click="handleSubmit">{{
            loading ? '提交中...' : '提交'
          }}
        </button>
        <button class="dialog-cancel" @click="emit('close')">取消</button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: grid;
  place-items: center;
  z-index: 56;
  padding: 24px;
}

.dialog-panel {
  width: min(100%, 860px);
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  background: white;
  border-radius: 28px;
  padding: 28px;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.14);
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #64748b;
}

.dialog-title {
  margin: 0;
  font-size: 28px;
}

.dialog-close, .dialog-submit, .dialog-cancel {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  cursor: pointer;
}

.dialog-close, .dialog-cancel {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-submit {
  background: #2563eb;
  color: white;
  font-weight: 700;
}

.dialog-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.dialog-field input, .dialog-field select, .dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.dialog-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 760px) {
  .dialog-grid {
    grid-template-columns: 1fr;
  }
}
</style>

