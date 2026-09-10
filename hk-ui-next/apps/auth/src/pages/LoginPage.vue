<script lang="ts" setup>
import {computed, onMounted, reactive, shallowRef} from 'vue'
import {useRoute} from 'vue-router'
import {getInfo, login, resolveAccountHome, resolveLoginRedirect, unlockScreenState} from '@hk/core'
import AuthFrame from '../components/AuthFrame.vue'
import AuthErrorMessage from '../components/AuthErrorMessage.vue'
import {useCaptcha} from '../composables/useCaptcha'

const route = useRoute()
const {captchaEnabled, captchaImage, captchaUuid, refreshCaptcha} = useCaptcha()

const form = reactive({
  username: 'admin',
  password: 'admin123',
  code: ''
})
const loading = shallowRef(false)
const errorMessage = shallowRef('')

const redirectPath = computed(() => resolveLoginRedirect(route.query.redirect))

async function navigateAfterLogin() {
  if (redirectPath.value) {
    window.location.replace(redirectPath.value)
    return
  }

  const response = await getInfo({redirectOnUnauthorized: false})
  window.location.replace(resolveAccountHome(response.user))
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
    unlockScreenState()

    await navigateAfterLogin()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败'
    form.code = ''
    await refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await refreshCaptcha()
})
</script>

<template>
  <AuthFrame title="登录">
    <form class="auth-form" @submit.prevent="handleSubmit">
      <label class="auth-field">
        <span class="auth-field__label">账号</span>
        <input v-model="form.username" autocomplete="username" class="auth-field__input" placeholder="请输入账号"
               type="text"/>
      </label>

      <label class="auth-field">
        <span class="auth-field__label">密码</span>
        <input v-model="form.password" autocomplete="current-password" class="auth-field__input"
               placeholder="请输入密码" type="password"/>
      </label>

      <div v-if="captchaEnabled" class="auth-captcha">
        <label class="auth-field" style="margin-bottom: 0;">
          <span class="auth-field__label">验证码</span>
          <input v-model="form.code" class="auth-field__input" placeholder="请输入验证码" type="text"/>
        </label>
        <button aria-label="刷新验证码" class="auth-captcha__preview" type="button" @click="refreshCaptcha">
          <img v-if="captchaImage" :src="captchaImage" alt="验证码" class="auth-captcha__image"/>
          <span v-else>刷新验证码</span>
        </button>
      </div>

      <AuthErrorMessage v-if="errorMessage" :message="errorMessage"/>

      <button :disabled="loading" class="auth-submit" type="submit">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </form>

    <div class="auth-links">
      <span>还没有账号？</span>
      <RouterLink class="auth-link" to="/register">立即注册</RouterLink>
    </div>
  </AuthFrame>
</template>
