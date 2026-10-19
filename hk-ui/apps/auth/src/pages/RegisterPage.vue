<script lang="ts" setup>
import {onMounted, reactive, shallowRef} from 'vue'
import {useRouter} from 'vue-router'
import {register} from '@hk/core'
import AuthErrorMessage from '../components/AuthErrorMessage.vue'
import AuthFrame from '../components/AuthFrame.vue'
import {useCaptcha} from '../composables/useCaptcha'

const router = useRouter()
const {captchaEnabled, captchaImage, captchaUuid, refreshCaptcha} = useCaptcha()

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  code: ''
})
const loading = shallowRef(false)
const errorMessage = shallowRef('')
const successMessage = shallowRef('')

function validateForm() {
  if (!form.username.trim()) {
    return '请输入账号'
  }
  if (form.username.trim().length < 2 || form.username.trim().length > 20) {
    return '账号长度需要在 2 到 20 个字符之间'
  }
  if (!form.password) {
    return '请输入密码'
  }
  if (form.password !== form.confirmPassword) {
    return '两次输入的密码不一致'
  }
  if (captchaEnabled.value && !form.code.trim()) {
    return '请输入验证码'
  }
  return ''
}

async function handleSubmit() {
  errorMessage.value = validateForm()
  successMessage.value = ''
  if (errorMessage.value) {
    return
  }

  loading.value = true
  try {
    await register({
      username: form.username.trim(),
      password: form.password,
      confirmPassword: form.confirmPassword,
      code: form.code.trim(),
      uuid: captchaUuid.value
    })
    successMessage.value = `账号 ${form.username.trim()} 注册成功，请继续登录。`
    setTimeout(() => {
      router.push('/login')
    }, 1200)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '注册失败'
    form.code = ''
    await refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(refreshCaptcha)
</script>

<template>
  <AuthFrame title="注册">
    <form class="auth-form" @submit.prevent="handleSubmit">
      <label class="auth-field">
        <span class="auth-field__label">账号</span>
        <input v-model="form.username" autocomplete="username" class="auth-field__input" placeholder="请输入账号"
               type="text"/>
      </label>

      <label class="auth-field">
        <span class="auth-field__label">密码</span>
        <input v-model="form.password" autocomplete="new-password" class="auth-field__input" placeholder="请输入密码"
               type="password"/>
      </label>

      <label class="auth-field">
        <span class="auth-field__label">确认密码</span>
        <input v-model="form.confirmPassword" autocomplete="new-password" class="auth-field__input"
               placeholder="请再次输入密码" type="password"/>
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
      <p v-if="successMessage" class="auth-success" role="status">{{ successMessage }}</p>

      <button :disabled="loading" class="auth-submit" type="submit">
        {{ loading ? '提交中...' : '注册' }}
      </button>
    </form>

    <div class="auth-links">
      <span>已有账号？</span>
      <RouterLink class="auth-link" to="/login">返回登录</RouterLink>
    </div>
  </AuthFrame>
</template>
