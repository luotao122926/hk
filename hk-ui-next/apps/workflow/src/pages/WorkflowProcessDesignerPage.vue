<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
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
  type WorkflowBusinessType,
  type WorkflowFormField,
  type WorkflowFormVersion,
  type WorkflowProcessModel,
  type WorkflowProcessNode,
  type WorkflowProcessVersion
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import WorkflowNodePalette from '../components/process/WorkflowNodePalette.vue'
import WorkflowNodePropertyPanel from '../components/process/WorkflowNodePropertyPanel.vue'
import WorkflowProcessCanvas from '../components/process/WorkflowProcessCanvas.vue'

const businessTypes = ref<WorkflowBusinessType[]>([])
const businessType = ref('')
const rules = ref<ApprovalRuleDescriptor[]>([])
const formVersions = ref<WorkflowFormVersion[]>([])
const processVersions = ref<WorkflowProcessVersion[]>([])
const draftId = ref<number>()
const draftVersion = ref<number>()
const selectedIndex = ref(1)
const saving = ref(false)
const publishing = ref(false)
const model = ref<WorkflowProcessModel>(initialModel())
const selected = computed({
  get: () => model.value.nodes[selectedIndex.value],
  set: (node: WorkflowProcessNode | undefined) => {
    if (node) model.value.nodes[selectedIndex.value] = node
  }
})
const formFields = computed<WorkflowFormField[]>(() => {
  const version = formVersions.value.find(item => item.versionStatus === 'DRAFT')
    || formVersions.value.find(item => item.id === businessTypes.value.find(binding => binding.businessType === businessType.value)?.currentFormVersionId)
  if (!version) return []
  try { return (JSON.parse(version.formSchemaJson).fields || []) as WorkflowFormField[] } catch { return [] }
})

