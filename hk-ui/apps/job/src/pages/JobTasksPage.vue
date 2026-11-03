<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {computed, onMounted, reactive, ref, shallowRef} from 'vue'
import {
  formatDisplayTime,
  type JobInfoRow,
  type JobListQuery,
  listJobs,
  operateJob,
  saveJob,
  showNotice,
  triggerJob
} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import {useSystemColumnOptions} from '../../../system/src/composables/useSystemColumnOptions'
import JobScheduleConfigField from '../components/JobScheduleConfigField.vue'

const rows = ref<JobInfoRow[]>([])
const total = shallowRef(0)
const loading = shallowRef(false)
const saving = shallowRef(false)
const formOpen = shallowRef(false)
const listError = shallowRef('')
const formError = shallowRef('')
const formTitle = shallowRef('新增任务')
const query = reactive<JobListQuery>({pageNum: 1, pageSize: 10})
const form = reactive<JobInfoRow>(createEmptyForm())
const hasRows = computed(() => rows.value.length > 0)
const executorId = computed<number | null>(() => Number(form.jobGroup) > 0 ? Number(form.jobGroup) : null)
const columnOptionConfig = {enumServicePrefix: runtimeEnv.prefixes.job, scopes: {form}}
const executorOptions = useSystemColumnOptions('jobGroup', columnOptionConfig)
const scheduleTypeOptions = useSystemColumnOptions('scheduleType', columnOptionConfig)
const routeStrategyOptions = useSystemColumnOptions('executorRouteStrategy', columnOptionConfig)
const blockStrategyOptions = useSystemColumnOptions('executorBlockStrategy', columnOptionConfig)

function createEmptyForm(): JobInfoRow {
  return {
    jobGroup: 0,
    name: '',
    author: '',
    scheduleType: 'CRON',
    scheduleConf: '0 * * * * ?',
    misfireStrategy: 'DO_NOTHING',
    executorRouteStrategy: 'FIRST',
    executorHandler: '',
    executorParam: '',
    executorBlockStrategy: 'SERIAL_EXECUTION',
    executorTimeout: 0,
    executorFailRetryCount: 0,
    glueType: 'BEAN',
    childJobId: '',
    triggerStatus: 0,
    remark: ''
  }
}

function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback
}

function groupName(groupId: number) {
  return executorOptions.options.value.find(option => Number(option.value) === groupId)?.label || groupId
}

