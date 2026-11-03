<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {formatDisplayTime, type WorkflowTaskListItem} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../../system/src/components/SystemPagination.vue'
import {useWorkflowTableColumns} from '../../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../../composables/useWorkflowEnumOptions'
import {useWorkflowBusinessTypeOptions} from '../../composables/useWorkflowBusinessTypeOptions'

const {getLabel: getStatusLabel} = useWorkflowEnumOptions('WorkflowApplicationStatusEnum')
const {getLabel: getBusinessTypeLabel} = useWorkflowBusinessTypeOptions()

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
  changeTab: [tab: 'todo' | 'done']
  'update:page-num': [value: number]
  'update:page-size': [value: number]
  'page-change': []
}>()

const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'nodeCode', label: '节点编码'}, {code: 'taskName', label: '当前节点'},
  {code: 'businessType', label: '业务类型'},
  {code: 'title', label: '申请标题'}, {code: 'applicantName', label: '申请人'},
  {code: 'status', label: '流程状态'}, {code: 'assignee', label: '办理人'},
  {code: 'startedAt', label: '开始时间'}, {code: 'completedAt', label: '完成时间'}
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
  <div v-system-list-loading="loading" class="workflow-panel workflow-standard-results system-standard-results-panel">
    <div aria-label="任务类型" class="workflow-tabs workflow-task-tabs" role="tablist">
      <button :aria-selected="mode === 'todo'" :class="{active: mode === 'todo'}" role="tab" type="button"
              @click="emit('changeTab', 'todo')">待办
      </button>
      <button :aria-selected="mode === 'done'" :class="{active: mode === 'done'}" role="tab" type="button"
              @click="emit('changeTab', 'done')">已办
      </button>
    </div>
    <div class="workflow-table-wrap">
      <table v-if="pageAccess?.loaded" class="workflow-table">
        <thead>
        <tr>
          <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{
              column.label
            }}
          </th>
          <th class="system-table-operation-column">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in props.taskRows" :key="row.taskId">
          <template v-for="column in visibleColumns" :key="column.code">
            <td v-if="column.code === 'nodeCode'">{{ row.nodeCode }}</td>
            <td v-else-if="column.code === 'taskName'">{{ row.taskName || row.nodeCode }}</td>
            <td v-else-if="column.code === 'businessType'">{{ getBusinessTypeLabel(row.businessType) }}</td>
            <td v-else-if="column.code === 'title'"><strong>{{ row.title }}</strong></td>
            <td v-else-if="column.code === 'applicantName'">{{ row.applicantName || '-' }}</td>
            <td v-else-if="column.code === 'status'"><span :class="statusClass(row.status)" class="workflow-badge">{{
                getStatusLabel(row.status)
              }}</span></td>
            <td v-else-if="column.code === 'assignee'">{{ row.assigneeName || '-' }}</td>
            <td v-else-if="column.code === 'startedAt'">{{ formatDisplayTime(row.startedAt) || '-' }}</td>
            <td v-else-if="column.code === 'completedAt'">{{ formatDisplayTime(row.completedAt) || '-' }}</td>
          </template>
          <td class="workflow-table-actions">
            <SystemButton variant="ghost" @click="$router.push(`/workflow/applications/${row.applicationId}`)">详情
            </SystemButton>
            <SystemButton v-if="mode === 'todo'" data-button-access-managed variant="primary"
                          @click="emit('openAction', row)">办理
            </SystemButton>
          </td>
        </tr>
        </tbody>
      </table>
      <div v-if="!loading && taskRows.length === 0" class="workflow-empty">
        当前没有{{ mode === 'todo' ? '待办' : '已办' }}记录
      </div>
    </div>
    <SystemPagination :page-num="pageNum" :page-size="pageSize" :total="total"
                      @change="emit('page-change')"
                      @update:page-num="emit('update:page-num', $event)"
                      @update:page-size="emit('update:page-size', $event)"/>
  </div>
</template>

<style scoped>
.workflow-task-tabs {
  flex: 0 0 auto;
  margin-bottom: 10px;
}
</style>
