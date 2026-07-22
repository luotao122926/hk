<script lang="ts" setup>
import {computed} from 'vue'
import type {PostOption, RoleOption, UserFormPayload} from '@hk/core'

const props = defineProps<{
  open: boolean
  user: UserFormPayload | null
  postOptions: PostOption[]
  roleOptions: RoleOption[]
}>()

const emit = defineEmits<{
  close: []
}>()

const sexLabel = computed(() => {
  const value = String(props.user?.sex ?? '')
  if (value === '0') return '男'
  if (value === '1') return '女'
  if (value === '2') return '未知'
  return '-'
})

const statusLabel = computed(() => String(props.user?.status ?? '1') === '0' ? '启用' : '停用')

const roleNames = computed(() => {
  const ids = new Set(props.user?.roleIds || [])
  const names = props.roleOptions.filter((item) => ids.has(item.roleId)).map((item) => item.roleName)
  return names.length ? names.join(' / ') : '-'
})

const postNames = computed(() => {
  const ids = new Set(props.user?.postIds || [])
  const names = props.postOptions.filter((item) => ids.has(item.postId)).map((item) => item.postName)
  return names.length ? names.join(' / ') : '-'
})
</script>

<template>
  <div v-if="open" class="drawer-mask" @click.self="emit('close')">
    <aside class="drawer-panel">
      <div class="drawer-header">
        <div>
          <p class="drawer-eyebrow">用户管理</p>
          <h2 class="drawer-title">用户详情</h2>
        </div>
        <button class="drawer-close" @click="emit('close')">关闭</button>
      </div>

      <template v-if="user">
        <section class="drawer-section">
          <h3 class="drawer-section-title">基本信息</h3>
          <div class="drawer-grid">
            <div class="drawer-item"><span>用户昵称</span><strong>{{ user.nickName || '-' }}</strong></div>
            <div class="drawer-item"><span>所属部门</span><strong>{{ user.dept?.deptName || '-' }}</strong></div>
            <div class="drawer-item"><span>手机号码</span><strong>{{ user.phonenumber || '-' }}</strong></div>
            <div class="drawer-item"><span>邮箱地址</span><strong>{{ user.email || '-' }}</strong></div>
            <div class="drawer-item"><span>登录账号</span><strong>{{ user.userName || '-' }}</strong></div>
            <div class="drawer-item"><span>用户状态</span><strong>{{ statusLabel }}</strong></div>
            <div class="drawer-item"><span>岗位</span><strong>{{ postNames }}</strong></div>
            <div class="drawer-item"><span>用户性别</span><strong>{{ sexLabel }}</strong></div>
            <div class="drawer-item drawer-item--full"><span>角色</span><strong>{{ roleNames }}</strong></div>
          </div>
        </section>

        <section class="drawer-section">
          <h3 class="drawer-section-title">其他信息</h3>
          <div class="drawer-grid">
            <div class="drawer-item"><span>创建者</span><strong>{{ user.createBy || '-' }}</strong></div>
            <div class="drawer-item"><span>创建时间</span><strong>{{ user.createTime || '-' }}</strong></div>
            <div class="drawer-item"><span>更新者</span><strong>{{ user.updateBy || '-' }}</strong></div>
            <div class="drawer-item"><span>更新时间</span><strong>{{ user.updateTime || '-' }}</strong></div>
            <div class="drawer-item"><span>最后登录 IP</span><strong>{{ user.loginIp || '-' }}</strong></div>
            <div class="drawer-item"><span>最后登录时间</span><strong>{{ user.loginDate || '-' }}</strong></div>
            <div class="drawer-item drawer-item--full"><span>备注</span><strong>{{ user.remark || '-' }}</strong></div>
          </div>
        </section>
      </template>
    </aside>
  </div>
</template>

<style scoped>
.drawer-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: flex;
  justify-content: flex-end;
  z-index: 50;
}

.drawer-panel {
  width: min(100%, 760px);
  height: 100%;
  background: white;
  padding: 28px;
  box-shadow: -16px 0 40px rgba(15, 23, 42, 0.12);
  overflow-y: auto;
  display: grid;
  gap: 24px;
}

.drawer-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.drawer-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #64748b;
}

.drawer-title {
  margin: 0;
  font-size: 28px;
}

.drawer-close {
  border: none;
  border-radius: 12px;
  padding: 10px 14px;
  background: #e2e8f0;
  cursor: pointer;
}

.drawer-section {
  display: grid;
  gap: 14px;
}

.drawer-section-title {
  margin: 0;
  font-size: 18px;
  color: #0f172a;
}

.drawer-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.drawer-item {
  display: grid;
  gap: 8px;
  padding: 14px;
  border-radius: 16px;
  background: #f8fafc;
}

.drawer-item span {
  font-size: 12px;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.drawer-item strong {
  font-size: 15px;
  color: #0f172a;
  word-break: break-word;
}

.drawer-item--full {
  grid-column: 1 / -1;
}

@media (max-width: 760px) {
  .drawer-grid {
    grid-template-columns: 1fr;
  }
}
</style>
