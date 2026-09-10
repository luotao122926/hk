import {request} from './request'
import type {LabelValue} from './common-option-api'
import {resolveCurrentServicePrefix} from '@hk/config/runtime'

const enumRequestCache = new Map<string, Promise<LabelValue<string>[]>>()
let enumTypeRequest: Promise<string[]> | null = null

function resolveEnumName(dataSource: string) {
    const normalized = dataSource.trim()
    return normalized.split(/[.$]/).filter(Boolean).pop() || normalized
}

export function getCommonEnumOptions(dataSource: string) {
    const enumName = resolveEnumName(dataSource)
    const cached = enumRequestCache.get(enumName)
    if (cached) return cached

    const pending = request<{ data?: LabelValue<string>[] }>(
        {path: `${resolveCurrentServicePrefix()}/common/getEnumByName/${encodeURIComponent(enumName)}`, method: 'GET'}
    ).then(response => response.data || []).catch(error => {
        enumRequestCache.delete(enumName)
        throw error
    })
    enumRequestCache.set(enumName, pending)
    return pending
}

export function listCommonEnumTypes() {
    if (enumTypeRequest) return enumTypeRequest
    enumTypeRequest = request<{ data?: LabelValue<string>[] }>({
        path: `${resolveCurrentServicePrefix()}/common/enums`,
        method: 'GET'
    })
        .then(response => (response.data || []).map(item => item.value))
        .catch(error => {
            enumTypeRequest = null
            throw error
        })
    return enumTypeRequest
}
