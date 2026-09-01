<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'

import {reactive, shallowRef, watch} from 'vue'
import type {IntegrationApiRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: IntegrationApiRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: IntegrationApiRow]
}>()

const localModel = reactive<IntegrationApiRow>({
  channelCode: '',
  apiCode: '',
  direction: 'OUTBOUND',
  operationType: 'PULL'
})
const headerParamsText = shallowRef('{}')
const bodyParamsText = shallowRef('{}')
const formError = shallowRef('')

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, value)
      headerParamsText.value = JSON.stringify(value.requestHeaderParams || {}, null, 2)
      bodyParamsText.value = JSON.stringify(value.requestBodyParams || {}, null, 2)
      formError.value = ''
    },
    {immediate: true, deep: true}
)

function parseObject(text: string, fieldName: string) {
  const value: unknown = JSON.parse(text || '{}')
  if (!value || Array.isArray(value) || typeof value !== 'object') {
    throw new Error(`${fieldName}必须是 JSON 对象`)
  }
  return value as Record<string, unknown>
}

function handleSubmit() {
  formError.value = ''
  try {
    emit('submit', {
      ...localModel,
      requestHeaderParams: parseObject(headerParamsText.value, '请求头参数'),
      requestBodyParams: parseObject(bodyParamsText.value, '请求体参数')
    })
  } catch (error) {
    formError.value = error instanceof Error ? error.message : '请求参数格式不正确'
  }
}
</script>

<template>
  <div v-if="open" class="dialog-mask">
    <section class="dialog-card integration-dialog">
      <header class="dialog-header">
        <h3>{{ title }}</h3>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid integration-dialog-grid">
        <label class="dialog-field">
          <span>系统编码</span>
          <input v-model="localModel.channelCode" placeholder="请输入系统编码" type="text">
        </label>
        <label class="dialog-field">
          <span>系统名称</span>
          <input v-model="localModel.channelName" placeholder="请输入系统名称" type="text">
        </label>
        <label class="dialog-field">
          <span>接口编码</span>
          <input v-model="localModel.apiCode" placeholder="请输入接口编码" type="text">
        </label>
        <label class="dialog-field">
          <span>接口名称</span>
          <input v-model="localModel.apiName" placeholder="请输入接口名称" type="text">
        </label>
        <label class="dialog-field">
          <span>接口方向</span>
          <SystemSelectField v-model="localModel.direction"
                             :options="[{value:'INBOUND',label:'第三方访问当前服务'},{value:'OUTBOUND',label:'当前服务访问第三方'}]"
                             placeholder="请选择"/>
        </label>
        <label class="dialog-field">
          <span>操作类型</span>
          <SystemSelectField v-model="localModel.operationType"
                             :options="[{value:'PULL',label:'拉取'},{value:'PUSH',label:'推送'}]" placeholder="请选择"/>
        </label>
        <label class="dialog-field">
          <span>请求方式</span>
          <SystemSelectField v-model="localModel.requestMethod"
                             :options="[{value:'GET',label:'GET'},{value:'POST',label:'POST'},{value:'PUT',label:'PUT'},{value:'DELETE',label:'DELETE'}]"
                             placeholder="请选择"/>
        </label>
        <label class="dialog-field">
          <span>显示顺序</span>
          <input v-model.number="localModel.sortOrder" min="0" type="number">
        </label>
        <label class="dialog-field dialog-field--full">
          <span>基础地址</span>
          <input v-model="localModel.baseUrl" placeholder="https://api.example.com" type="text">
        </label>
        <label class="dialog-field dialog-field--full">
          <span>请求路径</span>
          <input v-model="localModel.requestPath" placeholder="/api/data" type="text">
        </label>
        <label class="dialog-field dialog-field--full">
          <span>请求头参数</span>
          <textarea v-model="headerParamsText" rows="5" spellcheck="false"/>
        </label>
        <label class="dialog-field dialog-field--full">
          <span>请求体参数</span>
          <textarea v-model="bodyParamsText" rows="6" spellcheck="false"/>
        </label>
        <div class="dialog-field">
          <span>是否分批</span>
          <SystemBooleanSwitch v-model="localModel.batchEnabled" :active-value="true" :inactive-value="false"
                               aria-label="是否分批"/>
        </div>
        <label class="dialog-field">
          <span>分批参数位置</span>
          <SystemSelectField v-model="localModel.batchParamPosition"
                             :options="[{value:'HEADER',label:'请求头'},{value:'QUERY',label:'查询参数'},{value:'BODY',label:'请求体'}]"
                             placeholder="请选择"/>
        </label>
        <label class="dialog-field">
          <span>批次序号参数</span>
          <input v-model="localModel.batchNoParam" type="text">
        </label>
        <label class="dialog-field">
          <span>单批数量参数</span>
          <input v-model="localModel.batchSizeParam" type="text">
        </label>
        <label class="dialog-field">
          <span>起始批次</span>
          <input v-model.number="localModel.batchStartNo" min="0" type="number">
        </label>
        <label class="dialog-field">
          <span>单批数量</span>
          <input v-model.number="localModel.batchSize" min="1" type="number">
        </label>
        <label class="dialog-field">
          <span>最大批次数</span>
          <input v-model.number="localModel.maxBatchCount" min="1" type="number">
        </label>
        <label class="dialog-field">
          <span>连接超时（毫秒）</span>
          <input v-model.number="localModel.connectTimeout" min="1" type="number">
        </label>
        <label class="dialog-field">
          <span>读取超时（毫秒）</span>
          <input v-model.number="localModel.readTimeout" min="1" type="number">
        </label>
        <div class="dialog-field">
          <span>启用状态</span>
          <SystemBooleanSwitch v-model="localModel.enabled" :active-value="true" :inactive-value="false"
                               active-label="启用" aria-label="启用状态" inactive-label="停用"/>
        </div>
        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" rows="3"/>
        </label>
      </div>

      <p v-if="formError" class="dialog-error">{{ formError }}</p>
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
  z-index: 70;
  display: grid;
  place-items: center;
  padding: 24px;
  overflow: hidden;
  background: rgba(15, 23, 42, 0.36);
}

.integration-dialog {
  width: min(900px, 100%);
  max-height: calc(100vh - 48px);
  padding: 22px;
  gap: 18px;
  overflow: hidden;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.22);
}

.dialog-header, .dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.dialog-header h3 {
  margin: 0;
  color: #0f172a;
  font-size: 20px;
}

.integration-dialog-grid {
  min-height: 0;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  padding: 2px;
  overflow-y: auto;
}

.dialog-field {
  min-width: 0;
  display: grid;
  gap: 7px;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.dialog-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.dialog-field input, .dialog-field select, .dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.38);
  border-radius: 8px;
  padding: 9px 11px;
  background: #fff;
  color: #0f172a;
  font: inherit;
}

.dialog-field input, .dialog-field select {
  height: var(--system-control-height);
}

.dialog-field textarea {
  min-height: 88px;
  resize: vertical;
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 12px;
}

.dialog-btn, .dialog-close {
  border: 0;
  border-radius: 8px;
  padding: 0 14px;
  background: #16a34a;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.dialog-btn--ghost, .dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.dialog-error {
  margin: 0;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
}

@media (max-width: 720px) {
  .integration-dialog-grid {
    grid-template-columns: 1fr;
  }

  .dialog-field--full {
    grid-column: auto;
  }
}
</style>
