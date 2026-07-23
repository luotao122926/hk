<script lang="ts" setup>
import {computed, onBeforeUnmount, onMounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import {getUnlockRedirectPath, getUserProfile, logout, unlockScreen, unlockScreenState} from '@hk/core'

const router = useRouter()
const profile = getUserProfile()
const password = ref('')
const loading = ref(false)
const errorMessage = ref('')
const currentTime = ref('')
const currentDate = ref('')
let timer: number | undefined

const displayName = computed(() => profile?.nickName || profile?.userName || '当前用户')

function syncClock() {
  const now = new Date()
  currentTime.value = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
  currentDate.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

async function handleUnlock() {
  if (!password.value) {
    errorMessage.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    await unlockScreen(password.value)
    unlockScreenState()
    await router.replace(getUnlockRedirectPath())
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '解锁失败'
    password.value = ''
  } finally {
    loading.value = false
  }
}

async function handleLogout() {
  try {
    await logout()
  } finally {
    await router.replace('/login')
  }
}

onMounted(() => {
  syncClock()
  timer = window.setInterval(syncClock, 1000)
})

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer)
  }
})
</script>

<template>
  <div class="lock-page">
    <section class="lock-card">
      <p class="lock-time">{{ currentTime }}</p>
      <p class="lock-date">{{ currentDate }}</p>
      <h1 class="lock-title">{{ displayName }}</h1>
      <p class="lock-desc">系统已锁定，请输入登录密码继续进入工作区。</p>

      <div class="lock-input">
        <input v-model="password" placeholder="请输入登录密码" type="password" @keyup.enter="handleUnlock"/>
        <button :disabled="loading" @click="handleUnlock">{{ loading ? '解锁中...' : '解锁' }}</button>
      </div>

      <p v-if="errorMessage" class="lock-error">{{ errorMessage }}</p>

      <button class="lock-logout" type="button" @click="handleLogout">退出并重新登录</button>
    </section>
  </div>
</template>

<style scoped>
.lock-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: radial-gradient(circle at top, rgba(37, 99, 235, 0.25), transparent 30%),
  linear-gradient(135deg, #0f172a 0%, #1e293b 45%, #0f766e 100%);
}

.lock-card {
  width: min(100%, 460px);
  padding: 34px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(18px);
  color: white;
  box-shadow: 0 30px 80px rgba(2, 6, 23, 0.28);
}

.lock-time {
  margin: 0;
  font-size: 54px;
  font-weight: 200;
  letter-spacing: 0.06em;
}

.lock-date {
  margin: 10px 0 0;
  color: rgba(255, 255, 255, 0.72);
}

.lock-title {
  margin: 32px 0 8px;
  font-size: 28px;
}

.lock-desc {
  margin: 0 0 24px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.76);
}

.lock-input {
  display: grid;
  grid-template-columns: 1fr 120px;
  gap: 12px;
}

.lock-input input,
.lock-input button,
.lock-logout {
  border-radius: 18px;
  border: none;
  padding: 14px 16px;
  font-size: 15px;
}

.lock-input input {
  background: rgba(255, 255, 255, 0.12);
  color: white;
}

.lock-input input::placeholder {
  color: rgba(255, 255, 255, 0.52);
}

.lock-input button {
  cursor: pointer;
  font-weight: 700;
  background: white;
  color: #0f172a;
}

.lock-error {
  margin: 14px 0 0;
  color: #fecaca;
}

.lock-logout {
  width: 100%;
  margin-top: 18px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.84);
}
</style>
