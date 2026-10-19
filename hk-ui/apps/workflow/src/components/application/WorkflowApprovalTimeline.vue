<script lang="ts" setup>
import {computed} from 'vue'
import {formatDisplayTime, type WorkflowApplicationDetail} from '@hk/core'
import {SystemButton} from '@hk/ui'

const props = withDefaults(defineProps<{
  timeline: WorkflowApplicationDetail['timeline']
  tasks?: WorkflowApplicationDetail['currentTasks']
  actionableTaskId?: string
  opening?: boolean
}>(), {tasks: () => []})
defineEmits<{ handle: [taskId: string] }>()
const chronologicalTimeline = computed(() => [...props.timeline].sort((left, right) =>
    left.occurredAt.localeCompare(right.occurredAt)))

function actionLabel(action: string) {
  const labels: Record<string, string> = {
    SUBMIT: '提交申请',
    APPROVE: '审批通过',
    REJECT: '审批拒绝',
    REJECT_END: '拒绝并结束',
    RETURN: '退回修改',
    CANCEL: '撤回申请',
    DELEGATE: '转交处理',
    TRANSFER: '已转审',
    RESOLVE_DELEGATION: '委派完成',
    RETURN_TO_STARTER: '退回发起人',
    RETURN_TO_NODE: '退回指定节点',
    REJECT_RETURN: '拒绝并退回',
    ADD_SIGN: '加签'
  }
  return labels[action] || action
}
</script>

<template>
  <section aria-label="审批流程" class="workflow-approval-section">
    <h2 class="workflow-approval-section__title">审批流程</h2>
    <ol v-if="timeline.length || tasks.length" class="workflow-approval-timeline">
      <li v-for="(item, index) in chronologicalTimeline" :key="`${item.taskId || item.action}-${index}`"
          class="workflow-approval-event">
        <span aria-hidden="true"
              class="workflow-approval-event__marker workflow-approval-event__marker--completed"></span>
        <div class="workflow-approval-event__body">
          <div class="workflow-approval-event__heading">
            <strong>{{ item.action === 'SUBMIT' ? '发起人' : '审批人' }} · {{ actionLabel(item.action) }}</strong>
          </div>
          <div class="workflow-approval-event__meta">
            <span class="workflow-approval-event__person">
              <span aria-hidden="true"
                    class="workflow-approval-event__avatar">{{ (item.operatorName || '系统').slice(0, 1) }}</span>
              {{ item.operatorName || '系统' }}
            </span>
            <time>{{ formatDisplayTime(item.occurredAt) || '-' }}</time>
          </div>
          <p v-if="item.comment" class="workflow-approval-event__comment">{{ item.comment }}</p>
        </div>
      </li>
      <li v-for="task in tasks" :key="task.taskId" class="workflow-approval-event workflow-approval-event--pending">
        <span aria-hidden="true" class="workflow-approval-event__marker"></span>
        <div class="workflow-approval-event__body">
          <div class="workflow-approval-event__heading"><strong>审批人 · 待处理</strong></div>
          <div class="workflow-approval-event__meta">
            <span class="workflow-approval-event__person">
              <span aria-hidden="true"
                    class="workflow-approval-event__avatar">{{ (task.assigneeName || '待').slice(0, 1) }}</span>
              {{ task.assigneeName || (task.assignee ? '未知用户' : '候选人任务') }}
            </span>
            <SystemButton v-if="task.taskId === actionableTaskId" :disabled="opening" data-button-access-managed
                          variant="primary" @click="$emit('handle', task.taskId)">办理
            </SystemButton>
          </div>
        </div>
      </li>
    </ol>
    <div v-else class="workflow-detail-empty">暂无审批记录</div>
  </section>
</template>

<style scoped>
.workflow-approval-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--hk-panel-border);
}

.workflow-approval-section__title {
  margin: 0 0 18px;
  color: var(--hk-text);
  font-size: 14px;
  font-weight: 600;
}

.workflow-approval-timeline {
  margin: 0;
  padding: 0;
  list-style: none;
}

.workflow-approval-event {
  position: relative;
  display: grid;
  grid-template-columns: 20px minmax(0, 1fr);
  gap: 12px;
  min-height: 84px;
}

.workflow-approval-event:not(:last-child)::before {
  position: absolute;
  top: 16px;
  bottom: 0;
  left: 8px;
  width: 1px;
  background: var(--hk-panel-border);
  content: '';
}

.workflow-approval-event__marker {
  box-sizing: border-box;
  z-index: 1;
  width: 18px;
  height: 18px;
  margin-top: 1px;
  border: 4px solid var(--hk-panel-solid);
  border-radius: 50%;
  background: var(--hk-text-soft);
}

.workflow-approval-event__marker--completed {
  background: var(--hk-primary);
}

.workflow-approval-event__body {
  min-width: 0;
  padding: 0 0 20px;
}

.workflow-approval-event__heading {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 3px 12px;
}

.workflow-approval-event__heading strong {
  color: var(--hk-text);
  font-size: 13px;
  font-weight: 600;
}

.workflow-approval-event__meta time {
  color: var(--hk-text-soft);
  font-size: 12px;
}

.workflow-approval-event__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px 12px;
  margin-top: 12px;
  color: var(--hk-text);
  font-size: 13px;
}

.workflow-approval-event__person {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  overflow-wrap: anywhere;
}

.workflow-approval-event__avatar {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  flex: 0 0 30px;
  border-radius: 5px;
  color: var(--hk-primary);
  background: var(--hk-primary-soft);
}

.workflow-approval-event__comment {
  margin: 8px 0 0;
  color: var(--hk-text-soft);
  font-size: 13px;
  line-height: 1.6;
  overflow-wrap: anywhere;
}

.workflow-detail-empty {
  padding: 16px 14px;
  color: #52636c;
  font-size: 13px;
}

@media (max-width: 600px) {
  .workflow-approval-event__meta {
    align-items: flex-start;
  }

  .workflow-approval-event__heading {
    display: grid;
  }
}
</style>
