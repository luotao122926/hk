import {computed, ref, shallowRef} from 'vue'
import {
  listApprovalRules,
  listWorkflowBusinessTypes,
  listWorkflowFormVersions,
  listWorkflowProcessVersions,
  publishWorkflowDesign,
  saveWorkflowProcessDraft,
  showError,
  showNotice,
  type ApprovalRuleDescriptor,
  type WorkflowDesignBusinessContext,
  type WorkflowFormField,
  type WorkflowFormVersion,
  type WorkflowProcessModel,
  type WorkflowProcessNode,
  type WorkflowProcessVersion
} from '@hk/core'

function createInitialModel(businessType = ''): WorkflowProcessModel {
  return {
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
        allowedActions: ['APPROVE', 'REJECT_END'],
        fieldPermissions: {},
        notificationPolicy: {onEnter: true, channels: []},
        position: {x: 270, y: 42}
      },
      {nodeId: 'end', nodeType: 'END', label: '流程结束', position: {x: 500, y: 42}}
    ],
    edges: [{source: 'start', target: 'approval1'}, {source: 'approval1', target: 'end'}]
  }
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
      || (['APPROVAL', 'COUNTERSIGN'].includes(node.nodeType) ? ['APPROVE', 'REJECT_END'] : [])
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
  const business = shallowRef<WorkflowDesignBusinessContext | null>(null)
  const rules = ref<ApprovalRuleDescriptor[]>([])
  const formVersions = ref<WorkflowFormVersion[]>([])
  const processVersions = ref<WorkflowProcessVersion[]>([])
  const draftId = shallowRef<number>()
  const draftVersion = shallowRef<number>()
  const selectedIndex = shallowRef(1)
  const loading = shallowRef(false)
  const saving = shallowRef(false)
  const publishing = shallowRef(false)
  const model = ref<WorkflowProcessModel>(createInitialModel())

  const selected = computed({
    get: () => model.value.nodes[selectedIndex.value],
    set: (node: WorkflowProcessNode | undefined) => {
      if (node) model.value.nodes[selectedIndex.value] = node
    }
  })
  const formFields = computed<WorkflowFormField[]>(() => {
    const version = formVersions.value.find(item => item.versionStatus === 'DRAFT')
      || formVersions.value.find(item => item.id === business.value?.currentFormVersionId)
    if (!version) return []
    try {
      return (JSON.parse(version.formSchemaJson).fields || []) as WorkflowFormField[]
    } catch {
      return []
    }
  })
  const currentVersionLabel = computed(() => {
    const draft = processVersions.value.find(item => item.id === draftId.value)
    if (draft) return `草稿 v${draft.versionNo}`
    const published = processVersions.value.find(item => item.id === business.value?.currentProcessVersionId)
    return published ? `基于已发布 v${published.versionNo}` : '新流程'
  })

  function rebuildEdges() {
    model.value.edges = model.value.nodes.slice(0, -1)
      .map((node, index) => ({source: node.nodeId, target: model.value.nodes[index + 1].nodeId}))
  }

  function updateEdges(edges: WorkflowProcessModel['edges']) {
    model.value.edges = edges
  }

  function addNode(type: WorkflowProcessNode['nodeType'], position?: NonNullable<WorkflowProcessNode['position']>) {
    const endIndex = Math.max(1, model.value.nodes.findIndex(node => node.nodeType === 'END'))
    let sequence = model.value.nodes.length
    while (model.value.nodes.some(node => node.nodeId === `${type.toLowerCase()}${sequence}`)) sequence += 1
    const labels: Partial<Record<WorkflowProcessNode['nodeType'], string>> = {
      APPROVAL: '审批',
      COUNTERSIGN: '会签',
      CC: '抄送',
      CONDITION: '条件分支',
      PARALLEL: '并行分支'
    }
    const node: WorkflowProcessNode = {
      nodeId: `${type.toLowerCase()}${sequence}`,
      nodeType: type,
      label: labels[type] || type,
      assigneeRuleCode: ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(type) ? 'SPECIFIED_USERS' : undefined,
      assigneeRuleParams: ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(type) ? {userIds: []} : undefined,
      assigneeDisplay: ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(type) ? '指定人员' : undefined,
      allowedActions: ['APPROVAL', 'COUNTERSIGN'].includes(type) ? ['APPROVE', 'REJECT_END'] : [],
      fieldPermissions: {},
      approvalMode: type === 'COUNTERSIGN' ? 'ALL' : undefined,
      multiInstanceMode: type === 'COUNTERSIGN' ? 'PARALLEL' : undefined,
      notificationPolicy: {onEnter: true, channels: []}
    }
    node.position = position || {x: 40 + (sequence % 3) * 230, y: 42 + Math.floor(sequence / 3) * 150}
    model.value.nodes.splice(endIndex, 0, node)
    selectedIndex.value = endIndex
    rebuildEdges()
  }

  function removeSelected() {
    const node = selected.value
    if (!node || ['START', 'END'].includes(node.nodeType)) return
    model.value.nodes.splice(selectedIndex.value, 1)
    selectedIndex.value = Math.max(0, selectedIndex.value - 1)
    rebuildEdges()
  }

  async function loadWorkspace(nextBusiness: WorkflowDesignBusinessContext, startNew = false) {
    business.value = {...nextBusiness}
    loading.value = true
    try {
      const [forms, processes, catalog] = await Promise.all([
        listWorkflowFormVersions(nextBusiness.businessType),
        listWorkflowProcessVersions(nextBusiness.businessType),
        listApprovalRules()
      ])
      formVersions.value = forms.data || []
      processVersions.value = processes.data || []
      rules.value = catalog.data || []
      const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
      const published = processVersions.value.find(item => item.id === nextBusiness.currentProcessVersionId)
        || processVersions.value.find(item => item.versionStatus === 'PUBLISHED')
      const source = draft || (startNew ? undefined : published)
      draftId.value = draft?.id
      draftVersion.value = draft?.version
      model.value = source ? normalizeModel(JSON.parse(source.modelJson)) : createInitialModel(nextBusiness.businessType)
      model.value.businessType = nextBusiness.businessType
      selectedIndex.value = Math.min(1, Math.max(0, model.value.nodes.length - 1))
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程设计加载失败')
    } finally {
      loading.value = false
    }
  }

  async function save() {
    if (!business.value || saving.value) return
    saving.value = true
    try {
      const response = await saveWorkflowProcessDraft({
        id: draftId.value,
        businessType: business.value.businessType,
        modelJson: JSON.stringify(model.value),
        version: draftVersion.value
      })
      draftId.value = response.data.id
      draftVersion.value = response.data.version
      await loadWorkspace(business.value)
      await showNotice(`流程草稿 v${response.data.versionNo} 已保存`, {title: '保存成功'})
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '流程草稿保存失败')
    } finally {
      saving.value = false
    }
  }

  async function publish() {
    const currentBusiness = business.value
    const form = formVersions.value.find(item => item.versionStatus === 'DRAFT')
    const process = processVersions.value.find(item => item.versionStatus === 'DRAFT')
    if (!currentBusiness || !form || !process) {
      await showError('联合发布需要同一业务类型的表单草稿和流程草稿')
      return
    }
    if (currentBusiness.version == null) {
      await showError('联合发布前请先在流程定义中保存该业务类型')
      return
    }
    publishing.value = true
    try {
      await publishWorkflowDesign({
        businessType: currentBusiness.businessType,
        formVersionId: form.id,
        processVersionId: process.id,
        businessVersion: currentBusiness.version,
        formVersion: form.version,
        processVersion: process.version,
        currentFormVersionId: currentBusiness.currentFormVersionId,
        currentProcessVersionId: currentBusiness.currentProcessVersionId
      })
      const refreshed = await listWorkflowBusinessTypes({businessType: currentBusiness.businessType, pageNum: 1, pageSize: 1})
      await loadWorkspace(refreshed.rows[0] || currentBusiness)
      await showNotice('表单和流程已联合发布', {title: '发布成功'})
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '联合发布失败')
    } finally {
      publishing.value = false
    }
  }

  return {
    rules,
    model,
    selected,
    formFields,
    draftId,
    selectedIndex,
    currentVersionLabel,
    loading,
    saving,
    publishing,
    loadWorkspace,
    save,
    publish,
    addNode,
    removeSelected,
    updateEdges
  }
}