function initialModel(): WorkflowProcessModel {
  return {
    businessType: businessType.value,
    nodes: [
      {nodeId: 'start', nodeType: 'START', label: '发起申请'},
      {
        nodeId: 'approval1', nodeType: 'APPROVAL', label: '审批', assigneeRuleCode: 'SPECIFIED_USERS',
        assigneeRuleParams: {userIds: []}, assigneeDisplay: '指定人员', allowedActions: ['APPROVE', 'REJECT_END'],
        fieldPermissions: {}, notificationPolicy: {onEnter: true, channels: []}
      },
      {nodeId: 'end', nodeType: 'END', label: '流程结束'}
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
  normalized.nodes = normalized.nodes.map(sourceNode => {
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
    return node
  })
  return normalized
}

function rebuildEdges() {
  model.value.edges = model.value.nodes.slice(0, -1)
    .map((node, index) => ({source: node.nodeId, target: model.value.nodes[index + 1].nodeId}))
}

function addNode(type: WorkflowProcessNode['nodeType']) {
  const endIndex = Math.max(1, model.value.nodes.findIndex(node => node.nodeType === 'END'))
  const sequence = model.value.nodes.length
  const label = type === 'CC' ? '抄送' : type === 'COUNTERSIGN' ? '会签' : '审批'
  const node: WorkflowProcessNode = {
    nodeId: `${type.toLowerCase()}${sequence}`,
    nodeType: type,
    label,
    assigneeRuleCode: 'SPECIFIED_USERS',
    assigneeRuleParams: {userIds: []},
    assigneeDisplay: '指定人员',
    allowedActions: ['APPROVAL', 'COUNTERSIGN'].includes(type) ? ['APPROVE', 'REJECT_END'] : [],
    fieldPermissions: {},
    approvalMode: type === 'COUNTERSIGN' ? 'ALL' : undefined,
    multiInstanceMode: type === 'COUNTERSIGN' ? 'PARALLEL' : undefined,
    notificationPolicy: {onEnter: true, channels: []}
  }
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

async function load() {
  if (!businessType.value) return
  try {
    const [forms, processes] = await Promise.all([
      listWorkflowFormVersions(businessType.value),
      listWorkflowProcessVersions(businessType.value)
    ])
    formVersions.value = forms.data || []
    processVersions.value = processes.data || []
    const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
    if (draft) {
      draftId.value = draft.id
      draftVersion.value = draft.version
      model.value = normalizeModel(JSON.parse(draft.modelJson))
    } else {
      draftId.value = undefined
      draftVersion.value = undefined
      model.value = initialModel()
    }
    model.value.businessType = businessType.value
    selectedIndex.value = Math.min(1, model.value.nodes.length - 1)
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程设计加载失败')
  }
}

async function save() {
  if (saving.value) return
  saving.value = true
  try {
    rebuildEdges()
    const response = await saveWorkflowProcessDraft({
      id: draftId.value,
      businessType: businessType.value,
      modelJson: JSON.stringify(model.value),
      version: draftVersion.value
    })
    draftId.value = response.data.id
    draftVersion.value = response.data.version
    await load()
    await showNotice(`流程草稿 v${response.data.versionNo} 已保存`, {title: '保存成功'})
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程草稿保存失败')
  } finally {
    saving.value = false
  }
}

async function publish() {
  const binding = businessTypes.value.find(item => item.businessType === businessType.value)
  const form = formVersions.value.find(item => item.versionStatus === 'DRAFT')
  const process = processVersions.value.find(item => item.versionStatus === 'DRAFT')
  if (!binding || !form || !process) {
    await showError('联合发布需要同一业务类型的表单草稿和流程草稿')
    return
  }
  publishing.value = true
  try {
    await publishWorkflowDesign({
      businessType: businessType.value,
      formVersionId: form.id,
      processVersionId: process.id,
      businessVersion: binding.version,
      formVersion: form.version,
      processVersion: process.version,
      currentFormVersionId: binding.currentFormVersionId,
      currentProcessVersionId: binding.currentProcessVersionId
    })
    const refreshed = await listWorkflowBusinessTypes({businessType: businessType.value, pageSize: 1})
    if (refreshed.rows[0]) Object.assign(binding, refreshed.rows[0])
    await load()
    await showNotice('表单和流程已联合发布', {title: '发布成功'})
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '联合发布失败')
  } finally {
    publishing.value = false
  }
}

onMounted(async () => {
  try {
    const [bindings, catalog] = await Promise.all([
      listWorkflowBusinessTypes({pageSize: 200}),
      listApprovalRules()
    ])
    businessTypes.value = bindings.rows || []
    rules.value = catalog.data || []
    businessType.value = businessTypes.value[0]?.businessType || ''
    await load()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程设计初始化失败')
  }
})
</script>

<template>
  <section class="workflow-page">
    <header class="workflow-page-header">
      <div><h1>流程设计</h1><p>{{ businessTypes.find(item => item.businessType === businessType)?.businessName || '请选择业务类型' }}</p></div>
      <div class="workflow-toolbar">
        <select v-model="businessType" class="workflow-select" @change="load"><option v-for="item in businessTypes" :key="item.id" :value="item.businessType">{{ item.businessName }}</option></select>
        <SystemButton :disabled="saving || !businessType" variant="secondary" @click="save">{{ saving ? '保存中...' : '保存草稿' }}</SystemButton>
        <SystemButton :disabled="publishing || !draftId" variant="primary" @click="publish">{{ publishing ? '发布中...' : '联合发布' }}</SystemButton>
      </div>
    </header>
    <div class="workflow-process-designer">
      <WorkflowNodePalette @add="addNode"/>
      <WorkflowProcessCanvas :edges="model.edges" :nodes="model.nodes" :rules="rules" :selected-index="selectedIndex" @select="selectedIndex = $event"/>
      <WorkflowNodePropertyPanel v-model:node="selected" :fields="formFields" :rules="rules" @remove="removeSelected"/>
    </div>
  </section>
</template>

<style scoped>
.workflow-process-designer { display: grid; grid-template-columns: minmax(180px, 220px) minmax(360px, 1fr) minmax(290px, 360px); gap: 12px; align-items: start; }
@media (max-width: 1100px) { .workflow-process-designer { grid-template-columns: 210px minmax(0, 1fr); } .workflow-process-designer > :last-child { grid-column: 1 / -1; } }
@media (max-width: 720px) { .workflow-process-designer { grid-template-columns: 1fr; } .workflow-process-designer > :last-child { grid-column: auto; } }
</style>
