<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted, watch} from 'vue'
import {RouterLink, useRoute, useRouter} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {formatDisplayTime, showError} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {useSystemProfile} from '../composables/useSystemProfile'

const route = useRoute()
const router = useRouter()
const service = getService('system')
const {
  loading,
  saving,
  passwordSaving,
  avatarSaving,
  errorMessage,
  successMessage,
  passwordMessage,
  avatarMessage,
  profile,
  roleGroup,
  postGroup,
  activeTab,
  profileForm,
  passwordForm,
  displayName,
  avatarUrl,
  fetchProfile,
  submitProfile,
  submitPassword,
  uploadAvatar
} = useSystemProfile()

function syncTabFromRoute() {
  activeTab.value = route.params.activeTab === 'password' ? 'password' : 'info'
}

async function handleProfileSubmit() {
  try {
    await submitProfile()
  } catch (error) {
    await showError(error instanceof Error ? error.message : '保存基本资料失败')
  }
}

async function handlePasswordSubmit() {
  try {
    await submitPassword()
  } catch (error) {
    await showError(error instanceof Error ? error.message : '修改密码失败')
  }
}

async function handleAvatarChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) {
    return
  }
  try {
    await uploadAvatar(file)
  } catch (error) {
    await showError(error instanceof Error ? error.message : '更新头像失败')
  } finally {
    input.value = ''
  }
}

function switchTab(tab: 'info' | 'password') {
  activeTab.value = tab
  router.replace({path: tab === 'password' ? '/profile/password' : '/profile/info'})
}

watch(() => route.params.activeTab, syncTabFromRoute, {immediate: true})

