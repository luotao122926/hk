import {request} from './request'

export interface CommonEnumItem {
    code: string
    value: string
    valueType?: string
}

const enumRequestCache = new Map<string, Promise<CommonEnumItem[]>>()
let enumTypeRequest: Promise<string[]> | null = null

function resolveEnumName(dataSource: string) {
    const normalized = dataSource.trim()
    return normalized.split(/[.$]/).filter(Boolean).pop() || normalized
}

export function getCommonEnumOptions(dataSource: string) {
    const enumName = resolveEnumName(dataSource)
    const cached = enumRequestCache.get(enumName)
    if (cached) return cached

    const pending = request<{data?: CommonEnumItem[]}>(
        {path: `/system/common/enums/${encodeURIComponent(enumName)}`, method: 'GET'}
    ).then(response => response.data || []).catch(error => {
        enumRequestCache.delete(enumName)
        throw error
    })
    enumRequestCache.set(enumName, pending)
    return pending
}

export function listCommonEnumTypes() {
    if (enumTypeRequest) return enumTypeRequest
    enumTypeRequest = request<{data?: string[]}>({path: '/system/common/enums', method: 'GET'})
        .then(response => response.data || [])
        .catch(error => {
            enumTypeRequest = null
            throw error
        })
    return enumTypeRequest
}
