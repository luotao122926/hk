import {request} from './request'
import type {LabelValue} from './common-option-api'

const enumRequestCache = new Map<string, Promise<LabelValue<string>[]>>()
const enumTypeRequestCache = new Map<string, Promise<string[]>>()

function normalizeServicePrefix(servicePrefix: string) {
    const normalized = servicePrefix.trim().replace(/^\/+|\/+$/g, '')
    if (!normalized) {
        throw new Error('枚举服务前缀不能为空')
    }
    return `/${normalized}`
}

function resolveEnumName(dataSource: string) {
    const normalized = dataSource.trim()
    return normalized.split(/[.$]/).filter(Boolean).pop() || normalized
}

export function getCommonEnumOptions(dataSource: string, servicePrefix: string, showError = true) {
    const enumName = resolveEnumName(dataSource)
    const normalizedPrefix = normalizeServicePrefix(servicePrefix)
    const cacheKey = `${normalizedPrefix}:${enumName}`
    const cached = enumRequestCache.get(cacheKey)
    if (cached) {
        return cached
    }

    const pending = request<{ data?: LabelValue<string>[] }>(
        {path: `${normalizedPrefix}/common/getEnumByName/${encodeURIComponent(enumName)}`, method: 'GET', showError}
    ).then(response => response.data || []).catch(error => {
        enumRequestCache.delete(cacheKey)
        throw error
    })
    enumRequestCache.set(cacheKey, pending)
    return pending
}

export function listCommonEnumTypes(servicePrefix: string) {
    const normalizedPrefix = normalizeServicePrefix(servicePrefix)
    const cached = enumTypeRequestCache.get(normalizedPrefix)
    if (cached) {
        return cached
    }
    const pending = request<{ data?: LabelValue<string>[] }>({
        path: `${normalizedPrefix}/common/enums`,
        method: 'GET'
    })
        .then(response => (response.data || []).map(item => item.value))
        .catch(error => {
            enumTypeRequestCache.delete(normalizedPrefix)
            throw error
        })
    enumTypeRequestCache.set(normalizedPrefix, pending)
    return pending
}
