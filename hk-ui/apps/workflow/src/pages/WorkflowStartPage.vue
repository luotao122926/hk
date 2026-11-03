<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import WorkflowStartCatalog from '../components/WorkflowStartCatalog.vue'
import {useWorkflowStart} from '../composables/useWorkflowStart'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

const {definitions, businessTypes, loading, openDefinition} = useWorkflowStart()
const {pageAccess, hasColumn} = useWorkflowTableColumns([
  {code: 'definitionName', label: '流程定义'},
  {code: 'businessType', label: '业务类型'},
  {code: 'versionNo', label: '流程版本'},
  {code: 'extensionService', label: '扩展服务'}
])
</script>

<template>
  <section class="workflow-page workflow-special-page workflow-start-page">
    <div v-system-list-loading="loading" class="workflow-panel system-standard-results-panel workflow-start-surface">
      <WorkflowStartCatalog
          v-if="pageAccess?.loaded"
          :definitions="definitions"
          :loading="loading"
          :show-business-type="hasColumn('businessType')"
          :show-definition-name="hasColumn('definitionName')"
          :types="businessTypes"
          @open="openDefinition"
      />
      <div v-else class="workflow-empty">加载流程中...</div>
    </div>
  </section>
</template>

<style scoped>
.workflow-start-surface {
  display: flex;
  flex-direction: column;
  flex: 1 1 0;
  min-height: 0;
  overflow: hidden;
}
</style>
