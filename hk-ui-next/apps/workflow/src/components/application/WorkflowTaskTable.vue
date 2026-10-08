<script setup lang="ts">
import {formatDisplayTime, type WorkflowTaskListItem} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../../system/src/components/SystemPagination.vue'
import {useWorkflowTableColumns} from '../../composables/useWorkflowTableColumns'

const props = defineProps<{
  mode: 'todo' | 'done'
  taskRows: WorkflowTaskListItem[]
  loading: boolean
  pageNum: number
  pageSize: number
  total: number
}>()

const emit = defineEmits<{
  openAction: [row: WorkflowTaskListItem]
  'update:page-num': [value: number]
  'update:page-size': [value: number]
  'page-change': []
}>()

const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'taskId', label: '任务标识'}, {code: 'applicationId', label: '申请标识'},
  {code: 'nodeCode', label: '节点编码'}, {code: 'taskName', label: '当前节点'},
  {code: 'businessType', label: '业务类型'}, {code: 'businessId', label: '业务标识'},
  {code: 'title', label: '申请标题'}, {code: 'applicantName', label: '申请人'},
  {code: 'status', label: '流程状态'}, {code: 'assignee', label: '办理人'},
  {code: 'startedAt', label: '开始时间'}, {code: 'completedAt', label: '完成时间'},
  {code: 'applicationVersion', label: '申请版本'}
])

function statusClass(status: string) {
  return {
    'workflow-badge--active': status === 'APPROVING',
    'workflow-badge--returned': status === 'RETURNED',
    'workflow-badge--approved': status === 'APPROVED',
    'workflow-badge--rejected': status === 'REJECTED'
  }
}
</script>

<template>
  <div class="workflow-panel workflow-standard-results system-standard-results-panel">
    <div class="workflow-table-wrap">
      <table v-if="pageAccess?.loaded" class="workflow-table">
        <thead>
          <tr>
            <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{ column.label }}</th>
            <th class="system-table-operation-column">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in props.taskRows" :key="row.taskId">
            <template v-for="column in visibleColumns" :key="column.code">
              <td v-if="column.code === 'taskId'">{{ row.taskId }}</td><td v-else-if="column.code === 'applicationId'">{{ row.applicationId }}</td>
              <td v-else-if="column.code === 'nodeCode'">{{ row.nodeCode }}</td><td v-else-if="column.code === 'taskName'">{{ row.taskName || row.nodeCode }}</td>
              <td v-else-if="column.code === 'businessType'">{{ row.businessType }}</td><td v-else-if="column.code === 'businessId'">{{ row.businessId }}</td>
              <td v-else-if="column.code === 'title'"><strong>{{ row.title }}</strong></td><td v-else-if="column.code === 'applicantName'">{{ row.applicantName || '-' }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge" :class="statusClass(row.status)">{{ row.status }}</span></td>
              <td v-else-if="column.code === 'assignee'">{{ row.assignee || '-' }}</td><td v-else-if="column.code === 'startedAt'">{{ formatDisplayTime(row.startedAt) || '-' }}</td>
              <td v-else-if="column.code === 'completedAt'">{{ formatDisplayTime(row.completedAt) || '-' }}</td><td v-else-if="column.code === 'applicationVersion'">{{ row.applicationVersion }}</td>
            </template>
            <td class="workflow-table-actions">
              <SystemButton variant="ghost" @click="$router.push(`/workflow/applications/${row.applicationId}`)">详情</SystemButton>
              <SystemButton v-if="mode === 'todo'" variant="primary" @click="emit('openAction', row)">办理</SystemButton>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="!loading && taskRows.length === 0" class="workflow-empty">
        当前没有{{ mode === 'todo' ? '待办' : '已办' }}记录
      </div>
    </div>
    <SystemPagination :page-num="pageNum" :page-size="pageSize" :total="total"
                      @update:page-num="emit('update:page-num', $event)"
                      @update:page-size="emit('update:page-size', $event)"
                      @change="emit('page-change')" />
  </div>
</template>
