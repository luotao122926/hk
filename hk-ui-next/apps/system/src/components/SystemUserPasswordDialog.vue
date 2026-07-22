<script lang="ts" setup>
import {ref, watch} from 'vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  userName: string
}>()

const emit = defineEmits<{
  close: []
  submit: [password: string]
}>()

const password = ref('')
const confirmPassword = ref('')
const errorMessage = ref('')

watch(
    () => props.open,
    (open) => {
      if (open) {
        password.value = ''
        confirmPassword.value = ''
        errorMessage.value = ''
      }
    }
)

function handleSubmit() {
  if (!password.value) {
    errorMessage.value = '请输入新密码'
    return
  }
  if (password.value !== confirmPassword.value) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }
  errorMessage.value = ''
  emit('submit', password.value)
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-panel dialog-panel--compact">
      <div class="dialog-header">
        <div>
          <p class="dialog-eyebrow">用户管理</p>
          <h2 class="dialog-title">重置密码</h2>
        </div>
        <button class="dialog-close" @click="emit('close')">关闭</button>
      </div>

      <p class="dialog-desc">正在为用户 <strong>{{ userName || '-' }}</strong> 设置新密码。</p>

      <div class="dialog-grid dialog-grid--single">
        <label class="dialog-field">
          <span>新密码</span>
          <input v-model="password" placeholder="请输入新密码" type="password"/>
        </label>
        <label class="dialog-field">
          <span>确认密码</span>
          <input v-model="confirmPassword" placeholder="请再次输入新密码" type="password"/>
        </label>
      </div>

      <p v-if="errorMessage" class="dialog-error">{{ errorMessage }}</p>

      <div class="dialog-actions">
        <button :disabled="loading" class="dialog-submit" @click="handleSubmit">{{
            loading ? '提交中...' : '确认重置'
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
  z-index: 56;
  padding: 24px;
}

.dialog-panel {
  width: min(100%, 860px);
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  background: white;
  border-radius: 28px;
  padding: 28px;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.14);
}

.dialog-panel--compact {
  width: min(100%, 520px);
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

.dialog-desc {
  margin: 18px 0 0;
  color: #475569;
  line-height: 1.7;
}

.dialog-close, .dialog-submit, .dialog-cancel {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  cursor: pointer;
}

.dialog-close, .dialog-cancel {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-submit {
  background: #2563eb;
  color: white;
  font-weight: 700;
}

.dialog-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.dialog-grid--single {
  grid-template-columns: 1fr;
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

.dialog-field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dialog-error {
  margin: 16px 0 0;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.dialog-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
