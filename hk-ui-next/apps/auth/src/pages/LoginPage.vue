<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  clearRememberedAccount,
  getInfo,
  getRememberedAccount,
  isSystemAccount,
  login,
  resolveAccountHome,
  setRememberedAccount,
  unlockScreenState,
  type UserProfile
} from '@hk/core'
import { runtimeEnv } from '@hk/config'
import AuthFrame from '../components/AuthFrame.vue'
import { useCaptcha } from '../composables/useCaptcha'

const router = useRouter()
const route = useRoute()
const { captchaEnabled, captchaImage, captchaUuid, refreshCaptcha } = useCaptcha()

const form = reactive({
  username: 'admin',
  password: 'admin123',
  rememberMe: false,
  code: ''
})
const loading = ref(false)
const errorMessage = ref('')

const redirectPath = computed(() => {
  const redirect = route.query.redirect
  return typeof redirect === 'string' ? redirect : ''
})

function isLoginUrl(target: string) {
  if (!target) {
    return false
  }
  try {
    return new URL(target, window.location.origin).pathname.endsWith('/login')
  } catch {
    return target.endsWith('/login')
  }
}

function resolveRuntimeAccountHome(fallback: string) {
  const platformAppOrigin = import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk'
  const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'

  if (fallback.includes('/hk/system')) {
    return `${systemAppOrigin.replace(/\/$/, '')}/workspace`
  }
  return platformAppOrigin.replace(/\/$/, '') || '/'
}

function navigateToRedirect(user: UserProfile) {
  const accountHome = resolveRuntimeAccountHome(resolveAccountHome(user))
  if (isSystemAccount(user)) {
    window.location.href = accountHome
    return
  }

  const target = isLoginUrl(redirectPath.value) ? '' : redirectPath.value
  const nextUrl = target || accountHome
  if (/^https?:\/\//.test(nextUrl) || nextUrl.startsWith('/hk/')) {
    window.location.href = nextUrl
    return
  }
  router.replace(nextUrl)
}

function validateForm() {
  if (!form.username.trim()) {
    return '请输入账号'
  }
  if (!form.password) {
    return '请输入密码'
  }
  if (captchaEnabled.value && !form.code.trim()) {
    return '请输入验证码'
  }
  return ''
}

async function handleSubmit() {
  errorMessage.value = validateForm()
  if (errorMessage.value) {
    return
  }

  loading.value = true
  try {
    await login({
      username: form.username.trim(),
      password: form.password,
      code: form.code.trim(),
      uuid: captchaUuid.value
    })
    const info = await getInfo()
    unlockScreenState()

    if (form.rememberMe) {
      setRememberedAccount({
        username: form.username.trim(),
        password: form.password,
        rememberMe: true
      })
    } else {
      clearRememberedAccount()
    }

    navigateToRedirect(info.user)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败'
    form.code = ''
    await refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const remembered = getRememberedAccount()
  if (remembered?.rememberMe) {
    form.username = remembered.username
    form.password = remembered.password
    form.rememberMe = true
  }
  await refreshCaptcha()
})
</script>

<template>
  <AuthFrame title="登录认证中心" subtitle="迁移后的 auth 子应用已经接入真实接口，后续可以独立承接登录、注册和锁屏流程。">
    <form class="auth-form" @submit.prevent="handleSubmit">
      <label class="auth-field">
        <span>账号</span>
        <input v-model="form.username" type="text" autocomplete="username" placeholder="请输入账号" />
      </label>

      <label class="auth-field">
        <span>密码</span>
        <input v-model="form.password" type="password" autocomplete="current-password" placeholder="请输入密码" />
      </label>

      <div v-if="captchaEnabled" class="auth-captcha">
        <label class="auth-field" style="margin-bottom: 0;">
          <span>验证码</span>
          <input v-model="form.code" type="text" placeholder="请输入验证码" />
        </label>
        <button type="button" class="captcha-preview" @click="refreshCaptcha">
          <img v-if="captchaImage" :src="captchaImage" alt="captcha" />
          <span v-else>刷新验证码</span>
        </button>
      </div>

      <label class="auth-check">
        <input v-model="form.rememberMe" type="checkbox" />
        <span>记住账号信息</span>
      </label>

      <p v-if="errorMessage" class="auth-error">{{ errorMessage }}</p>

      <button class="auth-submit" type="submit" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </form>

    <div class="auth-links">
      <RouterLink to="/register">创建新账号</RouterLink>
      <span>·</span>
      <span>{{ runtimeEnv.appEnv }}</span>
    </div>
  </AuthFrame>
</template>

<style scoped>
.auth-form {
  display: grid;
  gap: 16px;
  margin-top: 24px;
}

.auth-field {
  display: grid;
  gap: 8px;
}

.auth-field span {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.auth-field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 16px;
  padding: 14px 16px;
  font-size: 15px;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.auth-field input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.12);
}

.auth-captcha {
  display: grid;
  grid-template-columns: 1fr 120px;
  gap: 12px;
  align-items: end;
}

.captcha-preview {
  height: 52px;
  border: 1px solid rgba(148, 163, 184, 0.25);
  border-radius: 16px;
  background: #f8fafc;
  cursor: pointer;
  overflow: hidden;
}

.captcha-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.auth-check {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: #475569;
  font-size: 14px;
}

.auth-error {
  margin: 0;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
  font-size: 14px;
}

.auth-submit {
  border: none;
  border-radius: 18px;
  padding: 14px 18px;
  background: linear-gradient(135deg, #2563eb, #0f766e);
  color: white;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
}

.auth-submit:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.auth-links {
  margin-top: 18px;
  display: flex;
  gap: 8px;
  align-items: center;
  color: #64748b;
  font-size: 14px;
}
</style>
