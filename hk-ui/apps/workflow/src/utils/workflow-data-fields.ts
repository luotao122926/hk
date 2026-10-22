import type {WorkflowConditionField, WorkflowFieldDefinition} from '@hk/core'
import {DataType} from '@hk/core'

/** 节点属性面板使用扁平路径；不从表单设计读取字段。 */
export function workflowConditionFields(fields: WorkflowFieldDefinition[] | null | undefined, prefix = ''): WorkflowConditionField[] {
    return (fields || []).flatMap(field => {
        const key = prefix + field.key
        if (field.dataType === 'OBJECT') {
            return workflowConditionFields(field.children, key + '.')
        }
        if (field.dataType === 'DATASET' || !field.conditionEnabled) {
            return []
        }
        const options = field.options || []
        let component: WorkflowConditionField['component'] = 'input'
        if (options.length) {
            component = 'select'
        } else if (field.dataType === DataType.NUMBER) {
            component = 'number'
        } else if (field.dataType === DataType.BOOLEAN) {
            component = 'switch'
        } else if (field.dataType === DataType.DATE) {
            component = 'date'
        } else if (field.dataType === DataType.DATETIME) {
            component = 'datetime'
        }
        return [{
            key, label: field.label, dataType: field.dataType, component,
            dataSource: options.length ? JSON.stringify(options) : undefined
        }]
    })
}
