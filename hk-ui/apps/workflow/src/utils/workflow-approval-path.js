const stateLabels = {
    WAITING: '待审批',
    CURRENT: '审批中',
    VISITED: '已处理'
};
export function approvalPathProgress(path) {
    return Object.fromEntries((path?.nodes || []).map(node => [node.nodeId, {
            state: node.state,
            label: stateLabels[node.state],
            participants: (node.participants || []).join('、')
        }]));
}
