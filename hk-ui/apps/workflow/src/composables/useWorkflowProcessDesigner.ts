import {computed, ref, shallowRef} from 'vue'
import {
    type ApprovalRuleDescriptor,
    getWorkflowDataFields,
    listApprovalRules,
    listWorkflowProcessVersions,
    publishWorkflowDesign,
    saveWorkflowProcessDraft,
    showError,
    showNotice,
    type WorkflowDefinitionContext,
    type WorkflowProcessModel,
    type WorkflowProcessNode,
    type WorkflowProcessVersion
} from '@hk/core'
import {appendBranch, insertProcessNode, layoutProcess, removeProcessNode} from '../utils/workflow-process-graph'
import {useWorkflowEnumOptions} from './useWorkflowEnumOptions'
import {workflowConditionFields} from '../utils/workflow-data-fields'

function createInitialModel(businessType = ''): WorkflowProcessModel {
    const model: WorkflowProcessModel = {
        businessType,
        fields: [],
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
    if (!source || !Array.isArray(source.nodes) || !Array.isArray(source.edges)) {
        throw new Error('流程模型必须包含节点和连线列表')
    }
    if (source.fields != null && !Array.isArray(source.fields)) {
        throw new Error('流程模型的业务字段必须为列表')
    }
    const normalized = structuredClone(source)
    normalized.fields = normalized.fields || []
    normalized.nodes = normalized.nodes.map((sourceNode, index) => {
        const node = sourceNode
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
    const processVersions = ref<WorkflowProcessVersion[]>([])
    const draftId = shallowRef<WorkflowProcessVersion['id']>()
    const draftVersion = shallowRef<number>()
    const selectedVersion = shallowRef<WorkflowProcessVersion>()
    const selectedIndex = shallowRef(1)
    const loading = shallowRef(false)
    const loadFailed = shallowRef(false)
    const saving = shallowRef(false)
    const publishing = shallowRef(false)
    const model = ref<WorkflowProcessModel>(createInitialModel())
    const readOnly = computed(() => selectedVersion.value?.versionStatus === 'SUPERSEDED')
    const isPublished = computed(() => selectedVersion.value?.versionStatus === 'PUBLISHED')

    const selected = computed({
        get: () => model.value.nodes[selectedIndex.value],
        set: (node: WorkflowProcessNode | undefined) => {
            if (node && !readOnly.value) {
                model.value.nodes[selectedIndex.value] = node
            }
        }
    })
    const formFields = computed(() => workflowConditionFields(model.value.fields))
    const currentVersionLabel = computed(() => {
        const version = selectedVersion.value
        return version ? `v${version.versionNo} · ${getVersionStatusLabel(version.versionStatus)}` : '新流程'
    })

    function updateEdges(edges: WorkflowProcessModel['edges']) {
        if (readOnly.value) {
            return
        }
        model.value.edges = edges
    }

    function addNode(type: WorkflowProcessNode['nodeType'], position?: NonNullable<WorkflowProcessNode['position']>) {
        if (readOnly.value) {
            return
        }
        const selectedNode = selected.value
        let edgeIndex = selectedNode ? model.value.edges.findIndex(edge => edge.source === selectedNode.nodeId) : -1
        if (edgeIndex < 0) {
            edgeIndex = model.value.edges.findIndex(edge => model.value.nodes.some(node => node.nodeId === edge.target && node.nodeType === 'END'))
        }
        insertNode(edgeIndex, type)
        if (position && selected.value && !['CONDITION', 'PARALLEL'].includes(type)) {
            selected.value.position = position
        }
    }

    function insertNode(edgeIndex: number, type: WorkflowProcessNode['nodeType'], label?: string) {
        if (readOnly.value) {
            return
        }
        const id = insertProcessNode(model.value, edgeIndex, type, label)
        if (id) {
            selectedIndex.value = model.value.nodes.findIndex(node => node.nodeId === id)
        }
    }

    function addBranch(splitId: string) {
        if (readOnly.value) {
            return
        }
        const id = appendBranch(model.value, splitId)
        layoutProcess(model.value)
        if (id) {
            selectedIndex.value = model.value.nodes.findIndex(node => node.nodeId === id)
        }
    }

    function autoLayout() {
        if (!readOnly.value) {
            layoutProcess(model.value)
        }
    }

    async function removeSelected() {
        if (readOnly.value || !selected.value) {
            return
        }
        try {
            if (removeProcessNode(model.value, selected.value.nodeId)) {
                selectedIndex.value = 0
            }
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '节点删除失败')
        }
    }

    function applyVersion(version?: WorkflowProcessVersion) {
        const nextModel = version ? normalizeModel(JSON.parse(version.modelJson)) : createInitialModel(business.value?.businessType)
        nextModel.businessType = business.value?.businessType || ''
        selectedVersion.value = version
        draftId.value = version?.id
        draftVersion.value = version?.version
        model.value = nextModel
        selectedIndex.value = Math.min(1, Math.max(0, model.value.nodes.length - 1))
    }

    function createDraftFromSelected() {
        const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
        if (draft) {
            applyVersion(draft)
        } else {
            selectedVersion.value = undefined
            draftId.value = undefined
            draftVersion.value = undefined
        }
    }

    async function loadWorkspace(nextBusiness: WorkflowDefinitionContext, startNew = false, initialVersionNo?: number) {
        business.value = {...nextBusiness}
        loading.value = true
        loadFailed.value = false
        try {
            const [processes, catalog] = await Promise.all([
                listWorkflowProcessVersions(nextBusiness.id, nextBusiness.definitionCode),
                listApprovalRules()
            ])
            processVersions.value = processes.data || []
            rules.value = catalog.data || []
            const draft = processVersions.value.find(item => item.versionStatus === 'DRAFT')
            const published = processVersions.value.find(item => item.versionStatus === 'PUBLISHED')
            const source = initialVersionNo != null
                ? processVersions.value.find(item => item.versionNo === initialVersionNo)
                : draft || published
            if (initialVersionNo != null && !source) {
                throw new Error('流程版本不存在，请刷新列表后重试')
            }
            applyVersion(source)
            if (startNew) {
                createDraftFromSelected()
            }
            if (!source && nextBusiness.extensionService) {
                await refreshFields()
            }
        } catch (cause) {
            loadFailed.value = true
            void showError(cause instanceof Error ? cause.message : '流程设计加载失败')
        } finally {
            loading.value = false
        }
    }

    async function save(notify = true) {
        if (readOnly.value) {
            return
        }
        if (!business.value || loading.value || loadFailed.value || saving.value) {
            return
        }
        saving.value = true
        try {
            const response = await saveWorkflowProcessDraft({
                id: draftId.value,
                definitionId: business.value.id,
                definitionCode: business.value.definitionCode,
                versionNo: selectedVersion.value?.versionNo,
                modelJson: JSON.stringify(model.value),
                version: draftVersion.value
            })
            draftId.value = response.data.id
            draftVersion.value = response.data.version
            await loadWorkspace(business.value, false, response.data.versionNo)
            if (notify) {
                await showNotice(`流程草稿 v${response.data.versionNo} 已保存`, {title: '保存成功'})
            }
            return response.data
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '流程草稿保存失败')
        } finally {
            saving.value = false
        }
    }

    async function publish() {
        if (loading.value || loadFailed.value || publishing.value || saving.value || readOnly.value) {
            return
        }
        const currentBusiness = business.value
        if (!currentBusiness) {
            return
        }
        publishing.value = true
        try {
            const process = await save(false)
            if (!process) {
                return
            }
            await publishWorkflowDesign({
                processVersionId: process.id,
                definitionCode: currentBusiness.definitionCode,
                versionNo: process.versionNo,
                processVersion: process.version
            })
            await loadWorkspace(currentBusiness, false, process.versionNo)
            await showNotice('流程版本已发布', {title: '发布成功'})
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '流程版本发布失败')
        } finally {
            publishing.value = false
        }
    }

    async function refreshFields() {
        if (readOnly.value || !business.value?.extensionService) {
            return
        }
        loading.value = true
        try {
            model.value.fields = await getWorkflowDataFields(business.value.extensionService, business.value.businessType)
        } catch (cause) {
            void showError(cause instanceof Error ? cause.message : '业务字段加载失败')
        } finally {
            loading.value = false
        }
    }

    return {
        refreshFields,
        rules,
        model,
        selected,
        formFields,
        draftId,
        selectedIndex,
        currentVersionLabel,
        loading,
        loadFailed,
        saving,
        publishing,
        readOnly,
        isPublished,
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
