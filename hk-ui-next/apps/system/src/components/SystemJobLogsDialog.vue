<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {watch} from 'vue'
import {exportCsv, formatDisplayTime, type JobLogRow, type JobRow, showNotice} from '@hk/core'
import SystemDateRangeField from './SystemDateRangeField.vue'
import SystemMoreActions from './SystemMoreActions.vue'
import SystemPagination from './SystemPagination.vue'
import {useSystemJobLogs} from '../composables/useSystemJobLogs'

const props = defineProps<{
  open: boolean
  job: JobRow | null
}>()

const emit = defineEmits<{
  close: []
}>()

const {
  loading, cleaning, deletingId, errorMessage, rows, total, query, hasRows,
  fetchLogs, removeLog, cleanLogs, resetFilters
} = useSystemJobLogs()

watch(
    () => props.open,
    async (open) => {
      if (!open) return
      resetFilters(props.job?.jobName || '', props.job?.jobGroup || '')
      await fetchLogs()
    }
)

async function handleSearch() {
  query.pageNum = 1
  await fetchLogs()
}

async function handleReset() {
  resetFilters(props.job?.jobName || '', props.job?.jobGroup || '')
  await fetchLogs()
}

async function handleDelete(row: JobLogRow) {
  if (row.jobLogId == null || !await showNotice(`确认删除任务日志 ${row.jobLogId} 吗？`)) return
  try {
    await removeLog(row.jobLogId)
  } catch (error) {
    console.error(error)
  }
}

async function handleClean() {
  if (!await showNotice('确认清空全部任务日志吗？')) return
  try {
    await cleanLogs()
  } catch (error) {
    console.error(error)
  }
}

function handleExport() {
  exportCsv<JobLogRow>('job-logs.csv', [
    {label: '日志编号', value: 'jobLogId'},
    {label: '任务名称', value: 'jobName'},
    {label: '任务分组', value: 'jobGroup'},
    {label: '调用目标', value: 'invokeTarget'},
    {label: '执行状态', value: (row) => row.status === '0' ? '成功' : '失败'},
    {label: '日志信息', value: 'jobMessage'},
    {label: '异常信息', value: 'exceptionInfo'},
    {label: '开始时间', value: (row) => formatDisplayTime(row.startTime || row.createTime)},
    {label: '结束时间', value: (row) => formatDisplayTime(row.endTime)}
  ], rows.value)
}
</script>

