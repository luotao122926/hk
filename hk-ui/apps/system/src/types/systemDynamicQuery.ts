export type SystemQueryControlType =
    'text'
    | 'number'
    | 'select'
    | 'date'
    | 'date-range'
    | 'month'
    | 'time'
    | 'datetime-local'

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
    optionsLoading?: boolean
    optionsLoadingMore?: boolean
    optionsHasMore?: boolean
    dataSource?: string
    dataSourceParams?: string
    dataType?: string
    apiParams?: Record<string, unknown>
    apiParamsReady?: boolean
    optionStateKey?: string
    defaultSelected?: boolean
}
