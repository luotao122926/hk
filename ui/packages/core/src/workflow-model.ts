import type {DataType} from './common-enums'
import type {SystemAuditFields} from './system-api-model'
import type {ApiDataSourceParam, ColumnDataType} from './system-resource-api'

export type WorkflowApplicationStatus = 'APPROVING' | 'RETURNED' | 'APPROVED' | 'REJECTED'

/** 工作流标识保留接口字符串；number 仅兼容旧接口的安全整数标识。 */
export type WorkflowId = string | number

export interface WorkflowDefinitionContext {
    businessType: string
    definitionName: string
    definitionCode: string
    icon?: string
    id: WorkflowId
    version?: number
    extensionService?: string
}

export interface WorkflowBusinessDefinition extends WorkflowDefinitionContext, SystemAuditFields {
    id: WorkflowId
    extensionService: string
    titleField?: string
    status: string
    version: number
}

export type WorkflowFieldComponent =
    | 'input' | 'text' | 'textarea' | 'description'
    | 'number' | 'currency' | 'radio' | 'checkbox' | 'select'
    | 'switch' | 'date' | 'datetime' | 'date-range' | 'datetime-range'
    | 'user' | 'users' | 'department' | 'departments'

export type WorkflowDataFieldCapabilities = Record<string, WorkflowFieldComponent[]>

/** 工作流业务字段契约，用于流程条件、字段权限和业务详情渲染。 */
export interface WorkflowDataField {
    key: string
    label: string
    dataType: ColumnDataType
    component: WorkflowFieldComponent
    required?: boolean
    dataSource?: string
    dataSourceParams?: ApiDataSourceParam[]
    placeholder?: string
    orderNum?: number
    props?: {
        minLength?: number
        maxLength?: number
        min?: number
        max?: number
        scale?: number
        [key: string]: unknown
    }
    display?: {
        formatter?: 'currency' | 'date' | 'datetime' | string
        emptyText?: string
    }
}

/** 流程条件与字段权限面板使用的扁平字段描述。 */
export interface WorkflowConditionField {
    key: string
    label: string
    dataType: string
    component: WorkflowFieldComponent
    dataSource?: string
    props?: WorkflowDataField['props']
}

export interface WorkflowProcessNode {
    nodeId: string
    nodeType: 'START' | 'APPROVAL' | 'COUNTERSIGN' | 'CONDITION' | 'PARALLEL' | 'CC' | 'END'
    label: string
    /** 设计器画布坐标；旧版模型缺失时由前端自动补齐。 */
    position?: {
        x: number
        y: number
    }
    /** 分支编排角色；条件卡片是单入单出的透明网关。 */
    gatewayRole?: 'SPLIT' | 'JOIN' | 'ROUTE'
    /** 分支结构的汇合节点编码。 */
    joinNodeId?: string
    /** 条件卡片所属的分支节点编码。 */
    branchOwnerId?: string
    branchEdgeId?: string
    assigneeRuleCode?: string
    assigneeRuleParams?: Record<string, unknown>
    assigneeDisplay?: string
    allowedActions?: string[]
    /** 仅用于读取旧版草稿，保存时会移除。 */
    businessApprovalValidation?: boolean
    fieldPermissions?: Record<string, string>
    multiInstanceMode?: 'PARALLEL' | 'SEQUENTIAL'
    approvalMode?: 'ALL' | 'ANY'
    notificationPolicy?: {
        onEnter?: boolean
        channels?: string[]
    }
}

export interface WorkflowProcessEdge {
    id?: string
    source: string
    target: string
    label?: string
    conditionExpression?: string
    condition?: WorkflowBranchCondition
    defaultFlow?: boolean
}

export interface WorkflowBranchCondition {
    field: string
    operator: 'EQ' | 'NE' | 'GT' | 'GTE' | 'LT' | 'LTE' | 'CONTAINS' | 'NOT_CONTAINS'
    value: unknown
}

export interface WorkflowProcessModel {
    businessType: string
    fields: WorkflowFieldDefinition[]
    detailPageCode?: string
    startPageCode?: string
    nodes: WorkflowProcessNode[]
    edges: WorkflowProcessEdge[]
}

export interface WorkflowProcessVersion extends SystemAuditFields {
    id: WorkflowId
    definitionId: WorkflowId
    definitionCode?: string
    definitionName?: string
    icon?: string
    businessType?: string
    extensionService?: string
    titleField?: string
    versionNo: number
    versionStatus: string
    modelJson: string
    bpmnXml?: string
    version: number
    publishedBy?: string
    publishedAt?: string
    createTime?: string
}

export interface ApprovalRuleDescriptor {
    code: string
    name: string
    supportedNodes: string[]
    parameterSchema: Record<string, string>
}

export interface WorkflowApplicationListItem {
    applicationId: string
    businessType: string
    businessId: string
    title: string
    status: WorkflowApplicationStatus
    applicantName?: string
    submittedAt: string
    finishedAt?: string
    version: number
}

export interface WorkflowTaskListItem {
    taskId: string
    applicationId: string
    nodeCode: string
    taskName: string
    businessType: string
    businessId: string
    title: string
    applicantName?: string
    status: WorkflowApplicationStatus
    assignee?: string
    assigneeName?: string
    startedAt: string
    completedAt?: string
    applicationVersion: number
}

export interface WorkflowOutboxEvent extends SystemAuditFields {
    id: number
    applicationId: number
    eventId: string
    eventType: string
    seq: number
    targetService: string
    status: string
    retryCount: number
    lastError?: string
    deliveredAt?: string
    createTime: string
}

export interface WorkflowApplicationDetail extends WorkflowApplicationListItem {
    applicantId: string
    applicantDeptId?: string
    processVersionId: number
    processVersionNo: number
    fields: WorkflowDataNode[]
    detailPageCode?: string
    data: Record<string, unknown>
    displayData: Record<string, unknown>
    fieldPermissions: Record<string, string>
    currentTasks: Array<{ taskId: string; nodeCode: string; assignee?: string; assigneeName?: string }>
    timeline: Array<{
        action: string;
        taskId?: string;
        nodeCode?: string;
        comment?: string;
        operatorName?: string;
        occurredAt: string
    }>
    availableActions: string[]
    actionableTaskId?: string
    approvalPath: WorkflowApprovalPath
}

export interface WorkflowApprovalPath {
    nodes: Array<{
        nodeId: string
        label: string
        approvalType: string
        state: 'WAITING' | 'CURRENT' | 'VISITED'
        participants: string[]
    }>
}

/** 业务对象注解采集的中立字段契约。 */
export interface WorkflowFieldDefinition {
    key: string
    label: string
    dataType: `${DataType.STRING | DataType.NUMBER | DataType.BOOLEAN | DataType.DATE | DataType.DATETIME}` | 'OBJECT' | 'DATASET'
    displayType: 'TEXT' | 'MONEY' | 'TAG' | 'IMAGE' | 'FILE' | 'TABLE'
    sourceType: 'NONE' | 'ENUM' | 'DICT' | 'BUSINESS'
    sourceKey: string
    multiple: boolean
    required: boolean
    conditionEnabled: boolean
    format: string
    orderNum: number
    options: Array<{ value: string; label: string }>
    children: WorkflowFieldDefinition[]
}

/** 从申请字段表读取的父子数据树。 */
export interface WorkflowDataNode {
    field: WorkflowFieldDefinition
    nodeType: 'FIELD' | 'OBJECT' | 'DATASET' | 'ROW'
    storageValue: unknown
    displayValue: unknown
    children: WorkflowDataNode[]
}
