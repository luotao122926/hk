<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import {formatDisplayTime, getWorkflowApplicationDetail, showError, type WorkflowApplicationDetail} from '@hk/core'
import {useRoute} from 'vue-router'
import WorkflowFormDetail from '../components/form/WorkflowFormDetail.vue'

const route = useRoute()
const detail = ref<WorkflowApplicationDetail>()
const detailColumns = computed(() => {
  const layout = detail.value?.detailLayout as {columns?: unknown} | undefined
  const columns = Number(layout?.columns || 2)
  return Number.isFinite(columns) ? Math.max(1, Math.min(columns, 3)) : 2
})

onMounted(async () => {
  try {
    detail.value = (await getWorkflowApplicationDetail(String(route.params.applicationId))).data
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '申请详情加载失败')
  }
})
</script>

<template>
  <section class="workflow-page workflow-special-page">
    <header class="workflow-page-header">
      <div>
        <h1>{{ detail?.title || '申请详情' }}</h1>
        <p v-if="detail">{{ detail.businessType }} · {{ detail.businessId }} · 表单 v{{ detail.formVersionNo }} / 流程 v{{ detail.processVersionNo }}</p>
      </div>
      <span v-if="detail" class="workflow-badge">{{ detail.status }}</span>
    </header>
    <template v-if="detail">
      <section class="workflow-panel">
        <div class="workflow-panel__header"><h2>业务表单</h2><span>{{ detail.applicantName }}</span></div>
        <WorkflowFormDetail :columns="detailColumns" :data="detail.data" :display-data="detail.displayData"
                            :field-permissions="detail.fieldPermissions" :schema="detail.formSchema"/>
      </section>
      <section class="workflow-panel">
        <div class="workflow-panel__header"><h2>当前任务</h2></div>
        <div v-if="detail.currentTasks.length" class="workflow-form">
          <div v-for="task in detail.currentTasks" :key="task.taskId"><strong>{{ task.nodeCode }}</strong> · {{ task.assignee || '候选人任务' }}</div>
        </div>
        <div v-else class="workflow-empty">流程当前无活动任务</div>
      </section>
      <section class="workflow-panel">
        <div class="workflow-panel__header"><h2>审批时间线</h2></div>
        <div class="workflow-form">
          <div v-for="(item, index) in detail.timeline" :key="`${item.action}-${index}`">
            <strong>{{ item.action }}</strong> · {{ item.operatorName || '-' }}<br>
            <small>{{ formatDisplayTime(item.occurredAt) || '-' }} {{ item.comment || '' }}</small>
          </div>
        </div>
      </section>
    </template>
  </section>
</template>
