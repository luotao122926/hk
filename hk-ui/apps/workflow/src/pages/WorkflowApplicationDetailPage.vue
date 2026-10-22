<script lang="ts" setup>
import {computed, reactive, shallowRef, watch} from 'vue'
import {getWorkflowApplicationDetail, showError, type WorkflowApplicationDetail} from '@hk/core'
import {useRoute} from 'vue-router'
import WorkflowApplicationDataView from '../components/application/WorkflowApplicationDataView.vue'
import WorkflowApplicationSummary from '../components/application/WorkflowApplicationSummary.vue'
import WorkflowApprovalTimeline from '../components/application/WorkflowApprovalTimeline.vue'
import WorkflowApprovalPath from '../components/application/WorkflowApprovalPath.vue'
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue'
import {isSupportedWorkflowTaskAction, useWorkflowTaskAction} from '../composables/useWorkflowTaskAction'

const route = useRoute()
const detail = shallowRef<WorkflowApplicationDetail>()
const loading = shallowRef(true)
const loadFailed = shallowRef(false)
let loadSequence = 0
const taskAction = reactive(useWorkflowTaskAction(async () => {
  await load(String(route.params.applicationId || ''))
}))
const actionableTaskId = computed(() =>
    detail.value?.availableActions.some(isSupportedWorkflowTaskAction)
        ? detail.value.actionableTaskId : undefined)

async function load(applicationId: string) {
  const sequence = ++loadSequence
  if (!applicationId) {
    detail.value = undefined
    loadFailed.value = false
    loading.value = false
    return
  }

  detail.value = undefined
  loadFailed.value = false
  loading.value = true
  try {
    const response = await getWorkflowApplicationDetail(applicationId)
    if (sequence === loadSequence) {
      detail.value = response.data
    }
  } catch (cause) {
    if (sequence !== loadSequence) {
      return
    }
    loadFailed.value = true
    await showError(cause instanceof Error ? cause.message : '申请详情加载失败')
  } finally {
    if (sequence === loadSequence) {
      loading.value = false
    }
  }
}

watch(() => String(route.params.applicationId || ''), applicationId => {
  taskAction.closeAction()
  void load(applicationId)
}, {immediate: true})

function handleTask(taskId: string) {
  if (!detail.value || actionableTaskId.value !== taskId) {
    return
  }
  void taskAction.openAction({applicationId: detail.value.applicationId, taskId, title: detail.value.title})
}

</script>

<template>
  <section class="workflow-page workflow-special-page workflow-application-detail">
    <div v-if="loading" aria-label="正在加载申请详情" class="workflow-detail-loading" role="status">
      <span class="workflow-detail-sr-only">正在加载申请详情</span>
      <section v-for="section in 3" :key="section" aria-hidden="true" class="workflow-detail-skeleton">
        <span class="workflow-detail-skeleton__heading"></span>
        <span class="workflow-detail-skeleton__line"></span>
        <span v-if="section === 1" class="workflow-detail-skeleton__line workflow-detail-skeleton__line--short"></span>
      </section>
    </div>
    <div v-else-if="loadFailed" class="workflow-detail-state" role="status">申请详情暂时无法展示</div>
    <div v-else-if="detail" class="workflow-panel workflow-detail-content">
      <div class="workflow-detail-document">
        <WorkflowApplicationSummary :detail="detail">
          <WorkflowApplicationDataView :detail="detail"/>
        </WorkflowApplicationSummary>
        <WorkflowApprovalTimeline :actionable-task-id="actionableTaskId" :opening="taskAction.opening"
                                  :tasks="detail.currentTasks" :timeline="detail.timeline"
                                  @handle="handleTask"/>
        <WorkflowApprovalPath :path="detail.approvalPath"/>
      </div>
    </div>
    <WorkflowTaskActionDialog v-if="taskAction.actionTask" :actions="taskAction.availableActions"
                              :submitting="taskAction.submitting" :task="taskAction.actionTask"
                              @close="taskAction.closeAction" @submit="taskAction.submitAction"/>
  </section>
</template>

<style scoped>
.workflow-application-detail {
  gap: 8px;
}

.workflow-application-detail > .workflow-page-header {
  min-height: 52px;
  padding: 0 2px 8px;
  align-items: center;
}

.workflow-application-detail .workflow-page-header h1 {
  font-size: 19px;
}

.workflow-application-detail .workflow-page-header p {
  line-height: 1.5;
}

.workflow-detail-meta-separator {
  padding: 0 4px;
  color: #a0adb4;
}

.workflow-detail-content {
  min-height: 0;
  flex: 1 1 auto;
  display: grid;
  align-content: start;
  gap: 10px;
  overflow: auto;
  padding: 20px clamp(16px, 4vw, 48px);
}

.workflow-detail-document {
  width: 100%;
  max-width: 860px;
  min-width: 0;
}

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

.workflow-detail-loading {
  flex: 1 1 auto;
  min-height: 0;
  display: grid;
  align-content: start;
  gap: 10px;
  overflow: auto;
  padding: 1px 2px 4px;
}

.workflow-detail-skeleton {
  display: grid;
  gap: 12px;
  padding: 14px;
  border: 1px solid rgba(148, 163, 184, .2);
  border-radius: 7px;
  background: #fff;
}

.workflow-detail-skeleton__heading,
.workflow-detail-skeleton__line {
  display: block;
  height: 12px;
  border-radius: 3px;
  background: #e8eef0;
}

.workflow-detail-skeleton__heading {
  width: 118px;
  height: 14px;
  background: #dfe8eb;
}

.workflow-detail-skeleton__line--short {
  width: 42%;
}

.workflow-detail-state {
  padding: 24px 16px;
  color: #52636c;
  font-size: 13px;
}

.workflow-detail-sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
}

@media (max-width: 720px) {
  .workflow-application-detail > .workflow-page-header {
    align-items: flex-start;
  }

  .workflow-application-detail .workflow-page-header h1 {
    font-size: 17px;
  }
}
</style>
