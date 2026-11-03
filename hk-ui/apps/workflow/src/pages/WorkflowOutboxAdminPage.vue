<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, listWorkflowOutbox, retryWorkflowOutbox, showError, type WorkflowOutboxEvent} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import {SystemRowActions} from '@hk/ui'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../composables/useWorkflowEnumOptions'

const {getLabel: getStatusLabel} = useWorkflowEnumOptions('WorkflowOutboxStatus')
const {getLabel: getEventLabel} = useWorkflowEnumOptions('WorkflowEventType')

const rows = ref<WorkflowOutboxEvent[]>([])
const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
const total = ref(0)
const loading = shallowRef(false)
const retrying = shallowRef<number | null>(null)
const {visibleColumns} = useWorkflowTableColumns([
  {code: 'eventType', label: '事件类型'},
  {code: 'seq', label: '事件序号'},
  {code: 'targetService', label: '目标服务'}, {code: 'status', label: '投递状态'},
  {code: 'retryCount', label: '重试次数'},
  {code: 'deliveredAt', label: '投递完成时间'}
])

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowOutbox(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } finally {
    loading.value = false
  }
}

async function retry(row: WorkflowOutboxEvent) {
  if (retrying.value !== null || row.status === 'COMPLETED') {
    return
  }
  retrying.value = row.id
  try {
    await retryWorkflowOutbox(row.id);
    await load()
  } finally {
    retrying.value = null
  }
}

function run(action: () => Promise<void>) {
  void action().catch(() => undefined)
}

async function search() {
  query.pageNum = 1
  await load()
}

async function reset() {
  const pageSize = query.pageSize
  Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
  Object.assign(query, {pageNum: 1, pageSize})
  await load()
}

onMounted(() => run(load))
</script>

<template>
  <section class="workflow-page system-standard-page">
    <div class="hk-panel system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :query="query" :loading="loading"
                             @search="run(search)" @reset="run(reset)"/>
    </div>
    <div v-system-list-loading="loading" class="hk-panel system-standard-results-panel">
      <div class="workflow-table-wrap system-table-layout-wrap">
        <table>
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
              <td v-if="column.code === 'eventType'">{{ getEventLabel(row.eventType) }}</td>
              <td v-else-if="column.code === 'seq'">{{ row.seq }}</td>
              <td v-else-if="column.code === 'targetService'">{{ row.targetService }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge">{{
                  getStatusLabel(row.status)
                }}</span></td>
              <td v-else-if="column.code === 'retryCount'">{{ row.retryCount }}</td>
              <td v-else-if="column.code === 'deliveredAt'">{{ formatDisplayTime(row.deliveredAt) || '-' }}</td>
            </template>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="重投" variant="ghost" :disabled="row.status === 'COMPLETED' || retrying !== null"
                              @click="run(() => retry(row))">{{ retrying === row.id ? '重投中...' : '重投' }}</SystemButton>
                <SystemButton v-if="row.lastError" data-button-access-ignore="true" variant="ghost"
                              @click="showError(row.lastError)">错误详情</SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="rows.length === 0" class="workflow-empty">暂无事件记录</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="run(load)"/>
    </div>
  </section>
</template>
