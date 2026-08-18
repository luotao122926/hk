export type SystemQueryControlType = 'text' | 'select' | 'date' | 'month' | 'time' | 'datetime-local'

export interface SystemQueryOption {
  label: string
  value: string | number
}

export interface SystemQueryFieldDefinition<T extends Record<string, unknown> = Record<string, unknown>> {
  code: Extract<keyof T, string>
  label: string
  type?: SystemQueryControlType
  placeholder?: string
  options?: SystemQueryOption[]
  defaultSelected?: boolean
}

export const SYSTEM_BASE_QUERY_FIELDS = new Set([
  'createBy',
  'createTime',
  'updateBy',
  'updateTime',
  'remark'
])
