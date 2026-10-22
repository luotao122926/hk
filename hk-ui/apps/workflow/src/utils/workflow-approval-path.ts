import type {WorkflowApprovalPath} from '@hk/core'

export interface WorkflowApprovalNodeProgress {
    state: WorkflowApprovalPath['nodes'][number]['state']
    label: string
    participants: string
}

const stateLabels: Record<WorkflowApprovalPath['nodes'][number]['state'], string> = {
    WAITING: '待审批',
    CURRENT: '审批中',
    VISITED: '已处理'
}

export function approvalPathProgress(path?: WorkflowApprovalPath): Record<string, WorkflowApprovalNodeProgress> {
    return Object.fromEntries((path?.nodes || []).map(node => [node.nodeId, {
        state: node.state,
        label: stateLabels[node.state],
        participants: (node.participants || []).join('、')
    }]))
}
