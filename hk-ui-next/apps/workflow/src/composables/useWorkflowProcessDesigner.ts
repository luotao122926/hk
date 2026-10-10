import {computed, ref, shallowRef} from 'vue'
import {
  listApprovalRules,
  listPublishedWorkflowFormVersions,
  listWorkflowProcessVersions,
  publishWorkflowDesign,
  saveWorkflowProcessDraft,
  showError,
  showNotice,
  type ApprovalRuleDescriptor,
  type WorkflowDefinitionContext,
  type WorkflowFormField,
  type WorkflowFormVersion,
  type WorkflowProcessModel,
  type WorkflowProcessNode,
  type WorkflowProcessVersion
} from '@hk/core'
import {appendBranch, insertProcessNode, layoutProcess, removeProcessNode} from '../utils/workflow-process-graph'
import {useWorkflowEnumOptions} from './useWorkflowEnumOptions'

function createInitialModel(businessType = ''): WorkflowProcessModel {
  const model: WorkflowProcessModel = {
    businessType,
    nodes: [
      {nodeId: 'start', nodeType: 'START', label: '发起申请', position: {x: 40, y: 42}},
      {
        nodeId: 'approval1',
        nodeType: 'APPROVAL',
        label: '审批',
        assigneeRuleCode: 'SPECIFIED_USERS',
        assigneeRuleParams: {userIds: []},
        assigneeDisplay: '指定人员',
        allowedActions: ['APPROVE', 'REJECT_END', 'TRANSFER'],
        fieldPermissions: {},
        notificationPolicy: {onEnter: true, channels: []},
        position: {x: 270, y: 42}
      },
      {nodeId: 'end', nodeType: 'END', label: '流程结束', position: {x: 500, y: 42}}
    ],
    edges: [{source: 'start', target: 'approval1'}, {source: 'approval1', target: 'end'}]
  }
  layoutProcess(model)
  return model
}

function normalizeModel(source: WorkflowProcessModel): WorkflowProcessModel {
  type LegacyModel = WorkflowProcessModel & {maxReturnCount?: number; returnOverflowAction?: string}
  type LegacyNode = WorkflowProcessNode & {
    returnTargetMode?: string
    maxReturnCount?: number
    returnOverflowAction?: string
    notificationPolicy?: {onEnter?: boolean; onComplete?: boolean; channels?: string[]}
  }
  const normalized = structuredClone(source) as LegacyModel
  delete normalized.maxReturnCount
  delete normalized.returnOverflowAction
  normalized.nodes = normalized.nodes.map((sourceNode, index) => {
    const node = sourceNode as LegacyNode
    delete node.businessApprovalValidation
    delete node.returnTargetMode
    delete node.maxReturnCount
    delete node.returnOverflowAction
    const permissions = Object.entries(node.fieldPermissions || {}).map(([field, permission]) =>
      [field, permission === 'HIDDEN' ? 'HIDDEN' : 'VISIBLE'])
    node.allowedActions = node.allowedActions
      || (['APPROVAL', 'COUNTERSIGN'].includes(node.nodeType) ? ['APPROVE', 'REJECT_END', 'TRANSFER'] : [])
    node.fieldPermissions = Object.fromEntries(permissions)
    node.assigneeRuleParams = node.assigneeRuleParams || {}
    node.notificationPolicy = {
      onEnter: node.notificationPolicy?.onEnter ?? true,
      channels: node.notificationPolicy?.channels || []
    }
    node.position = node.position && Number.isFinite(node.position.x) && Number.isFinite(node.position.y)
      ? node.position
      : {x: 40 + (index % 2) * 230, y: 42 + Math.floor(index / 2) * 150}
    return node
  })
  return normalized
}

