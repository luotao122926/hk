import {computed, onMounted, ref, shallowRef, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {getWorkflowFormVersion, listPublishedWorkflowProcessVersions, showError, showNotice, type WorkflowFormLayoutSection, type WorkflowFormSchema, type WorkflowProcessVersion} from '@hk/core'
import {parseWorkflowFormLayout} from '../utils/workflow-form-layout'
import {buildWorkflowStartDefinitions, type WorkflowStartDefinition} from '../utils/workflow-start-catalog'
import {useWorkflowBusinessTypeOptions} from './useWorkflowBusinessTypeOptions'

export function useWorkflowStart() {
  const route = useRoute(), router = useRouter()
  const rows = shallowRef<WorkflowProcessVersion[]>([])
  const definitions = computed(() => buildWorkflowStartDefinitions(rows.value))
  const loading = shallowRef(false), loadingForm = shallowRef(false)
  const formSchema = shallowRef<WorkflowFormSchema>()
  const fillLayout = shallowRef<WorkflowFormLayoutSection>({columns: 2, items: []})
  const formData = ref<Record<string, unknown>>({}), displayData = ref<Record<string, unknown>>({})
  const selectedProcess = computed(() => {
    const id = route.query.processVersionId
    return typeof id === 'string' ? rows.value.find(item => String(item.id) === id) : undefined
  })
  const versionDefinition = shallowRef<WorkflowStartDefinition>()
  const versionId = shallowRef<WorkflowProcessVersion['id']>()
  const businessTypes = useWorkflowBusinessTypeOptions()
  let formRequest = 0

  async function loadRows() {
    loading.value = true
    try {
      const response = await listPublishedWorkflowProcessVersions()
      rows.value = response.data || []
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程加载失败')
    } finally { loading.value = false }
  }

  watch(selectedProcess, async (process) => {
    const request = ++formRequest
    formSchema.value = undefined
    fillLayout.value = {columns: 2, items: []}
    formData.value = {}; displayData.value = {}
    loadingForm.value = Boolean(process)
    if (!process) return
    try {
      const response = await getWorkflowFormVersion(process.formVersionId)
      if (request !== formRequest) return
      formSchema.value = JSON.parse(response.data.formSchemaJson) as WorkflowFormSchema
      fillLayout.value = parseWorkflowFormLayout(response.data.layoutJson, formSchema.value.fields).fill
    } catch (cause) {
      if (request === formRequest) await showError(cause instanceof Error ? cause.message : '流程表单加载失败')
    } finally { if (request === formRequest) loadingForm.value = false }
  })

  function openVersion(version: WorkflowProcessVersion) {
    versionDefinition.value = undefined
    void router.push({path: route.path, query: {processVersionId: version.id}})
  }
  function openDefinition(definition: WorkflowStartDefinition) {
    if (definition.versions.length === 1) openVersion(definition.versions[0])
    else { versionDefinition.value = definition; versionId.value = definition.versions[0]?.id }
  }
  function confirmVersion() {
    const process = versionDefinition.value?.versions.find(item => item.id === versionId.value)
    if (process) openVersion(process)
  }
  function closeForm() { void router.push({path: route.path}) }
  async function submit() {
    if (!formSchema.value || !selectedProcess.value) return
    const required = formSchema.value.fields.filter(field => field.required && (formData.value[field.key] == null || formData.value[field.key] === '' || (Array.isArray(formData.value[field.key]) && !(formData.value[field.key] as unknown[]).length)))
    if (required.length) { await showError(`请填写：${required.map(field => field.label).join('、')}`); return }
    await showNotice('表单已完成填写，请由业务服务提交工作流申请', {title: '填写完成'})
  }
  onMounted(() => void Promise.all([loadRows(), businessTypes.load()]))
  return {definitions, businessTypes: businessTypes.options, loading, loadingForm, formSchema, fillLayout, formData, displayData, selectedProcess, versionDefinition, versionId, openDefinition, confirmVersion, closeForm, submit}
}
