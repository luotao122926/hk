<script lang="ts" setup>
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
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="taskCenter.loading"
                             :query="taskCenter.query" @reset="taskCenter.reset" @search="taskCenter.search"/>
    </div>
    <WorkflowTaskTable
        :loading="taskCenter.loading"
        :mode="taskCenter.activeTab"
        :page-num="taskCenter.query.pageNum"
        :page-size="taskCenter.query.pageSize"
        :task-rows="taskCenter.taskRows"
        :total="taskCenter.total"
        @update:page-num="taskCenter.query.pageNum = $event"
        @update:page-size="taskCenter.query.pageSize = $event"
        @change-tab="taskCenter.changeTab"
        @page-change="taskCenter.load"
        @open-action="taskCenter.openAction"
    />
    <WorkflowTaskActionDialog
        v-if="taskCenter.actionTask"
        :actions="taskCenter.availableActions"
        :submitting="taskCenter.submitting"
        :task="taskCenter.actionTask"
        @close="taskCenter.closeAction"
        @submit="taskCenter.submitAction"
    />
  </section>
</template>
