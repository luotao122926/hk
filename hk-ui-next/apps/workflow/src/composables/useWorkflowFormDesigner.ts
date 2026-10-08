import {computed, reactive, ref, shallowRef} from 'vue'
import {
  listWorkflowFormVersions,
  saveWorkflowFormDraft,
  showError,
  showNotice,
  type WorkflowFormField,
  type WorkflowFormLayout,
  type WorkflowFormRule,
  type WorkflowFormVersion
} from '@hk/core'
import {
  normalizeWorkflowFormLayoutSection,
  parseWorkflowFormLayout
} from '../utils/workflow-form-layout'

function defaultField(sequence: number): WorkflowFormField {
  return {
    key: `field${sequence}`,
    label: `字段 ${sequence}`,
    dataType: 'STRING',
    component: 'input',
    required: false,
    orderNum: sequence * 10,
    props: {}
  }
}

export function useWorkflowFormDesigner() {
  const businessType = shallowRef('')
  const versions = ref<WorkflowFormVersion[]>([])
  const fields = ref<WorkflowFormField[]>([])
  const rules = ref<WorkflowFormRule[]>([])
  const draftId = shallowRef<number>()
  const draftVersion = shallowRef<number>()
  const selectedVersionId = shallowRef<number>()
  const loading = shallowRef(false)
  const saving = shallowRef(false)
  const layout = reactive<WorkflowFormLayout>(parseWorkflowFormLayout(undefined, []))
  const draft = computed(() => versions.value.find(item => item.versionStatus === 'DRAFT'))
  const selectedVersion = computed(() => versions.value.find(item => item.id === selectedVersionId.value))
  const readOnly = computed(() => Boolean(selectedVersion.value && selectedVersion.value.versionStatus !== 'DRAFT'))

  function applyVersion(version?: WorkflowFormVersion) {
    if (!version) {
      resetDesigner()
      return
    }
    selectedVersionId.value = version.id
    draftId.value = version.versionStatus === 'DRAFT' ? version.id : undefined
    draftVersion.value = version.versionStatus === 'DRAFT' ? version.version : undefined
    const schema = JSON.parse(version.formSchemaJson) as {
      fields?: WorkflowFormField[]
      rules?: WorkflowFormRule[]
    }
    fields.value = schema.fields?.length
      ? schema.fields.map(field => ({...field, props: field.props || {}}))
      : [defaultField(1)]
    rules.value = schema.rules || []
    const normalizedLayout = parseWorkflowFormLayout(version.layoutJson, fields.value)
    layout.fill = normalizedLayout.fill
    layout.detail = normalizedLayout.detail
  }

  function resetDesigner() {
    draftId.value = undefined
    draftVersion.value = undefined
    selectedVersionId.value = undefined
    fields.value = [defaultField(1)]
    rules.value = []
    const normalizedLayout = parseWorkflowFormLayout(undefined, fields.value)
    layout.fill = normalizedLayout.fill
    layout.detail = normalizedLayout.detail
  }

  async function loadVersions() {
    if (!businessType.value) {
      resetDesigner()
      versions.value = []
      return
    }
    loading.value = true
    try {
      const response = await listWorkflowFormVersions(businessType.value)
      versions.value = response.data || []
      if (!draft.value) {
        const latest = versions.value[0]
        if (latest) applyVersion(latest)
        else resetDesigner()
        return
      }
      applyVersion(draft.value)
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '表单版本加载失败')
    } finally {
      loading.value = false
    }
  }

  async function save() {
    if (!businessType.value || saving.value) return
    saving.value = true
    try {
      layout.fill = normalizeWorkflowFormLayoutSection(layout.fill, fields.value)
      layout.detail = normalizeWorkflowFormLayoutSection(layout.detail, fields.value)
      const response = await saveWorkflowFormDraft({
        id: draftId.value,
        businessType: businessType.value,
        formSchemaJson: JSON.stringify({schemaVersion: '1.0', fields: fields.value, rules: rules.value}),
        layoutJson: JSON.stringify(layout),
        version: draftVersion.value
      })
      draftId.value = response.data.id
      draftVersion.value = response.data.version
      await loadVersions()
      await showNotice(`表单草稿 v${response.data.versionNo} 已保存`, {title: '保存成功'})
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '表单草稿保存失败')
    } finally {
      saving.value = false
    }
  }

  function selectVersion(id: number) {
    applyVersion(versions.value.find(item => item.id === id))
  }

  function createDraftFromSelected() {
    if (draft.value) {
      applyVersion(draft.value)
      return
    }
    draftId.value = undefined
    draftVersion.value = undefined
    selectedVersionId.value = undefined
  }

  return {
    businessType,
    versions,
    fields,
    rules,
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
  }
}
