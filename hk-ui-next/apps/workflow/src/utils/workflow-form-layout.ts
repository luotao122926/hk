import type {
  WorkflowFormField,
  WorkflowFormLayout,
  WorkflowFormLayoutSection
} from '@hk/core'

export function defaultWorkflowFieldSpan(field: WorkflowFormField, columns: number) {
  return ['textarea', 'description', 'date-range', 'datetime-range'].includes(field.component) ? columns : 1
}

export function normalizeWorkflowFormLayoutSection(
  source: Partial<WorkflowFormLayoutSection> | undefined,
  fields: WorkflowFormField[],
  fallbackColumns = 2
): WorkflowFormLayoutSection {
  const columns = Math.max(1, Math.min(Number(source?.columns) || fallbackColumns, 3))
  const configured = new Map((source?.items || []).map(item => [item.key, item.span]))
  return {
    columns,
    items: fields.map(field => ({
      key: field.key,
      span: Math.max(
        1,
        Math.min(Number(configured.get(field.key)) || defaultWorkflowFieldSpan(field, columns), columns)
      )
    }))
  }
}

export function parseWorkflowFormLayout(value: string | undefined, fields: WorkflowFormField[]): WorkflowFormLayout {
  let parsed: Partial<WorkflowFormLayout> = {}
  try {
    parsed = JSON.parse(value || '{}') as Partial<WorkflowFormLayout>
  } catch {
    parsed = {}
  }
  return {
    fill: normalizeWorkflowFormLayoutSection(parsed.fill, fields),
    detail: normalizeWorkflowFormLayoutSection(parsed.detail, fields)
  }
}
