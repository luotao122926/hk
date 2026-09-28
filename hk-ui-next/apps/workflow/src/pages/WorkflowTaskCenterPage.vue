<script setup lang="ts">
import {onMounted} from 'vue'
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue'
import WorkflowTaskTable from '../components/application/WorkflowTaskTable.vue'
import {useWorkflowTaskCenter, type WorkflowTaskCenterTab} from '../composables/useWorkflowTaskCenter'

const taskCenter = useWorkflowTaskCenter()

const tabs: Array<{value: WorkflowTaskCenterTab; label: string}> = [
  {value: 'todo', label: '待办'},
  {value: 'done', label: '已办'}
]

onMounted(taskCenter.load)
</script>

<template>
  <section class="workflow-page">
    <header class="workflow-page-header">
      <div><h1>任务中心</h1><p>集中查看待办与已办记录。</p></div>
      <button class="workflow-btn" :disabled="taskCenter.loading.value" @click="taskCenter.load">刷新</button>
    </header>
    <div class="workflow-tabs" role="tablist" aria-label="任务类型">
      <button
        v-for="tab in tabs"
        :key="tab.value"
        role="tab"
        :aria-selected="taskCenter.activeTab.value === tab.value"
        :class="{active: taskCenter.activeTab.value === tab.value}"
        @click="taskCenter.changeTab(tab.value)"
      >{{ tab.label }}</button>
    </div>
    <WorkflowTaskTable
      :mode="taskCenter.activeTab.value"
      :task-rows="taskCenter.taskRows.value"
      :loading="taskCenter.loading.value"
      @open-action="taskCenter.openAction"
    />
    <WorkflowTaskActionDialog
      v-if="taskCenter.actionTask.value"
      :task="taskCenter.actionTask.value"
      :actions="taskCenter.availableActions.value"
      :submitting="taskCenter.submitting.value"
      @close="taskCenter.closeAction"
      @submit="taskCenter.submitAction"
    />
  </section>
</template>
