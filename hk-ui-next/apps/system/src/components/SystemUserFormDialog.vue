<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {DeptNode, PostOption, RoleOption, UserFormPayload} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: UserFormPayload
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
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-panel">
      <div class="dialog-header">
        <div>
          <p class="dialog-eyebrow">用户管理</p>
          <h2 class="dialog-title">{{ title }}</h2>
        </div>
        <button class="dialog-close" @click="emit('close')">关闭</button>
      </div>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>昵称</span>
          <input v-model="form.nickName" placeholder="请输入昵称" type="text"/>
        </label>

        <label class="dialog-field">
          <span>用户名</span>
          <input v-model="form.userName" :disabled="Boolean(form.userId)" placeholder="请输入用户名" type="text"/>
        </label>

        <label v-if="!form.userId" class="dialog-field">
          <span>初始密码</span>
          <input v-model="form.password" placeholder="请输入初始密码" type="password"/>
        </label>

        <label v-if="!form.userId" class="dialog-field">
          <span>用户类型</span>
          <select v-model="form.userType">
            <option value="00">系统平台</option>
            <option value="01">业务平台</option>
          </select>
        </label>

        <label class="dialog-field">
          <span>手机号码</span>
          <input v-model="form.phonenumber" placeholder="请输入手机号码" type="text"/>
        </label>

        <label class="dialog-field">
          <span>邮箱</span>
          <input v-model="form.email" placeholder="请输入邮箱" type="text"/>
        </label>

        <label class="dialog-field">
          <span>部门</span>
          <select v-model="form.deptId">
            <option :value="undefined">请选择部门</option>
            <option v-for="dept in flattenedDeptOptions" :key="dept.id" :value="dept.id">{{ dept.label }}</option>
          </select>
        </label>

        <label class="dialog-field">
          <span>性别</span>
          <select v-model="form.sex">
            <option value="0">男</option>
            <option value="1">女</option>
            <option value="2">未知</option>
          </select>
        </label>

        <label class="dialog-field">
          <span>状态</span>
          <select v-model="form.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>岗位</span>
          <select v-model="form.postIds" multiple size="4">
            <option v-for="post in postOptions" :key="post.postId" :value="post.postId">{{ post.postName }}</option>
          </select>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>角色</span>
          <select v-model="form.roleIds" multiple size="4">
            <option v-for="role in roleOptions" :key="role.roleId" :value="role.roleId">{{ role.roleName }}</option>
          </select>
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