onMounted(fetchProfile)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 个人中心`"
      data-button-access-managed
      description="个人中心继续归属到 system 子应用，当前已经覆盖头像上传、基本资料维护和密码修改。"
  >
    <div class="profile-layout">
      <aside class="hk-panel profile-side">
        <p class="hk-eyebrow">个人信息</p>
        <label class="avatar-card">
          <input accept="image/*" class="avatar-input" type="file" @change="handleAvatarChange"/>
          <div v-if="avatarUrl" class="avatar-image-wrap">
            <img :src="avatarUrl" alt="头像" class="avatar-image"/>
          </div>
          <div v-else class="avatar-fallback">{{ displayName.slice(0, 1) }}</div>
          <span class="avatar-tip">{{ avatarSaving ? '上传中...' : '点击更换头像' }}</span>
        </label>

        <p v-if="avatarMessage" class="profile-success">{{ avatarMessage }}</p>
        <p v-if="errorMessage" class="profile-error">{{ errorMessage }}</p>

        <ul class="profile-meta">
          <li><span>用户名称</span><strong>{{ profile?.userName || '-' }}</strong></li>
          <li><span>手机号码</span><strong>{{ profile?.phonenumber || '-' }}</strong></li>
          <li><span>邮箱地址</span><strong>{{ profile?.email || '-' }}</strong></li>
          <li><span>所属部门</span><strong>{{ profile?.dept?.deptName || '-' }}
            <template v-if="postGroup"> / {{ postGroup }}</template>
          </strong></li>
          <li><span>所属角色</span><strong>{{ roleGroup || '-' }}</strong></li>
          <li><span>创建日期</span><strong>{{ formatDisplayTime(profile?.createTime, 'yyyy-MM-dd') }}</strong></li>
        </ul>

        <div class="profile-side-actions">
          <RouterLink class="profile-link" to="/users">进入用户管理</RouterLink>
        </div>
      </aside>

      <section class="hk-panel profile-main">
        <div class="profile-tabs">
          <button :class="{ 'is-active': activeTab === 'info' }" class="profile-tab" @click="switchTab('info')">
            基本资料
          </button>
          <button :class="{ 'is-active': activeTab === 'password' }" class="profile-tab" @click="switchTab('password')">
            修改密码
          </button>
        </div>

        <div v-if="activeTab === 'info'" class="profile-form-wrap">
          <div class="profile-form-head">
            <div>
              <p class="hk-eyebrow">资料维护</p>
              <h2 class="hk-card-title">基本资料</h2>
            </div>
            <p v-if="successMessage" class="profile-success">{{ successMessage }}</p>
          </div>

          <div class="profile-form-grid">
            <label class="profile-field">
              <span>用户昵称</span>
              <input v-model="profileForm.nickName" maxlength="30" placeholder="请输入用户昵称" type="text"/>
            </label>
            <label class="profile-field">
              <span>手机号码</span>
              <input v-model="profileForm.phonenumber" maxlength="11" placeholder="请输入手机号码" type="text"/>
            </label>
            <label class="profile-field">
              <span>邮箱</span>
              <input v-model="profileForm.email" maxlength="50" placeholder="请输入邮箱地址" type="email"/>
            </label>
            <label class="profile-field">
              <span>性别</span>
              <SystemSelectField v-model="profileForm.sex" :options="[{value:'0',label:'男'},{value:'1',label:'女'}]"
                                 placeholder="请选择"/>
            </label>
          </div>

          <div class="profile-actions">
            <button :disabled="saving || loading" class="profile-btn" @click="handleProfileSubmit">
              {{ saving ? '保存中...' : '保存资料' }}
            </button>
          </div>
        </div>

        <div v-else class="profile-form-wrap">
          <div class="profile-form-head">
            <div>
              <p class="hk-eyebrow">安全设置</p>
              <h2 class="hk-card-title">修改密码</h2>
            </div>
            <p v-if="passwordMessage" class="profile-success">{{ passwordMessage }}</p>
          </div>

          <div class="profile-form-grid">
            <label class="profile-field profile-field--full">
              <span>旧密码</span>
              <input v-model="passwordForm.oldPassword" placeholder="请输入旧密码" type="password"/>
            </label>
            <label class="profile-field profile-field--full">
              <span>新密码</span>
              <input v-model="passwordForm.newPassword" placeholder="请输入新密码" type="password"/>
            </label>
            <label class="profile-field profile-field--full">
              <span>确认密码</span>
              <input v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" type="password"/>
            </label>
          </div>

          <div class="profile-actions">
            <button :disabled="passwordSaving || loading" class="profile-btn" @click="handlePasswordSubmit">
              {{ passwordSaving ? '提交中...' : '修改密码' }}
            </button>
          </div>
        </div>
      </section>
    </div>
  </AppShell>
</template>

<style scoped>
.profile-layout {
  display: grid;
  grid-template-columns: minmax(280px, 360px) minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.profile-side, .profile-main, .profile-form-wrap {
  display: grid;
  gap: 18px;
}

.avatar-card {
  display: grid;
  justify-items: center;
  gap: 14px;
  padding: 20px;
  border-radius: 22px;
  background: linear-gradient(180deg, rgba(22, 163, 74, 0.08), rgba(15, 118, 110, 0.02));
  cursor: pointer;
}

.avatar-input {
  display: none;
}

.avatar-image-wrap, .avatar-fallback {
  width: 132px;
  height: 132px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  overflow: hidden;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.16);
  background: #dcfce7;
  color: #166534;
  font-size: 48px;
  font-weight: 700;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-tip {
  font-size: 13px;
  color: #475569;
}

.profile-meta {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 12px;
}

.profile-meta li {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.16);
}

.profile-meta span {
  color: #64748b;
}

.profile-meta strong {
  text-align: right;
  word-break: break-word;
}

.profile-side-actions, .profile-tabs, .profile-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.profile-link, .profile-tab, .profile-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border-radius: 14px;
  font-weight: 700;
}

.profile-link {
  background: #e2e8f0;
  color: #0f172a;
}

.profile-tabs {
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.profile-tab {
  border: none;
  cursor: pointer;
  background: #f8fafc;
  color: #475569;
}

.profile-tab.is-active {
  background: #16a34a;
  color: white;
}

.profile-form-head {
  display: flex;
  align-items: start;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.profile-form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.profile-field {
  display: grid;
  gap: 8px;
}

.profile-field--full {
  grid-column: 1 / -1;
}

.profile-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.profile-field input, .profile-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.profile-btn {
  border: none;
  cursor: pointer;
  background: #16a34a;
  color: white;
}

.profile-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.profile-success {
  margin: 0;
  color: #166534;
  background: #dcfce7;
  border-radius: 12px;
  padding: 10px 12px;
}

.profile-error {
  margin: 0;
  color: #b91c1c;
  background: #fef2f2;
  border-radius: 12px;
  padding: 10px 12px;
}

@media (max-width: 960px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .profile-form-grid {
    grid-template-columns: 1fr;
  }
}
</style>

