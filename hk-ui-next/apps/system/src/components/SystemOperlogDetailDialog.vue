<script lang="ts" setup>
import {computed} from 'vue'
import type {OperlogRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  modelValue: OperlogRow | null
}>()

const emit = defineEmits<{
  close: []
}>()

const businessTypeLabel = computed(() => {
  const value = String(props.modelValue?.businessType ?? '')
  const map: Record<string, string> = {
    '0': '其它',
    '1': '新增',
    '2': '修改',
    '3': '删除',
    '4': '授权',
    '5': '导出',
    '6': '导入',
    '7': '强退',
    '8': '生成代码',
    '9': '清空数据'
  }
  return map[value] || value || '-'
})

function formatJson(value?: string) {
  if (!value) return '无数据'
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">操作日志</p>
          <h3>操作日志详情</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="detail-grid">
        <article class="detail-panel">
          <h4>基本信息</h4>
          <p><strong>操作模块：</strong>{{ modelValue?.title || '-' }}</p>
          <p><strong>业务类型：</strong>{{ businessTypeLabel }}</p>
          <p><strong>操作时间：</strong>{{ modelValue?.operTime || '-' }}</p>
          <p><strong>执行状态：</strong>{{ String(modelValue?.status ?? '1') === '0' ? '正常' : '异常' }}</p>
        </article>

        <article class="detail-panel">
          <h4>操作人</h4>
          <p><strong>操作人员：</strong>{{ modelValue?.operName || '-' }}</p>
          <p><strong>所属部门：</strong>{{ modelValue?.deptName || '-' }}</p>
          <p><strong>操作地址：</strong>{{ modelValue?.operIp || '-' }}</p>
          <p><strong>归属地：</strong>{{ modelValue?.operLocation || '-' }}</p>
        </article>

        <article class="detail-panel detail-panel--full">
          <h4>请求信息</h4>
          <p><strong>请求方式：</strong>{{ modelValue?.requestMethod || '-' }}</p>
          <p><strong>请求地址：</strong>{{ modelValue?.operUrl || '-' }}</p>
          <p><strong>操作方法：</strong>{{ modelValue?.method || '-' }}</p>
          <p><strong>耗时：</strong>{{ modelValue?.costTime ?? 0 }} ms</p>
        </article>

        <article class="detail-panel detail-panel--full">
          <h4>请求参数</h4>
          <pre class="detail-code">{{ formatJson(modelValue?.operParam) }}</pre>
        </article>

        <article class="detail-panel detail-panel--full">
          <h4>返回结果</h4>
          <pre class="detail-code">{{ formatJson(modelValue?.jsonResult) }}</pre>
        </article>

        <article v-if="String(modelValue?.status ?? '0') !== '0'"
                 class="detail-panel detail-panel--full detail-panel--error">
          <h4>异常信息</h4>
          <pre class="detail-code">{{ modelValue?.errorMsg || '-' }}</pre>
        </article>
      </div>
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
  z-index: 60;
}

.dialog-card {
  width: min(980px, 100%);
  max-height: 92vh;
  overflow: auto;
  border-radius: 28px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
  display: grid;
  gap: 20px;
}

.dialog-header {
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

.dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
  background: #e2e8f0;
  color: #0f172a;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.detail-panel {
  border-radius: 20px;
  background: #f8fafc;
  padding: 18px;
}

.detail-panel--full {
  grid-column: 1 / -1;
}

.detail-panel--error {
  background: #fff1f2;
}

.detail-panel h4 {
  margin: 0 0 12px;
  font-size: 16px;
}

.detail-panel p {
  margin: 8px 0;
  color: #334155;
}

.detail-code {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13px;
  line-height: 1.5;
  color: #0f172a;
}
</style>
