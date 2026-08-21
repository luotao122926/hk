<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted, shallowRef} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {exportCsv, type JobRow, showNotice} from '@hk/core'
import SystemJobFormDialog from '../components/SystemJobFormDialog.vue'
import SystemJobLogsDialog from '../components/SystemJobLogsDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemJobs} from '../composables/useSystemJobs'

const service = getService('job')
const logOpen = shallowRef(false)
const logJob = shallowRef<JobRow | null>(null)

const {
  loading, saving, mutatingId, errorMessage, rows, total, formOpen, formTitle, formModel, query, hasRows,
  fetchJobs, openCreateForm, openEditForm, submitForm, removeJob, toggleJob, executeJob, closeForm, resetFilters
} = useSystemJobs()

function misfirePolicyLabel(value: string) {
  return ({'0': '默认', '1': '立即执行', '2': '执行一次', '3': '放弃执行'} as Record<string, string>)[value] || value
}

async function handleSearch() {
  query.pageNum = 1
  await fetchJobs()
}

async function handleReset() {
  resetFilters()
  await fetchJobs()
}

async function handleDelete(row: JobRow) {
  if (row.jobId == null || !await showNotice(`确认删除定时任务“${row.jobName}”吗？`)) return
  try {
    await removeJob(row.jobId)
  } catch (error) {
    console.error(error)
  }
}

async function handleToggle(row: JobRow) {
  const action = row.status === '0' ? '暂停' : '启用'
  if (!await showNotice(`确认${action}定时任务“${row.jobName}”吗？`)) return
  try {
    await toggleJob(row)
  } catch (error) {
    console.error(error)
  }
}

async function handleRun(row: JobRow) {
  if (!await showNotice(`确认立即执行定时任务“${row.jobName}”吗？`)) return
  try {
    await executeJob(row)
  } catch (error) {
    console.error(error)
  }
}

function openLogs(job: JobRow | null = null) {
  logJob.value = job
  logOpen.value = true
}

function handleExport() {
  exportCsv<JobRow>('scheduled-jobs.csv', [
    {label: '任务编号', value: 'jobId'},
    {label: '任务名称', value: 'jobName'},
    {label: '任务分组', value: 'jobGroup'},
    {label: '调用目标', value: 'invokeTarget'},
    {label: 'Cron 表达式', value: 'cronExpression'},
    {label: '执行策略', value: (row) => misfirePolicyLabel(row.misfirePolicy)},
    {label: '并发执行', value: (row) => row.concurrent === '0' ? '允许' : '禁止'},
    {label: '状态', value: (row) => row.status === '0' ? '正常' : '暂停'},
    {label: '备注', value: 'remark'}
  ], rows.value)
}

onMounted(fetchJobs)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 定时任务`"
      description="维护任务调度计划与执行日志。"
  >
    <div class="job-page">
      <section class="hk-panel">
        <div class="job-toolbar">
          <label class="job-field">
            <span>任务名称</span>
            <input v-model="query.jobName" placeholder="请输入任务名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="job-field">
            <span>任务分组</span>
            <input v-model="query.jobGroup" placeholder="请输入任务分组" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="job-field">
            <span>任务状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'正常'},{value:'1',label:'暂停'}]"
                               placeholder="请选择"/>
          </label>
          <div class="job-actions">
            <button :disabled="loading" class="job-btn" data-button-name="查询" type="button" @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </button>
            <button class="job-btn job-btn--create" data-button-name="新增" type="button" @click="openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button data-button-name="重置" type="button" @click="handleReset">重置</button>
              <button :disabled="!rows.length" data-button-name="导出" type="button" @click="handleExport">导出</button>
              <button data-button-name="任务日志" type="button" @click="openLogs()">任务日志</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="job-summary">
          <p class="hk-eyebrow">任务总数</p>
          <h2 class="hk-card-title">{{ total }}</h2>
        </div>
        <p v-if="errorMessage" class="job-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="job-table-wrap">
          <table class="job-table">
            <thead>
            <tr>
              <th>任务编号</th>
              <th>任务名称</th>
              <th>分组</th>
              <th>调用目标</th>
              <th>Cron 表达式</th>
              <th>执行策略</th>
              <th>并发</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.jobId">
              <td>{{ row.jobId }}</td>
              <td>{{ row.jobName }}</td>
              <td>{{ row.jobGroup }}</td>
              <td>{{ row.invokeTarget }}</td>
              <td>{{ row.cronExpression }}</td>
              <td>{{ misfirePolicyLabel(row.misfirePolicy) }}</td>
              <td>{{ row.concurrent === '0' ? '允许' : '禁止' }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-paused'" class="job-status">
                  {{ row.status === '0' ? '正常' : '暂停' }}
                </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="job-row-actions">
                  <button class="job-link" data-button-name="编辑" type="button" @click="openEditForm(row.jobId || '')">
                    编辑
                  </button>
                  <button class="job-link job-link--danger" data-button-name="删除" type="button"
                          @click="handleDelete(row)">删除
                  </button>
                  <SystemMoreActions :label="`${row.jobName}更多操作`">
                    <button :disabled="mutatingId === row.jobId" data-button-name="启用|停用" type="button"
                            @click="handleToggle(row)">
                      {{ row.status === '0' ? '暂停任务' : '启用任务' }}
                    </button>
                    <button :disabled="mutatingId === row.jobId" data-button-name="立即执行" type="button"
                            @click="handleRun(row)">立即执行
                    </button>
                    <button data-button-name="执行日志" type="button" @click="openLogs(row)">执行日志</button>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="job-empty">暂无定时任务</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchJobs"/>
      </section>
    </div>

    <SystemJobFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
    <SystemJobLogsDialog :job="logJob" :open="logOpen" @close="logOpen = false"/>
  </AppShell>
</template>

<style scoped>
.job-page {
  display: grid;
  gap: 20px;
}

.job-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.job-field {
  display: grid;
  gap: 7px;
}

.job-field span {
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.job-field input,
.job-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.36);
  border-radius: 8px;
  background: #fff;
}

.job-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto;
}

.job-btn {
  border: 0;
  background: #16a34a;
  color: #fff;
  cursor: pointer;
  font-weight: 700;
}

.job-btn--create {
  background: #2563eb;
}

.job-btn:disabled,
.job-link:disabled {
  cursor: not-allowed;
  opacity: 0.62;
}

.job-summary {
  margin-bottom: 14px;
}

.job-summary p,
.job-summary h2 {
  margin: 0;
}

.job-summary h2 {
  margin-top: 4px;
}

.job-error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
}

.job-table-wrap {
  width: 100%;
  overflow: visible;
}

.job-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.job-table th,
.job-table td {
  padding: 12px 9px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  font-size: 13px;
  text-align: left;
}

.job-table th {
  color: #475569;
  font-weight: 700;
}

.job-status {
  display: inline-flex;
  padding: 4px 7px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
}

.job-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.job-status.is-paused {
  background: #f1f5f9;
  color: #475569;
}

.job-row-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
}

.job-link {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0f766e;
  cursor: pointer;
  font-weight: 700;
}

.job-link--danger {
  color: #dc2626;
}

.job-empty {
  padding: 36px 0;
  color: #64748b;
  text-align: center;
}
</style>
