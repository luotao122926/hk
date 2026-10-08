<script setup lang="ts">
import {onMounted, reactive} from 'vue'
import {SystemButton} from '@hk/ui'
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue'
import WorkflowTaskTable from '../components/application/WorkflowTaskTable.vue'
import {useWorkflowTaskCenter, type WorkflowTaskCenterTab} from '../composables/useWorkflowTaskCenter'

const taskCenter = reactive(useWorkflowTaskCenter())

const tabs: Array<{value: WorkflowTaskCenterTab; label: string}> = [
  {value: 'todo', label: '待办'},
  {value: 'done', label: '已办'}
]

onMounted(taskCenter.load)
</script>

<template>
  <section class="workflow-page system-standard-page">
    <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
      <div class="workflow-tabs" role="tablist" aria-label="任务类型">
      <button
        v-for="tab in tabs"
        :key="tab.value"
        role="tab"
        :aria-selected="taskCenter.activeTab === tab.value"
        :class="{active: taskCenter.activeTab === tab.value}"
        @click="taskCenter.changeTab(tab.value)"
      >{{ tab.label }}</button>
      </div>
      <div class="workflow-standard-actions"><SystemButton variant="query" :disabled="taskCenter.loading" @click="taskCenter.load">刷新</SystemButton></div>
    </div>
    <WorkflowTaskTable
      :mode="taskCenter.activeTab"
      :task-rows="taskCenter.taskRows"
      :loading="taskCenter.loading"
      :page-num="taskCenter.pageNum"
      :page-size="taskCenter.pageSize"
      :total="taskCenter.total"
      @update:page-num="taskCenter.pageNum = $event"
      @update:page-size="taskCenter.pageSize = $event"
      @page-change="taskCenter.load"
      @open-action="taskCenter.openAction"
    />
    <WorkflowTaskActionDialog
      v-if="taskCenter.actionTask"
      :task="taskCenter.actionTask"
      :actions="taskCenter.availableActions"
      :submitting="taskCenter.submitting"
      @close="taskCenter.closeAction"
      @submit="taskCenter.submitAction"
    />
  </section>
</template>
