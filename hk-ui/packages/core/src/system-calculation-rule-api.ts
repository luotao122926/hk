import {DataType} from './common-enums'
import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export type CalculationInputType = `${DataType.NUMBER | DataType.STRING | DataType.BOOLEAN | DataType.DATE | DataType.DATETIME}`
export type CalculationResultType = `${DataType.NUMBER | DataType.STRING | DataType.BOOLEAN}`

export interface CalculationRuleInputDefinition {
    inputId?: number | string
    ruleId?: number | string
    inputName: string
    inputLabel: string
    inputType: CalculationInputType
    decimalScale?: number | null
    required: boolean
    defaultValue?: string | number | boolean | null
    orderNum?: number
    status?: string
    remark?: string
}

export interface CalculationRuleRow extends SystemAuditFields {
    ruleId?: number | string
    ruleCode: string
    ruleName: string
    expression: string
    inputDefinitions: CalculationRuleInputDefinition[]
    resultType: CalculationResultType
    decimalScale?: number | null
    status: string
    remark?: string
}

export interface CalculationRuleListQuery {
    pageNum: number
    pageSize: number
    ruleCode: string
    ruleName: string
    resultType: string
    status: string
}

export interface CalculationResult {
    ruleCode?: string
    resultType: CalculationResultType
    result: unknown
    elapsedMillis: number
}

interface CalculationRuleListResponse {
    rows: CalculationRuleRow[]
    total: number
}

interface CalculationRuleDetailResponse {
    data: CalculationRuleRow
}

interface CalculationRuleValidationResponse {
    data: {
        valid: boolean
        message: string
    }
}

interface CalculationRuleResultResponse {
    data: CalculationResult
}

function toQueryString(query: CalculationRuleListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listCalculationRules(query: CalculationRuleListQuery) {
    const queryString = toQueryString(query)
    return request<CalculationRuleListResponse>({
        path: `/system/calculationRule/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getCalculationRule(ruleId: string | number) {
    return request<CalculationRuleDetailResponse>({path: `/system/calculationRule/getInfo/${ruleId}`})
}

export function createCalculationRule(payload: CalculationRuleRow) {
    return request<void>({path: '/system/calculationRule/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateCalculationRule(payload: CalculationRuleRow) {
    return request<void>({path: '/system/calculationRule/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteCalculationRule(ruleId: string | number) {
    return request<void>({path: `/system/calculationRule/remove/${ruleId}`, method: 'DELETE'})
}

export function validateCalculationRule(payload: CalculationRuleRow) {
    return request<CalculationRuleValidationResponse>({
        path: '/system/calculationRule/validate',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function testCalculationRule(payload: {
    expression: string
    inputDefinitions: CalculationRuleInputDefinition[]
    resultType: CalculationResultType
    decimalScale?: number | null
    input: Record<string, unknown>
}) {
    return request<CalculationRuleResultResponse>({
        path: '/system/calculationRule/test',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function executeCalculationRule(ruleCode: string, input: Record<string, unknown>) {
    return request<CalculationRuleResultResponse>({
        path: `/system/calculationRule/execute/${encodeURIComponent(ruleCode)}`,
        method: 'POST',
        body: JSON.stringify({input})
    })
}
