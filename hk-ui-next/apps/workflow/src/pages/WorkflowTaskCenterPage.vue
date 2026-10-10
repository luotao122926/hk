<script setup lang="ts">
import {onMounted, reactive} from 'vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import {runtimeEnv} from '@hk/config/runtime'
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue'
import WorkflowTaskTable from '../components/application/WorkflowTaskTable.vue'
import {useWorkflowTaskCenter} from '../composables/useWorkflowTaskCenter'

const taskCenter = reactive(useWorkflowTaskCenter())

onMounted(taskCenter.load)
</script>

<template>
  <section class="workflow-page system-standard-page">
    <div class="system-standard-filter-panel">
      <SystemDynamicQueryBar :query="taskCenter.query" :enum-service-prefix="runtimeEnv.prefixes.workflow"
                             :loading="taskCenter.loading" @search="taskCenter.search" @reset="taskCenter.reset"/>
    </div>
    <WorkflowTaskTable
      :mode="taskCenter.activeTab"
      :task-rows="taskCenter.taskRows"
      :loading="taskCenter.loading"
      :page-num="taskCenter.query.pageNum"
      :page-size="taskCenter.query.pageSize"
      :total="taskCenter.total"
      @update:page-num="taskCenter.query.pageNum = $event"
      @update:page-size="taskCenter.query.pageSize = $event"
      @change-tab="taskCenter.changeTab"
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
