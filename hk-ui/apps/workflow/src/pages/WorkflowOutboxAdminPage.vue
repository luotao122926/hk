<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref, shallowRef} from 'vue'
import {formatDisplayTime, listWorkflowOutbox, retryWorkflowOutbox, showError, type WorkflowOutboxEvent} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../composables/useWorkflowEnumOptions'

const {options: statusOptions, getLabel: getStatusLabel} = useWorkflowEnumOptions('WorkflowOutboxStatus')

const rows = ref<WorkflowOutboxEvent[]>([])
const status = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = shallowRef(false)
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'eventType', label: '事件类型'},
  {code: 'seq', label: '事件序号'}, {code: 'eventVersion', label: '事件版本'},
  {code: 'targetService', label: '目标服务'}, {code: 'status', label: '投递状态'},
  {code: 'retryCount', label: '重试次数'}, {code: 'lastError', label: '最近错误'},
  {code: 'deliveredAt', label: '投递完成时间'}
])

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowOutbox({status: status.value, pageNum: pageNum.value, pageSize: pageSize.value})
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    loading.value = false
    await showError(cause instanceof Error ? cause.message : '事件加载失败')
  } finally {
    loading.value = false
  }
}

async function retry(row: WorkflowOutboxEvent) {
  try {
    await retryWorkflowOutbox(row.id);
    await load()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '事件重投失败')
  }
}

onMounted(load)
</script>

<template>
  <section class="workflow-page system-standard-page">
    <header class="workflow-page-header">
      <div><h1>事件投递</h1>
        <p>查看回调投递顺序、重试状态和死信原因。</p></div>
    </header>
    <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
      <label class="workflow-filter-field"><span>投递状态</span>
        <SystemSelectField v-model="status" :options="statusOptions" placeholder="全部状态"
                           @change="pageNum = 1; load()"/>
      </label>
      <div class="workflow-standard-actions">
        <SystemButton variant="query" @click="pageNum = 1; load()">查询</SystemButton>
        <SystemButton variant="ghost" @click="status = ''; pageNum = 1; load()">重置</SystemButton>
      </div>
    </div>
    <div v-system-list-loading="loading" class="workflow-panel workflow-standard-results system-standard-results-panel">
      <div class="workflow-table-wrap">
        <table v-if="pageAccess?.loaded" class="workflow-table">
          <thead>
          <tr>
            <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{
                column.label
              }}
            </th>
            <SystemAuditTableColumns mode="header"/>
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <template v-for="column in visibleColumns" :key="column.code">
              <td v-if="column.code === 'eventType'">{{ row.eventType }}</td>
              <td v-else-if="column.code === 'seq'">{{ row.seq }}</td>
              <td v-else-if="column.code === 'eventVersion'">{{ row.eventVersion }}</td>
              <td v-else-if="column.code === 'targetService'">{{ row.targetService }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge">{{
                  getStatusLabel(row.status)
                }}</span></td>
              <td v-else-if="column.code === 'retryCount'">{{ row.retryCount }}</td>
              <td v-else-if="column.code === 'lastError'">{{ row.lastError || '-' }}</td>
              <td v-else-if="column.code === 'deliveredAt'">{{ formatDisplayTime(row.deliveredAt) || '-' }}</td>
            </template>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="workflow-table-actions">
              <SystemButton v-if="row.status !== 'COMPLETED'" variant="danger" @click="retry(row)">重投</SystemButton>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="rows.length === 0" class="workflow-empty">暂无事件记录</div>
      </div>
      <SystemPagination v-model:page-num="pageNum" v-model:page-size="pageSize" :total="total" @change="load"/>
    </div>
  </section>
</template>
