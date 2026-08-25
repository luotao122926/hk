<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'

import {reactive, watch} from 'vue'
import type {JobRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: JobRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: JobRow]
}>()

const localModel = reactive<JobRow>({
  jobId: undefined,
  jobName: '',
  jobGroup: 'DEFAULT',
  invokeTarget: '',
  cronExpression: '',
  misfirePolicy: '3',
  concurrent: '1',
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => Object.assign(localModel, value),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="dialog-mask">
    <section aria-modal="true" class="dialog-card" role="dialog">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">定时任务</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>任务名称</span>
          <input v-model="localModel.jobName" maxlength="64" placeholder="请输入任务名称" type="text"/>
        </label>
        <label class="dialog-field">
          <span>任务分组</span>
          <input v-model="localModel.jobGroup" maxlength="64" placeholder="例如 DEFAULT" type="text"/>
        </label>
        <label class="dialog-field dialog-field--full">
          <span>调用目标</span>
          <input v-model="localModel.invokeTarget" maxlength="500"
                 placeholder="例如 ryTask.ryMultipleParams('hk', true, 2000L)" type="text"/>
        </label>
        <label class="dialog-field dialog-field--full">
          <span>Cron 表达式</span>
          <input v-model="localModel.cronExpression" maxlength="255" placeholder="例如 0/10 * * * * ?" type="text"/>
        </label>
        <label class="dialog-field">
          <span>执行策略</span>
          <SystemSelectField v-model="localModel.misfirePolicy"
                             :options="[{value:'1',label:'立即执行'},{value:'2',label:'执行一次'},{value:'3',label:'放弃执行'}]"
                             placeholder="请选择"/>
        </label>
        <div class="dialog-field">
          <span>并发执行</span>
          <SystemBooleanSwitch v-model="localModel.concurrent" active-label="允许" active-value="0"
                               aria-label="并发执行" inactive-label="禁止" inactive-value="1"/>
        </div>
        <label class="dialog-field">
          <span>任务状态</span>
          <SystemSelectField v-model="localModel.status" :options="[{value:'0',label:'正常'},{value:'1',label:'暂停'}]"
                             placeholder="请选择"/>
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
  z-index: 70;
  display: grid;
  place-items: center;
  padding: 24px;
  overflow: hidden;
  background: rgba(15, 23, 42, 0.36);
}

.dialog-card {
  width: min(760px, 100%);
  max-height: calc(100vh - 48px);
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 22px;
  overflow: hidden;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.22);
}

.dialog-header,
.dialog-footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.dialog-header h3,
.dialog-eyebrow {
  margin: 0;
}

.dialog-header h3 {
  margin-top: 4px;
  color: #0f172a;
  font-size: 20px;
}

.dialog-eyebrow {
  color: #16a34a;
  font-size: 12px;
  font-weight: 800;
}

.dialog-grid {
  min-height: 0;
  display: grid;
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

.dialog-field input,
.dialog-field select,
.dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.42);
  border-radius: 8px;
  padding: 9px 11px;
  background: #fff;
  color: #0f172a;
  font-family: inherit;
  font-size: 13px;
}

.dialog-field input,
.dialog-field select {
  height: var(--system-control-height);
}

.dialog-field textarea {
  resize: vertical;
}

.dialog-btn,
.dialog-close {
  border: 0;
  border-radius: 8px;
  background: #16a34a;
  color: #fff;
  cursor: pointer;
  font-weight: 700;
}

.dialog-btn--ghost,
.dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-btn:disabled {
  cursor: not-allowed;
  opacity: 0.62;
}

@media (max-width: 640px) {
  .dialog-grid {
    grid-template-columns: 1fr;
  }

  .dialog-field--full {
    grid-column: auto;
  }
}
</style>
