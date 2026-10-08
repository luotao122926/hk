export type WorkflowApplicationStatus = 'APPROVING' | 'RETURNED' | 'APPROVED' | 'REJECTED'

export interface WorkflowDesignBusinessContext {
    businessType: string
    businessName: string
    id?: number
    version?: number
    currentFormVersionId?: number
    currentProcessVersionId?: number
}

export interface WorkflowBusinessType extends WorkflowDesignBusinessContext {
    id: number
    formCode: string
    formName: string
    processCode: string
    processName: string
    extensionService: string
    titleField?: string
    status: string
    version: number
    currentFormVersionNo?: number
    currentFormVersionStatus?: string
    currentProcessVersionNo?: number
    currentProcessVersionStatus?: string
}

import type {ApiDataSourceParam, ColumnDataType} from './system-resource-api'

export type WorkflowFieldComponent =
    | 'input' | 'text' | 'textarea' | 'description'
    | 'number' | 'currency' | 'radio' | 'checkbox' | 'select'
    | 'switch' | 'date' | 'datetime' | 'date-range' | 'datetime-range'
    | 'user' | 'users' | 'department' | 'departments'

export type WorkflowFormFieldCapabilities = Record<string, WorkflowFieldComponent[]>

export interface WorkflowFormField {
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

export type WorkflowConditionOperator =
    | 'EQ' | 'NE' | 'GT' | 'GTE' | 'LT' | 'LTE'
    | 'IN' | 'NOT_IN' | 'EMPTY' | 'NOT_EMPTY' | 'AND' | 'OR'

export interface WorkflowFormCondition {
    operator: WorkflowConditionOperator
    field?: string
    value?: unknown
    compareField?: string
    conditions?: WorkflowFormCondition[]
}

export interface WorkflowFormRule {
    code: string
    type: 'REQUIRED_WHEN' | 'VISIBLE_WHEN' | 'ASSERT'
    targetField?: string
    condition: WorkflowFormCondition
    message?: string
}

export interface WorkflowFormSchema {
    schemaVersion?: string
    fields: WorkflowFormField[]
    rules?: WorkflowFormRule[]
}

export interface WorkflowFormLayoutItem {
    key: string
    span: number
}

export interface WorkflowFormLayoutSection {
    columns: number
    items: WorkflowFormLayoutItem[]
}

export interface WorkflowFormLayout {
    fill: WorkflowFormLayoutSection
    detail: WorkflowFormLayoutSection
}

export interface WorkflowFormVersion {
    id: number
    businessType: string
    versionNo: number
    versionStatus: string
    formSchemaJson: string
    layoutJson: string
    version: number
    publishedBy?: string
    publishedAt?: string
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
    conditionExpression?: string
}

export interface WorkflowProcessModel {
    businessType: string
    formVersionId?: number
    nodes: WorkflowProcessNode[]
    edges: WorkflowProcessEdge[]
}

export interface WorkflowProcessVersion {
    id: number
    businessType: string
    versionNo: number
    versionStatus: string
    modelJson: string
    bpmnXml?: string
    version: number
    publishedBy?: string
    publishedAt?: string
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
    startedAt: string
    completedAt?: string
    applicationVersion: number
}

export interface WorkflowOutboxEvent {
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
    formVersionId: number
    formVersionNo: number
    processVersionId: number
    processVersionNo: number
    formSchema: WorkflowFormSchema
    detailLayout: Record<string, unknown>
    data: Record<string, unknown>
    displayData: Record<string, unknown>
    fieldPermissions: Record<string, string>
    currentTasks: Array<{taskId: string; nodeCode: string; assignee?: string}>
    timeline: Array<{action: string; taskId?: string; nodeCode?: string; comment?: string; operatorName?: string; occurredAt: string}>
    availableActions: string[]
}
