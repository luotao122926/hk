<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {computed, onMounted, reactive, ref, shallowRef} from 'vue'
import {formatDisplayTime, type JobLogQuery, type JobLogRow, killJobLog, listJobLogs, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import JobLogDetailDialog from '../components/JobLogDetailDialog.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'

const rows = ref<JobLogRow[]>([])
const total = shallowRef(0)
const loading = shallowRef(false)
const error = shallowRef('')
const detailOpen = shallowRef(false)
const selectedLog = shallowRef<JobLogRow | null>(null)
const query = reactive<JobLogQuery>({pageNum: 1, pageSize: 10})
const hasRows = computed(() => rows.value.length > 0)

function errorMessage(value: unknown, fallback: string) {
  return value instanceof Error ? value.message : fallback
}

function resultLabel(code: number, pendingText: string) {
  if (code === 200) {
    return '成功'
  }
  return code > 0 ? '失败' : pendingText
}

function resultClass(code: number) {
  if (code === 200) {
    return 'is-success'
  }
  return code > 0 ? 'is-failed' : 'is-pending'
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const response = await listJobLogs(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (loadError) {
    error.value = errorMessage(loadError, '获取运行日志失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch(body: Record<string, unknown>) {
  const start = String(body.filterTimeStart || '').trim()
  const end = String(body.filterTimeEnd || '').trim()
  Object.keys(query).forEach((key) => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  Object.assign(query, body)
  query.filterTime = start && end ? `${start} 00:00:00 - ${end} 23:59:59` : ''
  delete query.filterTimeStart
  delete query.filterTimeEnd
  query.pageNum = 1
  await load()
}

async function handleReset() {
  Object.keys(query).forEach((key) => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  query.pageNum = 1
  await load()
}

async function kill(row: JobLogRow) {
  if (!await showNotice('确认终止该运行日志吗？')) {
    return
  }
  try {
    await killJobLog(row.id)
    await load()
  } catch (killError) {
    error.value = errorMessage(killError, '终止任务失败')
  }
}

function openDetail(row: JobLogRow) {
  selectedLog.value = row
  detailOpen.value = true
}

function closeDetail() {
  detailOpen.value = false
  selectedLog.value = null
}

onMounted(load)
</script>

<template>
  <div class="job-log-page system-standard-page">
    <section class="hk-panel system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.job" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch"/>
    </section>

    <section v-system-list-loading="loading" class="hk-panel system-standard-results-panel">
      <div class="job-log-table-wrap system-table-layout-wrap">
        <table class="job-log-table system-table--managed">
          <thead>
          <tr>
            <th data-column-code="jobGroup">执行器</th>
            <th data-column-code="triggerTime">触发时间</th>
            <th data-column-code="triggerCode">触发结果</th>
            <th data-column-code="handleTime">处理时间</th>
            <th data-column-code="handleCode">处理结果</th>
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.jobGroup }}</td>
            <td>{{ formatDisplayTime(row.triggerTime) }}</td>
            <td><span :class="resultClass(row.triggerCode)"
                      class="job-log-status">{{ resultLabel(row.triggerCode, '未执行') }}</span></td>
            <td>{{ formatDisplayTime(row.handleTime) }}</td>
            <td><span :class="resultClass(row.handleCode)"
                      class="job-log-status">{{ resultLabel(row.handleCode, '处理中') }}</span></td>
            <td>
              <SystemRowActions>
                <SystemButton data-button-name="详情" variant="ghost" @click="openDetail(row)">详情</SystemButton>
                <SystemButton v-if="row.handleCode === 0" data-button-name="终止" variant="danger" @click="kill(row)">
                  终止
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
      <div v-if="loading" class="job-log-empty">正在加载运行日志...</div>
      <div v-if="!loading && !hasRows" class="job-log-empty">暂无运行日志数据</div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="load"/>
    </section>
    <JobLogDetailDialog :log="selectedLog" :open="detailOpen" @close="closeDetail"/>
  </div>
</template>

<style scoped>
.job-log-error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c
}

.job-log-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center
}

.job-log-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700
}

.job-log-status.is-success {
  background: #dcfce7;
  color: #166534
}

.job-log-status.is-failed {
  background: #fee2e2;
  color: #991b1b
}

.job-log-status.is-pending {
  background: #f1f5f9;
  color: #64748b
}
</style>
