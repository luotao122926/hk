<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@hk/core'
import AuthFrame from '../components/AuthFrame.vue'
import { useCaptcha } from '../composables/useCaptcha'

const router = useRouter()
const { captchaEnabled, captchaImage, captchaUuid, refreshCaptcha } = useCaptcha()

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  code: ''
})
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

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
  <AuthFrame title="创建认证账号" subtitle="注册流程已经迁移到新的 auth 子应用，后面可以继续独立扩展验证码、租户和安全策略。">
    <form class="auth-form" @submit.prevent="handleSubmit">
      <label class="auth-field">
        <span>账号</span>
        <input v-model="form.username" type="text" autocomplete="username" placeholder="请输入账号" />
      </label>

      <label class="auth-field">
        <span>密码</span>
        <input v-model="form.password" type="password" autocomplete="new-password" placeholder="请输入密码" />
      </label>

      <label class="auth-field">
        <span>确认密码</span>
        <input v-model="form.confirmPassword" type="password" autocomplete="new-password" placeholder="请再次输入密码" />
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

      <p v-if="errorMessage" class="auth-error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="auth-success">{{ successMessage }}</p>

      <button class="auth-submit" type="submit" :disabled="loading">
        {{ loading ? '提交中...' : '注册' }}
      </button>
    </form>

    <div class="auth-links">
      <RouterLink to="/login">返回登录</RouterLink>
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
}

.auth-field input:focus {
  outline: none;
  border-color: #0891b2;
  box-shadow: 0 0 0 4px rgba(8, 145, 178, 0.12);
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

.auth-error,
.auth-success {
  margin: 0;
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
}

.auth-error {
  background: #fef2f2;
  color: #b91c1c;
}

.auth-success {
  background: #ecfdf5;
  color: #047857;
}

.auth-submit {
  border: none;
  border-radius: 18px;
  padding: 14px 18px;
  background: linear-gradient(135deg, #0891b2, #2563eb);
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
  color: #64748b;
  font-size: 14px;
}
</style>
