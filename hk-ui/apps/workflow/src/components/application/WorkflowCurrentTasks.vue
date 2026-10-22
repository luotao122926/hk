<script lang="ts" setup>
import type {WorkflowApplicationDetail} from '@hk/core'
import {SystemButton} from '@hk/ui'

defineProps<{
  tasks: WorkflowApplicationDetail['currentTasks']
  actionableTaskId?: string
  opening?: boolean
}>()

defineEmits<{ handle: [taskId: string] }>()
</script>

<template>
  <section class="workflow-panel workflow-detail-panel">
    <div class="workflow-panel__header">
      <h2>当前任务</h2>
      <span v-if="tasks.length" class="workflow-detail-count">{{ tasks.length }} 项</span>
    </div>
    <div v-if="tasks.length" class="workflow-current-tasks">
      <article v-for="task in tasks" :key="task.taskId" class="workflow-current-task">
        <span aria-hidden="true" class="workflow-current-task__marker"></span>
        <div class="workflow-current-task__content">
          <strong>{{ task.nodeCode || '待处理节点' }}</strong>
          <span>{{ task.assigneeName || (task.assignee ? '未知用户' : '候选人任务') }}</span>
        </div>
        <SystemButton v-if="task.taskId === actionableTaskId" :disabled="opening" data-button-access-managed
                      variant="primary"
                      @click="$emit('handle', task.taskId)">办理
        </SystemButton>
      </article>
    </div>
    <div v-else class="workflow-detail-empty">流程当前无活动任务</div>
  </section>
</template>

<style scoped>
.workflow-detail-panel {
  border-color: rgba(148, 163, 184, .2);
}

.workflow-detail-panel > .workflow-panel__header {
  min-height: 44px;
  padding: 10px 14px;
}

.workflow-detail-panel > .workflow-panel__header h2 {
  font-size: 14px;
}

.workflow-detail-count {
  color: #5c6b73;
  font-size: 12px;
}

.workflow-current-tasks {
  display: grid;
  gap: 0;
  padding: 2px 14px;
}

.workflow-current-task {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 46px;
}

.workflow-current-task + .workflow-current-task {
  border-top: 1px solid #edf1f3;
}

.workflow-current-task__marker {
  width: 8px;
  height: 8px;
  flex: 0 0 8px;
  border-radius: 50%;
  background: #168a7a;
  box-shadow: 0 0 0 3px #e7f4f1;
}

.workflow-current-task__content {
  min-width: 0;
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 4px 12px;
  font-size: 13px;
}

.workflow-current-task__content {
  flex: 1;
}

.workflow-current-task__content strong {
  color: #2b414d;
  font-weight: 650;
}

.workflow-current-task__content span {
  color: #586a73;
}

.workflow-detail-empty {
  padding: 16px 14px;
  color: #52636c;
  font-size: 13px;
}
</style>
