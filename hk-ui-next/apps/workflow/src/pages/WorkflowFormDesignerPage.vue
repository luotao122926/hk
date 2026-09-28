<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import {
  getWorkflowFormFieldCapabilities,
  listWorkflowBusinessTypes,
  showError,
  type WorkflowBusinessType,
  type WorkflowFormFieldCapabilities
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import WorkflowFormDesigner from '../components/form/WorkflowFormDesigner.vue'
import {useWorkflowFormDesigner} from '../composables/useWorkflowFormDesigner'

const businessTypes = ref<WorkflowBusinessType[]>([])
const fieldCapabilities = ref<WorkflowFormFieldCapabilities>({})
const {
  businessType,
  versions,
  fields,
  layout,
  selectedVersionId,
  selectedVersion,
  readOnly,
  loading,
  saving,
  loadVersions,
  save,
  selectVersion,
  createDraftFromSelected
} = useWorkflowFormDesigner()
const selectedBusiness = computed(() => businessTypes.value.find(item => item.businessType === businessType.value))
const enumServicePrefix = computed(() => `/${selectedBusiness.value?.extensionService || 'system'}`)

async function loadBusinessTypes() {
  try {
    const [response, capabilities] = await Promise.all([
      listWorkflowBusinessTypes({pageSize: 200}),
      getWorkflowFormFieldCapabilities()
    ])
    businessTypes.value = response.rows || []
    fieldCapabilities.value = capabilities.data || {}
    businessType.value = businessTypes.value[0]?.businessType || ''
    await loadVersions()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '工作流业务类型加载失败')
  }
}

function changeVersion(event: Event) {
  const value = Number((event.target as HTMLSelectElement).value)
  if (value) selectVersion(value)
}

onMounted(loadBusinessTypes)
</script>

<template>
  <section class="workflow-page">
    <header class="workflow-page-header">
      <div><h1>表单设计</h1><p>{{ selectedBusiness?.businessName || '请选择业务类型' }}</p></div>
      <div class="workflow-toolbar">
        <select v-model="businessType" class="workflow-select" aria-label="业务类型" @change="loadVersions">
          <option v-for="item in businessTypes" :key="item.id" :value="item.businessType">{{ item.businessName }}</option>
        </select>
        <select class="workflow-select" aria-label="表单版本" :value="selectedVersionId" @change="changeVersion">
          <option v-if="!selectedVersionId" value="">新草稿</option>
          <option v-for="version in versions" :key="version.id" :value="version.id">
            v{{ version.versionNo }} · {{ version.versionStatus === 'DRAFT' ? '草稿' : '已发布' }}
          </option>
        </select>
        <SystemButton v-if="readOnly" variant="secondary" @click="createDraftFromSelected">创建新草稿</SystemButton>
        <SystemButton :disabled="loading || saving || readOnly || !businessType" variant="primary" @click="save">
          {{ saving ? '保存中...' : '保存草稿' }}
        </SystemButton>
      </div>
    </header>
    <div v-if="readOnly" class="workflow-readonly-bar">
      当前查看已发布表单 v{{ selectedVersion?.versionNo }}，内容只读。
    </div>
    <div v-if="loading" class="workflow-panel workflow-empty">加载表单版本中...</div>
    <WorkflowFormDesigner v-else v-model:fields="fields" :detail-columns="layout.detail.columns"
                          :enum-service-prefix="enumServicePrefix" :field-capabilities="fieldCapabilities"
                          :fill-columns="layout.fill.columns"
                          :read-only="readOnly" @update:detail-columns="layout.detail.columns = $event"
                          @update:fill-columns="layout.fill.columns = $event"/>
  </section>
</template>
