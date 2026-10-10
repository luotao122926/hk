<script setup lang="ts">
import {computed} from 'vue'
import {SystemButton} from '@hk/ui'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import WorkflowDynamicForm from '../components/form/WorkflowDynamicForm.vue'
import WorkflowStartCatalog from '../components/WorkflowStartCatalog.vue'
import {useWorkflowStart} from '../composables/useWorkflowStart'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

const {definitions, businessTypes, loading, loadingForm, submitting, formSchema, fillLayout, formData, displayData, selectedProcess, versionDefinition, versionId, openDefinition, confirmVersion, closeForm, submit} = useWorkflowStart()
const {pageAccess, hasColumn} = useWorkflowTableColumns([
  {code: 'definitionName', label: '流程定义'}, {code: 'businessType', label: '业务类型'},
  {code: 'versionNo', label: '流程版本'}, {code: 'formVersionNo', label: '表单版本'}, {code: 'extensionService', label: '扩展服务'}
])
const versionOptions = computed(() => versionDefinition.value?.versions.map(version => ({value: version.id, label: `流程 v${version.versionNo} · 表单 v${version.formVersionNo || ''}`})) || [])
</script>
<template>
  <section class="workflow-page workflow-special-page workflow-start-page">
    <template v-if="!selectedProcess">
      <div class="workflow-panel system-standard-results-panel workflow-start-surface">
        <WorkflowStartCatalog v-if="pageAccess?.loaded" :definitions="definitions" :types="businessTypes" :loading="loading" :show-business-type="hasColumn('businessType')" :show-definition-name="hasColumn('definitionName')" @open="openDefinition"/>
        <div v-else class="workflow-empty">加载流程中...</div>
      </div>
    </template>
    <template v-else>
      <header class="workflow-page-header workflow-page-header--flat"><div><h1>{{ hasColumn('definitionName') ? selectedProcess.definitionName : '填写申请' }}</h1><p v-if="hasColumn('versionNo')">流程 v{{ selectedProcess.versionNo }}</p></div><SystemButton data-button-access-ignore="true" variant="ghost" @click="closeForm">返回流程列表</SystemButton></header>
      <div class="workflow-panel workflow-start-form system-standard-results-panel">
        <div v-if="loadingForm" class="workflow-empty">加载表单中...</div>
        <template v-else-if="formSchema">
          <div class="workflow-panel__header"><h2>填写申请</h2><span v-if="hasColumn('formVersionNo')">表单 v{{ selectedProcess.formVersionNo }}</span></div>
          <WorkflowDynamicForm v-model="formData" v-model:display-data="displayData" :schema="formSchema" :columns="fillLayout.columns" :layout-items="fillLayout.items" :enum-service-prefix="`/${selectedProcess.extensionService || 'system'}`"/>
          <div class="workflow-standard-actions workflow-start-actions"><SystemButton variant="ghost" :disabled="submitting" @click="closeForm">取消</SystemButton><SystemButton data-button-name="提交申请" variant="primary" :disabled="submitting" @click="submit">{{ submitting ? '提交中...' : '提交申请' }}</SystemButton></div>
        </template>
      </div>
    </template>
    <SystemDialog :open="Boolean(versionDefinition)" :title="hasColumn('definitionName') ? `${versionDefinition?.definitionName || ''} · 选择流程版本` : '选择流程版本'" @close="versionDefinition = undefined" @submit="confirmVersion">
      <div class="system-dialog-grid system-dialog-grid--single"><label class="system-dialog-field"><span>已发布流程版本</span><SystemSelectField v-model="versionId" :options="versionOptions" :clearable="false"/></label></div>
      <template #footer="{close, submit}"><SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton><SystemButton size="dialog" variant="primary" :disabled="!versionId" @click="submit">开始填写</SystemButton></template>
    </SystemDialog>
  </section>
</template>
<style scoped>
.workflow-start-surface { display: flex; flex-direction: column; flex: 1 1 0; min-height: 0; overflow: hidden; }
.workflow-start-form { flex: 1 1 0; min-height: 0; padding: 14px; overflow: auto; }
.workflow-start-form > .workflow-panel__header { margin: -14px -14px 14px; }
.workflow-start-form :deep(.workflow-dynamic-form) { padding: 2px; }
.workflow-start-actions { justify-content: flex-end; margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--theme-border, #e2e9ef); }
</style>
