<script setup lang="ts">
import type {WorkflowTaskListItem} from '@hk/core'

const props = defineProps<{
  mode: 'todo' | 'done'
  taskRows: WorkflowTaskListItem[]
  loading: boolean
}>()

const emit = defineEmits<{
  openAction: [row: WorkflowTaskListItem]
}>()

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
  <div class="workflow-panel">
    <div class="workflow-table-wrap">
      <table class="workflow-table">
        <thead>
          <tr>
            <th>申请</th><th>业务类型</th><th>当前节点</th>
            <th>申请人</th><th>流程状态</th><th>时间</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in props.taskRows" :key="row.taskId">
            <td><strong>{{ row.title }}</strong><br><small>{{ row.businessId }}</small></td>
            <td>{{ row.businessType }}</td><td>{{ row.taskName || row.nodeCode }}</td>
            <td>{{ row.applicantName || '-' }}</td>
            <td><span class="workflow-badge" :class="statusClass(row.status)">{{ row.status }}</span></td>
            <td>{{ row.completedAt || row.startedAt }}</td>
            <td class="workflow-table-actions">
              <a class="workflow-btn" :href="`/hk/workflow/applications/${row.applicationId}`">详情</a>
              <button v-if="mode === 'todo'" class="workflow-btn workflow-btn--primary" @click="emit('openAction', row)">办理</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="!loading && taskRows.length === 0" class="workflow-empty">
        当前没有{{ mode === 'todo' ? '待办' : '已办' }}记录
      </div>
    </div>
  </div>
</template>
