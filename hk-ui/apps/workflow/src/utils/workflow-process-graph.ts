import type {WorkflowProcessEdge, WorkflowProcessModel, WorkflowProcessNode} from '@hk/core'

export const PROCESS_CARD_WIDTH = 200
export const PROCESS_CARD_HEIGHT = 84
const LANE_WIDTH = 264
const GAP = 72

export function nodeHeight(node: WorkflowProcessNode) {
    return node.gatewayRole === 'SPLIT' ? 36 : node.gatewayRole === 'JOIN' ? 20 : PROCESS_CARD_HEIGHT
}

function uniqueId(model: WorkflowProcessModel, prefix: string) {
    let index = model.nodes.length + 1
    while (model.nodes.some(node => node.nodeId === `${prefix}${index}`)) {
        index++
    }
    return `${prefix}${index}`
}

function createNode(model: WorkflowProcessModel, type: WorkflowProcessNode['nodeType'], label?: string): WorkflowProcessNode {
    const personnel = ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(type)
    const labels: Partial<Record<WorkflowProcessNode['nodeType'], string>> = {
        APPROVAL: '审批人',
        COUNTERSIGN: '会签',
        CC: '抄送人',
        CONDITION: '条件分支',
        PARALLEL: '并行分支'
    }
    return {
        nodeId: uniqueId(model, type.toLowerCase()), nodeType: type,
        label: label || labels[type] || type,
        assigneeRuleCode: personnel ? 'SPECIFIED_USERS' : undefined,
        assigneeRuleParams: personnel ? {userIds: []} : undefined,
        assigneeDisplay: personnel ? '指定人员' : undefined,
        allowedActions: ['APPROVAL', 'COUNTERSIGN'].includes(type) ? ['APPROVE', 'REJECT_END', 'TRANSFER'] : [],
        fieldPermissions: {}, approvalMode: type === 'COUNTERSIGN' ? 'ALL' : undefined,
        multiInstanceMode: type === 'COUNTERSIGN' ? 'PARALLEL' : undefined,
        notificationPolicy: {onEnter: true, channels: []}
    }
}

/** 在指定连线插入节点；分支条件始终留在分支出口，不迁移到普通节点。 */
export function insertProcessNode(model: WorkflowProcessModel, edgeIndex: number,
                                  type: WorkflowProcessNode['nodeType'], label?: string) {
    const edge = model.edges[edgeIndex]
    if (!edge) {
        return undefined
    }
    const node = createNode(model, type, label)
    model.nodes.push(node)
    model.edges[edgeIndex] = {...edge, target: node.nodeId}
    if (['CONDITION', 'PARALLEL'].includes(type)) {
        node.gatewayRole = 'SPLIT'
        const join = createNode(model, type, '分支汇合')
        join.gatewayRole = 'JOIN'
        model.nodes.push(join)
        node.joinNodeId = join.nodeId
        model.edges.push({source: join.nodeId, target: edge.target})
        const count = type === 'CONDITION' ? 3 : 2
        for (let index = 0; index < count; index++) {
            appendBranch(model, node.nodeId, type === 'CONDITION' && index === count - 1)
        }
    } else {
        model.edges.push({source: node.nodeId, target: edge.target})
    }
    layoutProcess(model)
    return node.nodeId
}

/** 新增条件分支，默认条件保持在末尾，优先级与出口连线顺序一致。 */
export function appendBranch(model: WorkflowProcessModel, splitId: string, defaultFlow = false) {
    const split = model.nodes.find(node => node.nodeId === splitId)
    if (!split?.joinNodeId || !model.nodes.some(node => node.nodeId === split.joinNodeId)) {
        return undefined
    }
    const routes = model.edges.filter(edge => edge.source === splitId)
    const label = defaultFlow ? '默认条件' : `${split.nodeType === 'PARALLEL' ? '并行路径' : '条件'}${routes.filter(edge => !edge.defaultFlow).length + 1}`
    const route = createNode(model, split.nodeType, label)
    route.gatewayRole = 'ROUTE'
    route.branchOwnerId = splitId
    route.branchEdgeId = `branch_${route.nodeId}`
    model.nodes.push(route)
    const defaultIndex = model.edges.findIndex(edge => edge.source === splitId && edge.defaultFlow)
    const edge: WorkflowProcessEdge = {
        id: route.branchEdgeId,
        source: splitId,
        target: route.nodeId,
        label,
        defaultFlow: defaultFlow || undefined
    }
    if (defaultIndex >= 0) {
        model.edges.splice(defaultIndex, 0, edge)
    } else {
        model.edges.push(edge)
    }
    model.edges.push({source: route.nodeId, target: split.joinNodeId})
    return route.nodeId
}

function collectUntil(model: WorkflowProcessModel, start: string, stop: string, collected = new Set<string>()) {
    if (start === stop || collected.has(start)) {
        return collected
    }
    collected.add(start)
    for (const edge of model.edges.filter(edge => edge.source === start)) {
        collectUntil(model, edge.target, stop, collected)
    }
    return collected
}

