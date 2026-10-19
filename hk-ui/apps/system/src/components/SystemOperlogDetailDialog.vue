<script lang="ts" setup>
import {computed} from 'vue'
import {formatDisplayTime, type OperlogRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  modelValue: OperlogRow | null
  columnCodes: string[]
  unrestricted: boolean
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

const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)))

function canShowField(...codes: string[]) {
  return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code))
}

const hasBasicFields = computed(() => ['title', 'businessType', 'operTime', 'status']
    .some((code) => canShowField(code)))
const hasOperatorFields = computed(() => ['operName', 'deptName', 'operIp', 'operLocation']
    .some((code) => canShowField(code)))
const hasRequestFields = computed(() => ['requestMethod', 'operUrl', 'method', 'costTime']
    .some((code) => canShowField(code)))
const hasAuditFields = computed(() => ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark']
    .some((code) => canShowField(code)))
const canShowError = computed(() => canShowField('errorMsg')
    && String(props.modelValue?.status ?? '0') !== '0')
const hasVisibleFields = computed(() => hasBasicFields.value
    || hasOperatorFields.value
    || hasRequestFields.value
    || hasAuditFields.value
    || ['operParam', 'jsonResult'].some((code) => canShowField(code))
    || canShowError.value)

function formatJson(value?: string) {
  if (!value) {
    return '无数据'
  }
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}
</script>

<template>
  <div v-if="open" class="dialog-mask">
    <section class="dialog-card" data-column-access-managed>
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">操作日志</p>
          <h3>操作日志详情</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="detail-grid">
        <article v-if="hasBasicFields" class="detail-panel">
          <h4>基本信息</h4>
          <p v-if="canShowField('title')"><strong>操作模块：</strong>{{ modelValue?.title || '-' }}</p>
          <p v-if="canShowField('businessType')"><strong>业务类型：</strong>{{ businessTypeLabel }}</p>
          <p v-if="canShowField('operTime')"><strong>操作时间：</strong>{{ formatDisplayTime(modelValue?.operTime) }}</p>
          <p v-if="canShowField('status')">
            <strong>执行状态：</strong>{{ String(modelValue?.status ?? '1') === '0' ? '正常' : '异常' }}</p>
        </article>

        <article v-if="hasOperatorFields" class="detail-panel">
          <h4>操作人</h4>
          <p v-if="canShowField('operName')"><strong>操作人员：</strong>{{ modelValue?.operName || '-' }}</p>
          <p v-if="canShowField('deptName')"><strong>所属部门：</strong>{{ modelValue?.deptName || '-' }}</p>
          <p v-if="canShowField('operIp')"><strong>操作地址：</strong>{{ modelValue?.operIp || '-' }}</p>
          <p v-if="canShowField('operLocation')"><strong>归属地：</strong>{{ modelValue?.operLocation || '-' }}</p>
        </article>

        <article v-if="hasRequestFields" class="detail-panel detail-panel--full">
          <h4>请求信息</h4>
          <p v-if="canShowField('requestMethod')"><strong>请求方式：</strong>{{ modelValue?.requestMethod || '-' }}</p>
          <p v-if="canShowField('operUrl')"><strong>请求地址：</strong>{{ modelValue?.operUrl || '-' }}</p>
          <p v-if="canShowField('method')"><strong>操作方法：</strong>{{ modelValue?.method || '-' }}</p>
          <p v-if="canShowField('costTime')"><strong>耗时：</strong>{{ modelValue?.costTime ?? 0 }} ms</p>
        </article>

        <article v-if="hasAuditFields" class="detail-panel">
          <h4>基础信息</h4>
          <p v-if="canShowField('createBy')"><strong>创建人：</strong>{{ modelValue?.createBy || '-' }}</p>
          <p v-if="canShowField('createTime')"><strong>创建时间：</strong>{{ formatDisplayTime(modelValue?.createTime) }}
          </p>
          <p v-if="canShowField('updateBy')"><strong>更新人：</strong>{{ modelValue?.updateBy || '-' }}</p>
          <p v-if="canShowField('updateTime')"><strong>更新时间：</strong>{{ formatDisplayTime(modelValue?.updateTime) }}
          </p>
          <p v-if="canShowField('remark')"><strong>备注：</strong>{{ modelValue?.remark || '-' }}</p>
        </article>

        <article v-if="canShowField('operParam')" class="detail-panel detail-panel--full">
          <h4>请求参数</h4>
          <pre class="detail-code">{{ formatJson(modelValue?.operParam) }}</pre>
        </article>

        <article v-if="canShowField('jsonResult')" class="detail-panel detail-panel--full">
          <h4>返回结果</h4>
          <pre class="detail-code">{{ formatJson(modelValue?.jsonResult) }}</pre>
        </article>

        <article v-if="canShowError"
                 class="detail-panel detail-panel--full detail-panel--error">
          <h4>异常信息</h4>
          <pre class="detail-code">{{ modelValue?.errorMsg || '-' }}</pre>
        </article>

        <p v-if="!hasVisibleFields" class="detail-empty">暂无可查看字段</p>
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
  width: min(860px, 100%);
  max-height: 92vh;
  overflow: auto;
  border-radius: 16px;
  background: #fff;
  padding: 18px;
  box-shadow: 0 22px 56px rgba(15, 23, 42, 0.2);
  display: grid;
  gap: 12px;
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
  font-size: 20px;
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
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  align-content: start;
  gap: 9px;
}

.detail-panel {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  align-content: start;
  gap: 7px 12px;
  min-width: 0;
  border: 1px solid #e2ebf2;
  border-radius: 9px;
  background: #fbfdff;
  padding: 11px 12px;
}

.detail-panel--full {
  grid-column: 1 / -1;
}

.detail-panel--error {
  background: #fff1f2;
}

.detail-panel h4 {
  grid-column: 1 / -1;
  margin: 0 0 2px;
  padding-bottom: 7px;
  border-bottom: 1px solid #e4edf4;
  color: #38566d;
  font-size: 14px;
}

.detail-panel p {
  min-width: 0;
  margin: 0;
  font-size: 13px;
  line-height: 1.55;
  color: #334155;
  overflow-wrap: anywhere;
}

.detail-panel p strong {
  color: #64748b;
  font-size: 12px;
  font-weight: 600;
}

.detail-code {
  grid-column: 1 / -1;
  margin: 0;
  max-height: 180px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 12px;
  line-height: 1.5;
  color: #0f172a;
}

.detail-empty {
  grid-column: 1 / -1;
  margin: 0;
  padding: 32px 0;
  color: #64748b;
  text-align: center;
}

@media (max-width: 720px) {
  .dialog-mask {
    padding: 12px;
  }

  .dialog-card {
    padding: 14px;
  }

  .detail-grid,
  .detail-panel {
    grid-template-columns: 1fr;
  }
}
</style>
