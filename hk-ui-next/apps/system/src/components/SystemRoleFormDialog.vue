<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemDialog from './SystemDialog.vue'
import SystemButton from './SystemButton.vue'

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
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="角色管理" @close="emit('close')"
                @submit="handleSubmit">
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>角色名称</span>
          <input v-model="form.roleName" placeholder="请输入角色名称" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>权限字符</span>
          <input v-model="form.roleKey" placeholder="请输入权限字符" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.roleSort" min="0" type="number"/>
        </label>

        <label class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" placeholder="请输入备注" rows="4"></textarea>
        </label>
      </div>
      <template #footer="{close, submit}">
        <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
        <SystemButton :disabled="loading" size="dialog" variant="primary" @click="submit">
          {{ loading ? '提交中...' : '提交' }}
        </SystemButton>
      </template>
  </SystemDialog>
</template>
