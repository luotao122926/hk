import type {WorkflowProcessVersion} from '@hk/core'

export interface WorkflowStartDefinition {
    key: string
    definitionName: string
    businessType: string
    icon?: string
    versions: WorkflowProcessVersion[]
}

/** 同一定义只展示一个入口，版本按版本号降序选择。 */
export function buildWorkflowStartDefinitions(versions: WorkflowProcessVersion[]) {
    const definitions = new Map<string, WorkflowStartDefinition>()
    for (const version of versions) {
        const key = String(version.definitionId || version.definitionCode || version.id)
        let definition = definitions.get(key)
        if (!definition) {
            definition = {
                key,
                definitionName: version.definitionName || version.definitionCode || '未命名流程',
                businessType: version.businessType || '',
                icon: version.icon,
                versions: []
            }
            definitions.set(key, definition)
        }
        if (!definition.versions.some(item => item.id === version.id)) {
            definition.versions.push(version)
        }
    }
    return [...definitions.values()].map(definition => ({
        ...definition,
        versions: definition.versions.sort((a, b) => b.versionNo - a.versionNo)
    }))
        .sort((a, b) => a.definitionName.localeCompare(b.definitionName, 'zh-CN'))
}

export const workflowIconOptions = [
    {value: 'document', label: '通用流程'}, {value: 'calendar', label: '日历'}, {value: 'briefcase', label: '公文包'},
    {value: 'users', label: '人员'}, {value: 'cart', label: '采购'}, {value: 'coin', label: '财务'},
    {value: 'tools', label: '工具'}, {value: 'plane', label: '出行'}, {value: 'chart', label: '统计'}
]

export function workflowIconImage(value: string) {
    return /^(https?:\/\/|\/(?!\/))/i.test(value) ? value : undefined
}
