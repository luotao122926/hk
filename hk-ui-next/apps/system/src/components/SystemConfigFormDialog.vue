<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {reactive, watch} from 'vue'
import type {ConfigRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: ConfigRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: ConfigRow]
}>()

const localModel = reactive<ConfigRow>({
  configId: undefined,
  configName: '',
  configKey: '',
  configValue: '',
  configType: 'N',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        configId: undefined,
        configName: '',
        configKey: '',
        configValue: '',
        configType: 'N',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {
    ...localModel
  })
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">参数配置</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>参数名称</span>
          <input v-model="localModel.configName" placeholder="请输入参数名称" type="text"/>
        </label>

        <label class="dialog-field">
          <span>参数键名</span>
          <input v-model="localModel.configKey" placeholder="请输入参数键名" type="text"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>参数键值</span>
          <textarea v-model="localModel.configValue" placeholder="请输入参数键值" rows="4"/>
        </label>

        <label class="dialog-field">
          <span>系统内置</span>
          <SystemSelectField v-model="localModel.configType" :options="[{value:'Y',label:'是'},{value:'N',label:'否'}]" placeholder="请选择" />
        </label>

        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" placeholder="请输入备注" rows="3"/>
        </label>
      </div>

      <footer class="dialog-footer">
        <button class="dialog-btn dialog-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="dialog-btn" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.32);
  display: grid;
  place-items: center;
  padding: 24px;
  z-index: 50;
}

.dialog-card {
  width: min(720px, 100%);
  border-radius: 28px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
  display: grid;
  gap: 20px;
}

.dialog-header,
.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #16a34a;
  font-weight: 700;
}

.dialog-header h3 {
  margin: 0;
  font-size: 24px;
}

.dialog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dialog-field input,
.dialog-field select,
.dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  font-family: inherit;
}

.dialog-btn,
.dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
}

.dialog-btn {
  background: #16a34a;
  color: white;
}

.dialog-btn--ghost,
.dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>