async function load() {
  loading.value = true
  listError.value = ''
  try {
    const response = await listJobs(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    listError.value = errorMessage(error, '获取定时任务失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch(body: Record<string, unknown>) {
  Object.keys(query).forEach((key) => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  Object.assign(query, body)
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

function openCreateForm() {
  Object.assign(form, createEmptyForm())
  formTitle.value = '新增任务'
  formError.value = ''
  formOpen.value = true
}

function openEditForm(row: JobInfoRow) {
  Object.assign(form, createEmptyForm(), row)
  formTitle.value = '编辑任务'
  formError.value = ''
  formOpen.value = true
}

function closeForm() {
  if (saving.value) {
    return
  }
  formOpen.value = false
  formError.value = ''
}

function handleExecutorChange(value: string | number | Array<string | number> | null) {
  const normalized = Number(value)
  form.jobGroup = Number.isInteger(normalized) && normalized > 0 ? normalized : 0
}

function handleScheduleTypeChange(value: string | number | Array<string | number> | null) {
  const scheduleType = String(value || '')
  if (!scheduleType || scheduleType === form.scheduleType) {
    return
  }
  form.scheduleType = scheduleType
  form.scheduleConf = scheduleType === 'CRON' ? '0 * * * * ?' : scheduleType === 'FIX_RATE' ? '60' : ''
}

async function submitForm() {
  formError.value = ''
  const jobGroup = Number(form.jobGroup)
  if (!Number.isInteger(jobGroup) || jobGroup <= 0) {
    formError.value = '请选择执行器'
    return
  }
  if (!form.name.trim() || !form.author.trim() || !form.executorHandler.trim()) {
    formError.value = '请填写任务名称、负责人和 JobHandler'
    return
  }
  if (form.scheduleType === 'CRON' && !form.scheduleConf.trim()) {
    formError.value = '请输入 Cron 表达式'
    return
  }
  if (form.scheduleType === 'FIX_RATE'
      && (!Number.isInteger(Number(form.scheduleConf)) || Number(form.scheduleConf) < 1)) {
    formError.value = '固定频率必须为大于 0 的整数秒数'
    return
  }
  if (form.scheduleType === 'NONE') {
    form.scheduleConf = ''
  }
  form.jobGroup = jobGroup
  saving.value = true
  try {
    await saveJob({...form})
    formOpen.value = false
    await load()
  } catch (error) {
    formError.value = errorMessage(error, '保存定时任务失败')
  } finally {
    saving.value = false
  }
}

async function changeStatus(action: 'start' | 'stop' | 'delete', row: JobInfoRow) {
  const label = action === 'delete' ? '删除' : action === 'start' ? '启动' : '停止'
  if (!await showNotice(`确认${label}任务“${row.name}”吗？`)) {
    return
  }
  try {
    await operateJob(action, row.id || 0)
    await load()
  } catch (error) {
    listError.value = errorMessage(error, `${label}任务失败`)
  }
}

async function executeTask(row: JobInfoRow) {
  try {
    await triggerJob(row.id || 0)
    await showNotice('任务已提交执行')
    await load()
  } catch (error) {
    listError.value = errorMessage(error, '执行任务失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="task-page system-standard-page">
    <section class="hk-panel system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.job" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="hk-panel system-standard-results-panel">
      <div class="task-table-wrap system-table-layout-wrap">
        <table class="task-table system-table--managed">
          <thead>
          <tr>
            <th data-column-code="name">任务名称</th>
            <th data-column-code="jobGroup">执行器</th>
            <th data-column-code="executorHandler">JobHandler</th>
            <th data-column-code="scheduleConf">调度配置</th>
            <th data-column-code="triggerStatus">运行状态</th>
            <th data-column-code="triggerNextTime">下次执行时间</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.name }}</td>
            <td>{{ groupName(row.jobGroup) }}</td>
            <td>{{ row.executorHandler }}</td>
            <td>{{ row.scheduleType }} / {{ row.scheduleConf }}</td>
            <td><span :class="row.triggerStatus === 1 ? 'is-active' : 'is-inactive'"
                      class="task-status">{{ row.triggerStatus === 1 ? '运行中' : '已停止' }}</span></td>
            <td>{{ formatDisplayTime(row.triggerNextTime) }}</td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td>
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row)">编辑</SystemButton>
                <SystemButton data-button-name="删除" variant="danger" @click="changeStatus('delete', row)">删除
                </SystemButton>
                <SystemMoreActions>
                  <SystemButton data-button-name="执行" variant="ghost" @click="executeTask(row)">执行</SystemButton>
                  <SystemButton v-if="row.triggerStatus === 1" data-button-name="停止" variant="ghost"
                                @click="changeStatus('stop', row)">停止
                  </SystemButton>
                  <SystemButton v-else data-button-name="启动" variant="ghost" @click="changeStatus('start', row)">
                    启动
                  </SystemButton>
                </SystemMoreActions>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
      <div v-if="loading" class="task-empty">正在加载定时任务...</div>
      <div v-if="!loading && !hasRows" class="task-empty">暂无定时任务数据</div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="load"/>
    </section>

    <SystemDialog :loading="saving" :open="formOpen" :title="formTitle" eyebrow="JOB TASK" width="min(860px, 100%)"
                  @close="closeForm" @submit="submitForm">
      <p v-if="formError" class="system-dialog-error">{{ formError }}</p>
      <div class="system-dialog-grid">
        <label class="system-dialog-field" data-column-code="jobGroup"><span>执行器</span>
          <SystemPagedSelectField :clearable="false" :disabled="executorOptions.loading.value"
                                  :has-more="executorOptions.hasMore.value"
                                  :loading-more="executorOptions.loadingMore.value"
                                  :model-value="executorId"
                                  :options="executorOptions.options.value" placeholder="请选择执行器"
                                  @change="handleExecutorChange" @load-more="executorOptions.loadMore"/>
        </label>
        <label class="system-dialog-field" data-column-code="name"><span>任务名称</span><input v-model.trim="form.name"
                                                                                               maxlength="50"/></label>
        <label class="system-dialog-field" data-column-code="author"><span>负责人</span><input
            v-model.trim="form.author" maxlength="50"/></label>
        <label class="system-dialog-field" data-column-code="executorHandler"><span>JobHandler</span><input
            v-model.trim="form.executorHandler" maxlength="100"/></label>
        <label class="system-dialog-field" data-column-code="scheduleType"><span>调度类型</span>
          <SystemSelectField :clearable="false" :disabled="scheduleTypeOptions.loading.value"
                             :model-value="form.scheduleType" :options="scheduleTypeOptions.options.value"
                             @change="handleScheduleTypeChange"/>
        </label>
        <label class="system-dialog-field" data-column-code="scheduleConf"><span>调度配置</span>
          <JobScheduleConfigField v-model="form.scheduleConf" :schedule-type="form.scheduleType"/>
        </label>
        <label class="system-dialog-field" data-column-code="executorRouteStrategy"><span>路由策略</span>
          <SystemSelectField v-model="form.executorRouteStrategy" :clearable="false"
                             :disabled="routeStrategyOptions.loading.value"
                             :options="routeStrategyOptions.options.value"/>
        </label>
        <label class="system-dialog-field" data-column-code="executorBlockStrategy"><span>阻塞策略</span>
          <SystemSelectField v-model="form.executorBlockStrategy" :clearable="false"
                             :disabled="blockStrategyOptions.loading.value"
                             :options="blockStrategyOptions.options.value"/>
        </label>
        <label class="system-dialog-field system-dialog-field--full"
               data-column-code="executorParam"><span>执行参数</span><textarea v-model="form.executorParam"
                                                                               maxlength="2048" rows="3"/></label>
        <label class="system-dialog-field system-dialog-field--full"
               data-column-code="remark"><span>备注</span><textarea v-model.trim="form.remark"
                                                                      maxlength="500" rows="3"/></label>
        <label class="system-dialog-field" data-column-code="executorTimeout"><span>超时（秒）</span><input
            v-model.number="form.executorTimeout" min="0" type="number"/></label>
        <label class="system-dialog-field" data-column-code="executorFailRetryCount"><span>失败重试</span><input
            v-model.number="form.executorFailRetryCount" min="0" type="number"/></label>
      </div>
    </SystemDialog>
  </div>
</template>

<style scoped>
.task-error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c
}

.task-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center
}

.task-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700
}

.task-status.is-active {
  background: #dcfce7;
  color: #166534
}

.task-status.is-inactive {
  background: #f1f5f9;
  color: #64748b
}
</style>
