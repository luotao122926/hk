<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemDialog from './SystemDialog.vue'
import SystemButton from './SystemButton.vue'

import {computed, reactive, watch} from 'vue'
import type {DeptNode, PostOption, RoleOption, UserFormPayload} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: UserFormPayload
  columnCodes: string[]
  unrestricted: boolean
  deptOptions: DeptNode[]
  postOptions: PostOption[]
  roleOptions: RoleOption[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: UserFormPayload]
}>()

const form = reactive<UserFormPayload>({
  userId: undefined,
  deptId: undefined,
  userName: '',
  userType: '00',
  nickName: '',
  password: '',
  phonenumber: '',
  email: '',
  sex: '0',
  status: '0',
  remark: '',
  postIds: [],
  roleIds: []
})

function applyModel(payload: UserFormPayload) {
  form.userId = payload.userId
  form.deptId = payload.deptId
  form.userName = payload.userName || ''
  form.userType = payload.userType || '00'
  form.nickName = payload.nickName || ''
  form.password = payload.password || ''
  form.phonenumber = payload.phonenumber || ''
  form.email = payload.email || ''
  form.sex = payload.sex || '0'
  form.status = payload.status || '0'
  form.remark = payload.remark || ''
  form.postIds = Array.isArray(payload.postIds) ? [...payload.postIds] : []
  form.roleIds = Array.isArray(payload.roleIds) ? [...payload.roleIds] : []
}

watch(
    () => props.modelValue,
    (value) => applyModel(value),
    {immediate: true, deep: true}
)

const flattenedDeptOptions = computed(() => {
  const items: Array<{ id: string | number; label: string }> = []

  function walk(nodes: DeptNode[], prefix = '') {
    nodes.forEach((node) => {
      const label = prefix ? `${prefix} / ${node.label}` : node.label
      items.push({id: node.id, label})
      if (node.children?.length) {
        walk(node.children, label)
      }
    })
  }

  walk(props.deptOptions)
  return items
})

const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)))

function canShowField(...codes: string[]) {
  return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code))
}

function handleSubmit() {
  emit('submit', {
    ...form,
    userName: form.userName?.trim(),
    nickName: form.nickName?.trim(),
    phonenumber: form.phonenumber?.trim(),
    email: form.email?.trim(),
    remark: form.remark?.trim()
  })
}
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="用户管理" @close="emit('close')"
                @submit="handleSubmit">
      <div class="system-dialog-grid" data-column-access-managed>
        <label v-if="canShowField('nickName')" class="system-dialog-field">
          <span>昵称</span>
          <input v-model="form.nickName" placeholder="请输入昵称" type="text"/>
        </label>

        <label v-if="canShowField('userName')" class="system-dialog-field">
          <span>用户名</span>
          <input v-model="form.userName" :disabled="Boolean(form.userId)" placeholder="请输入用户名" type="text"/>
        </label>

        <label v-if="!form.userId && canShowField('password')" class="system-dialog-field">
          <span>初始密码</span>
          <input v-model="form.password" placeholder="请输入初始密码" type="password"/>
        </label>

        <label v-if="!form.userId && canShowField('userType')" class="system-dialog-field">
          <span>用户类型</span>
          <SystemSelectField v-model="form.userType"
                             :options="[{value:'00',label:'系统平台'},{value:'01',label:'业务平台'}]"
                             placeholder="请选择"/>
        </label>

        <label v-if="canShowField('phonenumber')" class="system-dialog-field">
          <span>手机号码</span>
          <input v-model="form.phonenumber" placeholder="请输入手机号码" type="text"/>
        </label>

        <label v-if="canShowField('email')" class="system-dialog-field">
          <span>邮箱</span>
          <input v-model="form.email" placeholder="请输入邮箱" type="text"/>
        </label>

        <label v-if="canShowField('deptId', 'deptName', 'dept')" class="system-dialog-field" data-column-code="deptId|deptName|dept">
          <span>部门</span>
          <SystemSelectField v-model="form.deptId" :options="flattenedDeptOptions" option-label="label"
                             option-value="id" placeholder="请选择"/>
        </label>

        <label v-if="canShowField('sex')" class="system-dialog-field">
          <span>性别</span>
          <SystemSelectField v-model="form.sex"
                             :options="[{value:'0',label:'男'},{value:'1',label:'女'},{value:'2',label:'未知'}]"
                             placeholder="请选择"/>
        </label>

        <label v-if="canShowField('status')" class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>

        <label v-if="canShowField('postIds', 'postName', 'posts')" class="system-dialog-field system-dialog-field--full">
          <span>岗位</span>
          <SystemSelectField v-model="form.postIds" :options="postOptions" multiple option-label="postName"
                             option-value="postId" placeholder="请选择"/>
        </label>

        <label v-if="canShowField('roleIds', 'roleName', 'roles')" class="system-dialog-field system-dialog-field--full">
          <span>角色</span>
          <SystemSelectField v-model="form.roleIds" :options="roleOptions" multiple option-label="roleName"
                             option-value="roleId" placeholder="请选择"/>
        </label>

        <label v-if="canShowField('remark')" class="system-dialog-field system-dialog-field--full">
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

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: grid;
  place-items: center;
  z-index: 55;
  padding: 24px;
}

.dialog-panel {
  width: min(100%, 860px);
  max-height: calc(100vh - 48px);
  background: white;
  border-radius: 20px;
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
  border-radius: var(--system-control-radius, 10px);
  min-height: var(--system-control-height, 34px);
  padding: 0 14px;
  cursor: pointer;
}

.dialog-close, .dialog-cancel {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-submit {
  background: #16a34a;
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
  border-radius: var(--system-control-radius, 10px);
  padding: 8px 10px;
  font-size: var(--system-control-font-size, 13px);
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
