import type {WorkflowConditionField, WorkflowFieldDefinition} from '@hk/core'

/** 节点属性面板使用扁平路径；不从表单设计读取字段。 */
export function workflowConditionFields(fields: WorkflowFieldDefinition[], prefix = ''): WorkflowConditionField[] {
  return fields.flatMap(field => {
    const key = prefix + field.key
    if (field.dataType === 'OBJECT') {
      return workflowConditionFields(field.children, key + '.')
    }
    if (field.dataType === 'DATASET' || !field.conditionEnabled) {
      return []
    }
    let component: WorkflowConditionField['component'] = 'input'
    if (field.options.length) {
      component = 'select'
    }
    else if (field.dataType === 'NUMBER') {
      component = 'number'
    }
    else if (field.dataType === 'BOOLEAN') {
      component = 'switch'
    }
    else if (field.dataType === 'DATE') {
      component = 'date'
    }
    else if (field.dataType === 'DATETIME') {
      component = 'datetime'
    }
    return [{
      key, label: field.label, dataType: field.dataType, component,
      dataSource: field.options.length ? JSON.stringify(field.options) : undefined
    }]
  })
}