/** 删除分支时连同内部路径移除并接回下游，禁止留下悬空网关。 */
export function removeProcessNode(model: WorkflowProcessModel, nodeId: string) {
    const node = model.nodes.find(item => item.nodeId === nodeId)
    if (!node || ['START', 'END'].includes(node.nodeType) || node.gatewayRole === 'JOIN') {
        return false
    }
    let removed = new Set([nodeId])
    let incoming = model.edges.filter(edge => edge.target === nodeId)
    let outgoing = model.edges.filter(edge => edge.source === nodeId)
    if (node.gatewayRole === 'ROUTE') {
        const split = model.nodes.find(item => item.nodeId === node.branchOwnerId)
        if (!split?.joinNodeId || model.edges.filter(edge => edge.source === split.nodeId).length <= 2) {
            throw new Error('分支至少保留两条路径')
        }
        const branchEdge = model.edges.find(edge => edge.id === node.branchEdgeId)
        removed = collectUntil(model, branchEdge?.target || nodeId, split.joinNodeId)
        incoming = []
        outgoing = []
    } else if (node.gatewayRole === 'SPLIT' && node.joinNodeId) {
        removed = collectUntil(model, nodeId, node.joinNodeId)
        removed.add(node.joinNodeId)
        outgoing = model.edges.filter(edge => edge.source === node.joinNodeId)
    }
    model.edges = model.edges.filter(edge => !removed.has(edge.source) && !removed.has(edge.target))
    if (outgoing.length === 1 && !outgoing[0].condition && !outgoing[0].defaultFlow) {
        for (const edge of incoming) {
            if (!model.edges.some(item => item.source === edge.source && item.target === outgoing[0].target)) {
                model.edges.push({...edge, target: outgoing[0].target})
            }
        }
    }
    model.nodes = model.nodes.filter(item => !removed.has(item.nodeId))
    layoutProcess(model)
    return true
}

/** 根据嵌套分支宽度自上而下排版；旧版自由连线仍保留所有节点。 */
export function layoutProcess(model: WorkflowProcessModel) {
    const nodes = new Map(model.nodes.map(node => [node.nodeId, node]))
    const outgoing = (id: string) => model.edges.filter(edge => edge.source === id)
    const widths = new Map<string, number>()

    function measure(id: string, stop?: string, visiting = new Set<string>()): number {
        if (id === stop || visiting.has(id)) {
            return LANE_WIDTH
        }
        const key = `${id}:${stop || ''}`
        if (widths.has(key)) {
            return widths.get(key)!
        }
        const node = nodes.get(id)
        if (!node) {
            return LANE_WIDTH
        }
        const nextVisited = new Set(visiting).add(id)
        const edges = outgoing(id)
        const own = node.gatewayRole === 'SPLIT'
            ? edges.reduce((sum, edge) => sum + measure(edge.target, node.joinNodeId, nextVisited), 0)
            : edges.length === 1 ? measure(edges[0].target, stop, nextVisited) : Math.max(1, edges.length) * LANE_WIDTH
        const width = node.gatewayRole === 'SPLIT' && node.joinNodeId
            ? Math.max(own, measure(node.joinNodeId, stop, nextVisited)) : Math.max(LANE_WIDTH, own)
        widths.set(key, width)
        return width
    }

    const placed = new Set<string>()

    function place(id: string, center: number, top: number, stop?: string): number {
        if (id === stop || placed.has(id)) {
            return top
        }
        const node = nodes.get(id)
        if (!node) {
            return top
        }
        placed.add(id)
        node.position = {x: center - PROCESS_CARD_WIDTH / 2, y: top}
        let bottom = top + nodeHeight(node) + GAP
        const edges = outgoing(id)
        if (node.gatewayRole === 'SPLIT' && node.joinNodeId) {
            const laneWidths = edges.map(edge => measure(edge.target, node.joinNodeId))
            let left = center - laneWidths.reduce((sum, width) => sum + width, 0) / 2
            for (let index = 0; index < edges.length; index++) {
                bottom = Math.max(bottom, place(edges[index].target, left + laneWidths[index] / 2, top + nodeHeight(node) + GAP, node.joinNodeId))
                left += laneWidths[index]
            }
            return place(node.joinNodeId, center, bottom, stop)
        }
        if (edges.length === 1) {
            return place(edges[0].target, center, bottom, stop)
        }
        for (let index = 0; index < edges.length; index++) {
            bottom = Math.max(bottom, place(edges[index].target, center + (index - (edges.length - 1) / 2) * LANE_WIDTH, top + nodeHeight(node) + GAP, stop))
        }
        return bottom
    }

    const start = model.nodes.find(node => node.nodeType === 'START')
    if (start) {
        place(start.nodeId, Math.max(LANE_WIDTH, measure(start.nodeId)) / 2 + 48, 40)
    }
    for (const node of model.nodes) {
        if (!placed.has(node.nodeId)) {
            place(node.nodeId, 148 + placed.size * LANE_WIDTH, 40)
        }
    }
}
