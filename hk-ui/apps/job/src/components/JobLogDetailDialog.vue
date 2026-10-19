<script lang="ts" setup>
import {computed, onBeforeUnmount, shallowRef, watch} from 'vue'
import {getJobLogContent, type JobLogRow} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'

const props = defineProps<{
  open: boolean
  log: JobLogRow | null
}>()

const emit = defineEmits<{
  close: []
}>()

const POLL_INTERVAL_MS = 2000

const content = shallowRef('')
const errorMessage = shallowRef('')
const loading = shallowRef(false)
const completed = shallowRef(false)
const nextLine = shallowRef(1)
let pollTimer: ReturnType<typeof setTimeout> | undefined
let requestVersion = 0

const statusText = computed(() => {
  if (loading.value && !content.value) {
    return '正在读取'
  }
  if (errorMessage.value) {
    return '读取失败'
  }
  return completed.value ? '读取完成' : '实时更新'
})

const executionStatus = computed(() => {
  const code = props.log?.handleCode
  if (code === 200) {
    return '成功'
  }
  if (code != null && code > 0) {
    return '失败'
  }
  return '处理中'
})

function clearPollTimer() {
  if (pollTimer !== undefined) {
    clearTimeout(pollTimer)
    pollTimer = undefined
  }
}

function normalizeLogContent(value?: string) {
  return (value || '').replace(/<br\s*\/?>/gi, '\n')
}

function resolveErrorMessage(value: unknown) {
  return value instanceof Error && value.message ? value.message : '读取日志详情失败'
}

function scheduleNextRead(version: number) {
  clearPollTimer()
  if (!props.open || completed.value || errorMessage.value || version !== requestVersion) {
    return
  }
  pollTimer = setTimeout(() => void readNextChunk(version), POLL_INTERVAL_MS)
}

async function readNextChunk(version: number) {
  const logId = props.log?.id
  if (!props.open || !logId || loading.value || version !== requestVersion) {
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    const response = await getJobLogContent(logId, nextLine.value)
    if (version !== requestVersion || !props.open || props.log?.id !== logId) {
      return
    }

    const data = response.data
    content.value += normalizeLogContent(data?.logContent)
    if (data?.toLineNum >= nextLine.value) {
      nextLine.value = data.toLineNum + 1
    }
    completed.value = data?.end === true
  } catch (error) {
    if (version === requestVersion && props.open) {
      errorMessage.value = resolveErrorMessage(error)
    }
  } finally {
    if (version === requestVersion) {
      loading.value = false
      scheduleNextRead(version)
    }
  }
}

function resetAndRead() {
  clearPollTimer()
  requestVersion += 1
  loading.value = false
  content.value = ''
  errorMessage.value = ''
  completed.value = false
  nextLine.value = 1
  if (props.open && props.log) {
    void readNextChunk(requestVersion)
  }
}

function close() {
  clearPollTimer()
  requestVersion += 1
  emit('close')
}

watch(
    [() => props.open, () => props.log?.id],
    ([open, logId]) => {
      if (open && logId) {
        resetAndRead()
        return
      }
      clearPollTimer()
      requestVersion += 1
    },
    {immediate: true}
)

onBeforeUnmount(() => {
  clearPollTimer()
  requestVersion += 1
})
</script>

<template>
  <SystemDialog
      :open="open"
      :status-text="statusText"
      eyebrow="运行日志"
      title="日志详情"
      width="min(1040px, 100%)"
      @close="close"
  >
    <div v-if="log" class="job-log-detail">
      <dl class="job-log-detail__meta">
        <div>
          <dt>日志编号</dt>
          <dd>{{ log.id }}</dd>
        </div>
        <div>
          <dt>任务编号</dt>
          <dd>{{ log.jobId }}</dd>
        </div>
        <div>
          <dt>Handler</dt>
          <dd>{{ log.executorHandler || '-' }}</dd>
        </div>
        <div>
          <dt>执行器地址</dt>
          <dd>{{ log.executorAddress || '-' }}</dd>
        </div>
        <div>
          <dt>执行状态</dt>
          <dd>{{ executionStatus }}</dd>
        </div>
        <div>
          <dt>读取状态</dt>
          <dd>{{ statusText }}</dd>
        </div>
      </dl>

      <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
      <div aria-live="polite" class="job-log-detail__console">
        <pre v-if="content">{{ content }}</pre>
        <p v-else-if="loading" class="job-log-detail__empty">正在读取日志...</p>
        <p v-else class="job-log-detail__empty">暂无日志内容</p>
      </div>
    </div>

    <template #footer>
      <SystemButton :disabled="loading || !log" size="dialog" variant="secondary" @click="resetAndRead">
        刷新
      </SystemButton>
      <SystemButton size="dialog" variant="ghost" @click="close">关闭</SystemButton>
    </template>
  </SystemDialog>
</template>

<style scoped>
.job-log-detail {
  display: grid;
  gap: 16px;
  min-width: 0;
}

.job-log-detail__meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 20px;
  margin: 0;
}

.job-log-detail__meta > div {
  display: grid;
  grid-template-columns: 88px minmax(0, 1fr);
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.job-log-detail__meta dt {
  color: #6b8399;
  font-size: 13px;
}

.job-log-detail__meta dd {
  min-width: 0;
  margin: 0;
  overflow-wrap: anywhere;
  color: #16324a;
  font-size: 13px;
  font-weight: 600;
}

.system-dialog-error {
  margin: 0;
  padding: 10px 12px;
  border: 1px solid #fecaca;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
}

.job-log-detail__console {
  min-height: 320px;
  max-height: min(56vh, 620px);
  overflow: auto;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #111827;
}

.job-log-detail__console pre {
  box-sizing: border-box;
  min-width: max-content;
  margin: 0;
  padding: 16px;
  color: #e5e7eb;
  font-family: Consolas, 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.65;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.job-log-detail__empty {
  margin: 0;
  padding: 32px 16px;
  color: #94a3b8;
  text-align: center;
}

@media (max-width: 700px) {
  .job-log-detail__meta {
    grid-template-columns: 1fr;
  }

  .job-log-detail__console {
    min-height: 260px;
  }
}
</style>
