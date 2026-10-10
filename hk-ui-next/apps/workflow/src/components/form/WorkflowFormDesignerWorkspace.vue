<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import {
  getWorkflowFormFieldCapabilities,
  showError,
  type WorkflowFormFieldCapabilities,
  type WorkflowFormVersion
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import WorkflowFormDesigner from './WorkflowFormDesigner.vue'
import {useWorkflowFormDesigner} from '../../composables/useWorkflowFormDesigner'
import {useWorkflowEnumOptions} from '../../composables/useWorkflowEnumOptions'
import {useWorkflowBusinessTypeOptions} from '../../composables/useWorkflowBusinessTypeOptions'

const {getLabel: getVersionStatusLabel} = useWorkflowEnumOptions('WorkflowVersionStatus')
const {getLabel: getBusinessTypeLabel} = useWorkflowBusinessTypeOptions()

const props = defineProps<{
  definitionId: WorkflowFormVersion['definitionId']
  definitionCode: string
  definitionName: string
  businessType: string
  extensionService?: string
  startNew?: boolean
  initialVersionId?: WorkflowFormVersion['id']
  initialVersionNo?: number
}>()

const emit = defineEmits<{back: []}>()

const fieldCapabilities = ref<WorkflowFormFieldCapabilities>({})
const {
  definitionId,
  definitionCode,
  fields,
  layout,
  selectedVersion,
  readOnly,
  loading,
  saving,
  publishing,
  loadVersions,
  save,
  publish,
  createDraftFromSelected
} = useWorkflowFormDesigner()

const enumServicePrefix = computed(() => `/${props.extensionService || 'system'}`)
const currentVersionLabel = computed(() => {
  if (!selectedVersion.value) return '新表单'
  return `v${selectedVersion.value.versionNo} · ${getVersionStatusLabel(selectedVersion.value.versionStatus)}`
})

async function loadWorkspace() {
  definitionId.value = props.definitionId
  if (!props.definitionId) return
  try {
    const capabilities = await getWorkflowFormFieldCapabilities()
    fieldCapabilities.value = capabilities.data || {}
    definitionCode.value = props.definitionCode
    await loadVersions(props.initialVersionId, props.definitionCode, props.initialVersionNo)
    if (props.startNew) createDraftFromSelected()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '表单设计加载失败')
  }
}

watch(() => [props.definitionId, props.definitionCode, props.initialVersionId, props.initialVersionNo, props.startNew] as const,
  () => void loadWorkspace(), {immediate: true})
</script>

<template>
  <section class="workflow-page workflow-special-page">
    <section class="workflow-designer-filter system-standard-filter-panel">
      <div class="workflow-designer-filter__fields">
        <div class="workflow-filter-field">
          <span>流程定义</span>
          <div class="workflow-filter-value">{{ definitionName }}（{{ getBusinessTypeLabel(businessType) }}）</div>
        </div>
        <div class="workflow-filter-field">
          <span>表单版本</span>
          <div class="workflow-filter-value">{{ currentVersionLabel }}</div>
        </div>
      </div>
      <div class="workflow-standard-actions">
        <SystemButton variant="secondary" @click="emit('back')">返回表单列表</SystemButton>
        <SystemButton v-if="readOnly" data-button-name="新增" variant="secondary" @click="createDraftFromSelected">创建新草稿</SystemButton>
        <SystemButton :disabled="loading || saving || publishing || readOnly || !definitionId" data-button-name="保存草稿"
                      variant="secondary" @click="save()">
          {{ saving ? '保存中...' : '保存草稿' }}
        </SystemButton>
        <SystemButton :disabled="loading || saving || publishing || readOnly || !definitionId"
                      data-button-name="发布" variant="primary" @click="publish">
          {{ publishing ? '发布中...' : '发布' }}
        </SystemButton>
      </div>
    </section>
    <div v-if="readOnly" class="workflow-readonly-bar">
      当前查看已发布表单 v{{ selectedVersion?.versionNo }}，内容只读。
    </div>
    <div v-if="loading" class="workflow-panel workflow-empty">加载表单版本中...</div>
    <WorkflowFormDesigner v-else v-model:fields="fields" :detail-columns="layout.detail.columns"
                          :enum-service-prefix="enumServicePrefix" :field-capabilities="fieldCapabilities"
                          :fill-columns="layout.fill.columns" :fill-layout-items="layout.fill.items"
                          :read-only="readOnly" @update:detail-columns="layout.detail.columns = $event"
                          @update:fill-columns="layout.fill.columns = $event"
                          @update:fill-layout-items="layout.fill.items = $event"/>
  </section>
</template>

<style scoped>
.workflow-filter-value {
  min-height: 42px;
  display: flex;
  align-items: center;
  padding: 0 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #f1f6fa;
  color: #38566d;
  font-size: 14px;
  font-weight: 600;
}
</style>