export function useWorkflowProcessDesigner() {
  const {getLabel: getVersionStatusLabel} = useWorkflowEnumOptions('WorkflowVersionStatus')
  const business = shallowRef<WorkflowDefinitionContext | null>(null)
  const rules = ref<ApprovalRuleDescriptor[]>([])
  const formVersions = ref<WorkflowFormVersion[]>([])
  const processVersions = ref<WorkflowProcessVersion[]>([])
  const draftId = shallowRef<WorkflowProcessVersion['id']>()
  const draftVersion = shallowRef<number>()
  const selectedVersion = shallowRef<WorkflowProcessVersion>()
  const selectedFormVersionId = shallowRef<WorkflowFormVersion['id']>()
  const selectedIndex = shallowRef(1)
  const loading = shallowRef(false)
  const saving = shallowRef(false)
  const publishing = shallowRef(false)
  const model = ref<WorkflowProcessModel>(createInitialModel())
  const readOnly = computed(() => selectedVersion.value?.versionStatus === 'PUBLISHED')

  const selected = computed({
    get: () => model.value.nodes[selectedIndex.value],
    set: (node: WorkflowProcessNode | undefined) => {
      if (node && !readOnly.value) model.value.nodes[selectedIndex.value] = node
    }
  })
  const formFields = computed<WorkflowFormField[]>(() => {
    const version = formVersions.value.find(item => item.id === selectedFormVersionId.value)
    if (!version) return []
    try {
      return (JSON.parse(version.formSchemaJson).fields || []) as WorkflowFormField[]
    } catch {
      return []
    }
  })
  const currentVersionLabel = computed(() => {
    const version = selectedVersion.value
    return version ? `v${version.versionNo} · ${getVersionStatusLabel(version.versionStatus)}` : '新流程'
  })

  function updateEdges(edges: WorkflowProcessModel['edges']) {
    if (readOnly.value) return
    model.value.edges = edges
  }

  function addNode(type: WorkflowProcessNode['nodeType'], position?: NonNullable<WorkflowProcessNode['position']>) {
    if (readOnly.value) return
    const selectedNode = selected.value
    let edgeIndex = selectedNode ? model.value.edges.findIndex(edge => edge.source === selectedNode.nodeId) : -1
    if (edgeIndex < 0) edgeIndex = model.value.edges.findIndex(edge => model.value.nodes.some(node => node.nodeId === edge.target && node.nodeType === 'END'))
    insertNode(edgeIndex, type)
    if (position && selected.value && !['CONDITION', 'PARALLEL'].includes(type)) selected.value.position = position
  }

  function insertNode(edgeIndex: number, type: WorkflowProcessNode['nodeType'], label?: string) {
    if (readOnly.value) return
    const id = insertProcessNode(model.value, edgeIndex, type, label)
    if (id) selectedIndex.value = model.value.nodes.findIndex(node => node.nodeId === id)
  }

  function addBranch(splitId: string) {
    if (readOnly.value) return
    const id = appendBranch(model.value, splitId)
    layoutProcess(model.value)
    if (id) selectedIndex.value = model.value.nodes.findIndex(node => node.nodeId === id)
  }

  function autoLayout() {
    if (!readOnly.value) layoutProcess(model.value)
  }

  async function removeSelected() {
    if (readOnly.value || !selected.value) return
    try {
      if (removeProcessNode(model.value, selected.value.nodeId)) selectedIndex.value = 0
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '节点删除失败')
    }
  }

  function applyVersion(version?: WorkflowProcessVersion) {
    selectedVersion.value = version
    draftId.value = version?.versionStatus === 'DRAFT' ? version.id : undefined
    draftVersion.value = version?.versionStatus === 'DRAFT' ? version.version : undefined
    model.value = version ? normalizeModel(JSON.parse(version.modelJson)) : createInitialModel(business.value?.businessType)
    model.value.businessType = business.value?.businessType || ''
    const boundForm = formVersions.value.find(item => item.id === version?.formVersionId)
    const latestForm = formVersions.value.reduce<WorkflowFormVersion | undefined>(
      (latest, item) => !latest || item.versionNo > latest.versionNo ? item : latest,
      undefined
    )
    selectedFormVersionId.value = boundForm?.id || latestForm?.id
    selectedIndex.value = Math.min(1, Math.max(0, model.value.nodes.length - 1))
  }

  function createDraftFromSelected() {
    const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
    if (draft) applyVersion(draft)
    else {
      selectedVersion.value = undefined
      draftId.value = undefined
      draftVersion.value = undefined
    }
  }

  async function loadWorkspace(nextBusiness: WorkflowDefinitionContext, startNew = false, initialVersionNo?: number) {
    business.value = {...nextBusiness}
    loading.value = true
    try {
      const [forms, processes, catalog] = await Promise.all([
        listPublishedWorkflowFormVersions(nextBusiness.definitionCode),
        listWorkflowProcessVersions(nextBusiness.id, nextBusiness.definitionCode),
        listApprovalRules()
      ])
      formVersions.value = forms.data || []
      processVersions.value = processes.data || []
      rules.value = catalog.data || []
      const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
      const published = processVersions.value.find(item => item.versionStatus === 'PUBLISHED')
      const source = initialVersionNo != null
        ? processVersions.value.find(item => item.versionNo === initialVersionNo)
        : draft || published
      if (initialVersionNo != null && !source) throw new Error('流程版本不存在，请刷新列表后重试')
      applyVersion(source)
      if (startNew) createDraftFromSelected()
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程设计加载失败')
    } finally {
      loading.value = false
    }
  }

  async function save(notify = true) {
    if (readOnly.value) return
    const selectedFormVersion = formVersions.value.find(item => item.id === selectedFormVersionId.value)
    if (!business.value || !selectedFormVersion || saving.value) {
      if (!selectedFormVersion) await showError('请先选择已发布的表单版本')
      return
    }
    saving.value = true
    try {
      model.value.formVersionId = selectedFormVersionId.value
      const response = await saveWorkflowProcessDraft({
        id: draftId.value,
        definitionId: business.value.id,
        definitionCode: business.value.definitionCode,
        formVersionId: selectedFormVersionId.value,
        formVersionNo: selectedFormVersion.versionNo,
        versionNo: selectedVersion.value?.versionNo,
        modelJson: JSON.stringify(model.value),
        version: draftVersion.value
      })
      draftId.value = response.data.id
      draftVersion.value = response.data.version
      await loadWorkspace(business.value, false, response.data.versionNo)
      if (notify) await showNotice(`流程草稿 v${response.data.versionNo} 已保存`, {title: '保存成功'})
      return response.data
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程草稿保存失败')
    } finally {
      saving.value = false
    }
  }

  async function publish() {
    if (publishing.value || saving.value || readOnly.value) return
    const currentBusiness = business.value
    if (!currentBusiness) return
    publishing.value = true
    try {
      const process = await save(false)
      if (!process) return
      const form = formVersions.value.find(item => item.id === process.formVersionId)
      if (!form) throw new Error('发布前必须绑定已发布的表单版本')
      await publishWorkflowDesign({
        processVersionId: process.id,
        definitionCode: currentBusiness.definitionCode,
        versionNo: process.versionNo,
        formVersion: form.version,
        processVersion: process.version
      })
      await loadWorkspace(currentBusiness, false, process.versionNo)
      await showNotice('流程版本及其绑定表单已发布', {title: '发布成功'})
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程版本发布失败')
    } finally {
      publishing.value = false
    }
  }

  return {
    rules,
    model,
    selected,
    formFields,
    formVersions,
    selectedFormVersionId,
    draftId,
    selectedIndex,
    currentVersionLabel,
    loading,
    saving,
    publishing,
    readOnly,
    createDraftFromSelected,
    loadWorkspace,
    save,
    publish,
    addNode,
    insertNode,
    addBranch,
    autoLayout,
    removeSelected,
    updateEdges
  }
}
