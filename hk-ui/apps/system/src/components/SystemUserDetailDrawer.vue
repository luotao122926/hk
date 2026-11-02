<script lang="ts" setup>
import {computed} from 'vue'
import {formatDisplayTime, type PostOption, type RoleOption, type UserFormPayload} from '@hk/core'

const props = defineProps<{
  open: boolean
  user: UserFormPayload | null
  columnCodes: string[]
  unrestricted: boolean
  postOptions: PostOption[]
  roleOptions: RoleOption[]
}>()

const emit = defineEmits<{
  close: []
}>()

const sexLabel = computed(() => {
  const value = String(props.user?.sex ?? '')
  if (value === '0') {
    return '男'
  }
  if (value === '1') {
    return '女'
  }
  if (value === '2') {
    return '未知'
  }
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

const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)))

function canShowField(...codes: string[]) {
  return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code))
}

const hasBasicFields = computed(() => [
  ['nickName'],
  ['deptId', 'deptName', 'dept'],
  ['phonenumber'],
  ['email'],
  ['userName'],
  ['status'],
  ['postIds', 'postName', 'posts'],
  ['sex'],
  ['roleIds', 'roleName', 'roles']
].some((codes) => canShowField(...codes)))

const hasOtherFields = computed(() => [
  'createBy',
  'createTime',
  'updateBy',
  'updateTime',
  'loginIp',
  'loginDate',
  'remark'
].some((code) => canShowField(code)))
</script>

<template>
  <div v-if="open" class="drawer-mask">
    <aside class="drawer-panel" data-column-access-managed>
      <div class="drawer-header">
        <div>
          <p class="drawer-eyebrow">用户管理</p>
          <h2 class="drawer-title">用户详情</h2>
        </div>
        <button class="drawer-close" @click="emit('close')">关闭</button>
      </div>

      <template v-if="user">
        <section v-if="hasBasicFields" class="drawer-section">
          <h3 class="drawer-section-title">基本信息</h3>
          <div class="drawer-grid">
            <div v-if="canShowField('nickName')" class="drawer-item">
              <span>用户昵称</span><strong>{{ user.nickName || '-' }}</strong></div>
            <div v-if="canShowField('deptId', 'deptName', 'dept')" class="drawer-item">
              <span>所属部门</span><strong>{{ user.dept?.deptName || '-' }}</strong></div>
            <div v-if="canShowField('phonenumber')" class="drawer-item">
              <span>手机号码</span><strong>{{ user.phonenumber || '-' }}</strong></div>
            <div v-if="canShowField('email')" class="drawer-item"><span>邮箱地址</span><strong>{{
                user.email || '-'
              }}</strong></div>
            <div v-if="canShowField('userName')" class="drawer-item">
              <span>登录账号</span><strong>{{ user.userName || '-' }}</strong></div>
            <div v-if="canShowField('status')" class="drawer-item"><span>用户状态</span><strong>{{
                statusLabel
              }}</strong></div>
            <div v-if="canShowField('postIds', 'postName', 'posts')" class="drawer-item">
              <span>岗位</span><strong>{{ postNames }}</strong></div>
            <div v-if="canShowField('sex')" class="drawer-item"><span>用户性别</span><strong>{{ sexLabel }}</strong>
            </div>
            <div v-if="canShowField('roleIds', 'roleName', 'roles')" class="drawer-item">
              <span>角色</span><strong>{{ roleNames }}</strong></div>
          </div>
        </section>

        <section v-if="hasOtherFields" class="drawer-section">
          <h3 class="drawer-section-title">其他信息</h3>
          <div class="drawer-grid">
            <div v-if="canShowField('createBy')" class="drawer-item"><span>创建者</span><strong>{{
                user.createBy || '-'
              }}</strong></div>
            <div v-if="canShowField('createTime')" class="drawer-item">
              <span>创建时间</span><strong>{{ formatDisplayTime(user.createTime) }}</strong></div>
            <div v-if="canShowField('updateBy')" class="drawer-item"><span>更新者</span><strong>{{
                user.updateBy || '-'
              }}</strong></div>
            <div v-if="canShowField('updateTime')" class="drawer-item">
              <span>更新时间</span><strong>{{ formatDisplayTime(user.updateTime) }}</strong></div>
            <div v-if="canShowField('loginIp')" class="drawer-item">
              <span>最后登录 IP</span><strong>{{ user.loginIp || '-' }}</strong></div>
            <div v-if="canShowField('loginDate')" class="drawer-item">
              <span>最后登录时间</span><strong>{{ formatDisplayTime(user.loginDate) }}</strong></div>
            <div v-if="canShowField('remark')" class="drawer-item"><span>备注</span><strong>{{
                user.remark || '-'
              }}</strong></div>
          </div>
        </section>

        <p v-if="!hasBasicFields && !hasOtherFields" class="drawer-empty">暂无可查看字段</p>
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
  width: min(100%, 680px);
  height: 100%;
  background: white;
  padding: 20px;
  box-shadow: -16px 0 40px rgba(15, 23, 42, 0.12);
  overflow-y: auto;
  display: grid;
  align-content: start;
  gap: 16px;
}

.drawer-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.drawer-eyebrow {
  margin: 0 0 4px;
  font-size: 11px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #64748b;
}

.drawer-title {
  margin: 0;
  font-size: 22px;
}

.drawer-close {
  border: 1px solid #c9dbe9;
  border-radius: 9px;
  padding: 0 13px;
  background: #f8fbfd;
  color: #38566d;
  cursor: pointer;
}

.drawer-section {
  display: grid;
  gap: 9px;
}

.drawer-section-title {
  margin: 0;
  padding-bottom: 7px;
  border-bottom: 1px solid #e4edf4;
  color: #38566d;
  font-size: 14px;
  font-weight: 700;
}

.drawer-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 8px;
}

.drawer-item {
  display: grid;
  grid-template-columns: minmax(72px, 88px) minmax(0, 1fr);
  align-items: start;
  gap: 8px;
  min-width: 0;
  padding: 9px 10px;
  border: 1px solid #e2ebf2;
  border-radius: 8px;
  background: #fbfdff;
}

.drawer-item span {
  font-size: 12px;
  color: #64748b;
  line-height: 1.55;
}

.drawer-item strong {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.55;
  color: #0f172a;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.drawer-empty {
  margin: 0;
  padding: 32px 0;
  color: #64748b;
  text-align: center;
}

@media (max-width: 760px) {
  .drawer-panel {
    padding: 16px;
  }

  .drawer-grid {
    grid-template-columns: 1fr;
  }
}
</style>