<template>
  <div v-if="open" class="job-log-mask">
    <section aria-modal="true" class="job-log-dialog" role="dialog">
      <header class="job-log-header">
        <div>
          <p>任务日志</p>
          <h3>{{ job?.jobName || '全部任务' }}</h3>
        </div>
        <button class="job-log-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="job-log-content">
        <div class="job-log-toolbar">
          <label class="job-log-field">
            <span>任务名称</span>
            <input v-model="query.jobName" placeholder="请输入任务名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="job-log-field">
            <span>任务分组</span>
            <input v-model="query.jobGroup" placeholder="请输入任务分组" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="job-log-field">
            <span>执行状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'成功'},{value:'1',label:'失败'}]"
                               placeholder="请选择"/>
          </label>
          <SystemDateRangeField v-model:end="query.endTime" v-model:start="query.beginTime"/>
          <div class="job-log-actions">
            <button :disabled="loading" class="job-log-btn" type="button" @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </button>
            <SystemMoreActions>
              <button data-button-access-ignore="true" type="button" @click="handleReset">重置</button>
              <button :disabled="!rows.length" data-button-access-ignore="true" type="button" @click="handleExport">
                导出
              </button>
              <button :disabled="cleaning" class="job-log-danger" data-button-access-ignore="true" type="button"
                      @click="handleClean">
                {{ cleaning ? '清空中...' : '清空日志' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>

        <p v-if="errorMessage" class="job-log-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="job-log-table-wrap">
          <table class="job-log-table">
            <thead>
            <tr>
              <th>日志编号</th>
              <th>任务名称</th>
              <th>分组</th>
              <th>调用目标</th>
              <th>状态</th>
              <th>日志信息</th>
              <th>开始时间</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.jobLogId">
              <td>{{ row.jobLogId }}</td>
              <td>{{ row.jobName || '-' }}</td>
              <td>{{ row.jobGroup || '-' }}</td>
              <td>{{ row.invokeTarget || '-' }}</td>
              <td><span :class="row.status === '0' ? 'is-success' : 'is-failed'"
                        class="job-log-status">{{ row.status === '0' ? '成功' : '失败' }}</span></td>
              <td>{{ row.exceptionInfo || row.jobMessage || '-' }}</td>
              <td>{{ formatDisplayTime(row.startTime || row.createTime) }}</td>
              <td>
                <div class="job-log-row-actions">
                  <button :disabled="deletingId === row.jobLogId" class="job-log-link job-log-danger" type="button"
                          @click="handleDelete(row)">
                    {{ deletingId === row.jobLogId ? '删除中...' : '删除' }}
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="job-log-empty">暂无任务日志</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchLogs"/>
      </div>
    </section>
  </div>
</template>

<style scoped>
.job-log-mask {
  position: fixed;
  inset: 0;
  z-index: 70;
  display: grid;
  place-items: center;
  padding: 24px;
  overflow: hidden;
  background: rgba(15, 23, 42, 0.36);
}

.job-log-dialog {
  width: min(1180px, 100%);
  height: min(760px, calc(100vh - 48px));
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 22px;
  overflow: hidden;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.22);
}

.job-log-header {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.job-log-header p,
.job-log-header h3 {
  margin: 0;
}

.job-log-header p {
  color: #16a34a;
  font-size: 12px;
  font-weight: 800;
}

.job-log-header h3 {
  margin-top: 4px;
  color: #0f172a;
  font-size: 20px;
}

.job-log-content {
  min-height: 0;
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 14px;
  overflow: auto;
}

.job-log-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 10px;
}

.job-log-field {
  min-width: 150px;
  max-width: 180px;
  display: grid;
  flex: 0 1 180px;
  gap: 6px;
}

.job-log-field span {
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.job-log-field input,
.job-log-field select {
  width: 100%;
  height: var(--system-control-height);
  border: 1px solid rgba(148, 163, 184, 0.4);
  border-radius: 8px;
  padding: 0 10px;
  font-family: inherit;
  font-size: 13px;
}

.job-log-actions {
  min-width: 180px;
  display: flex;
  flex: 1 1 180px;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto;
}

.job-log-btn,
.job-log-close,
.job-log-link {
  border: 0;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 700;
}

.job-log-btn {
  background: #16a34a;
  color: #fff;
}

.job-log-close {
  background: #e2e8f0;
  color: #0f172a;
}

.job-log-error {
  margin: 0;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
}

.job-log-table-wrap {
  width: 100%;
  overflow: visible;
}

.job-log-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.job-log-table th,
.job-log-table td {
  padding: 10px 8px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  font-size: 12px;
  text-align: left;
  overflow-wrap: anywhere;
}

.job-log-table th:last-child,
.job-log-table td:last-child {
  width: 88px;
}

.job-log-status {
  display: inline-flex;
  padding: 4px 7px;
  border-radius: 6px;
  font-weight: 700;
}

.job-log-status.is-success {
  background: #dcfce7;
  color: #166534;
}

.job-log-status.is-failed {
  background: #fee2e2;
  color: #991b1b;
}

.job-log-row-actions {
  display: flex;
  flex-wrap: nowrap;
}

.job-log-link {
  padding: 0;
  background: transparent;
  color: #0f766e;
}

.job-log-danger {
  color: #dc2626 !important;
}

.job-log-empty {
  padding: 36px 0;
  color: #64748b;
  text-align: center;
}

@media (max-width: 720px) {
  .job-log-mask {
    padding: 12px;
  }

  .job-log-dialog {
    height: calc(100vh - 24px);
    padding: 16px;
  }

  .job-log-field {
    max-width: none;
    flex-basis: 100%;
  }
}
</style>
