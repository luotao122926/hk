import {queryRequest, request} from './request'
import {resolveCurrentServicePrefix} from '@hk/config/runtime'

export interface LabelValue<T extends string | number = string | number> {
    label: string
    value: T
}

export function parseArrayOptions(dataSource?: string): LabelValue[] {
    if (!dataSource?.trim()) {
        return []
    }
    try {
        const parsed: unknown = JSON.parse(dataSource)
        if (!Array.isArray(parsed)) {
            return []
        }
        return parsed.flatMap(item => {
            if (!item || typeof item !== 'object') {
                return []
            }
            const option = item as Record<string, unknown>
            const label = typeof option.label === 'string' ? option.label.trim() : ''
            const value = option.value
            return label && (typeof value === 'string' || typeof value === 'number')
                ? [{label, value}]
                : []
        })
    } catch {
        return []
    }
}

export interface LabelValuePage<
    T extends string | number = string | number,
    O extends LabelValue<T> = LabelValue<T>
> {
    rows: O[]
    total: number
    pageNum: number
    pageSize: number
    hasMore: boolean
}

const optionRequestCache = new Map<string, Promise<LabelValuePage<string | number, LabelValue<string | number>>>>()

/** 接收查询 DTO 的选项接口使用 POST，标量选项接口继续使用 GET。 */
const OBJECT_QUERY_OPTION_PATHS = new Set([
    '/system/dept/options',
    '/system/dict/type/options',
    '/system/menu/options',
    '/system/notice/options',
    '/system/post/options',
    '/system/role/options',
    '/system/tenant/options',
    '/system/user/options'
])

function normalizeApiPath(path: string) {
    const normalized = path.trim()
    if (!normalized.startsWith('/') || normalized.startsWith('//')
        || normalized.includes('://') || normalized.includes('..')) {
        throw new Error('API 数据来源必须为网关相对路径')
    }
    if (normalized === '/common' || normalized.startsWith('/common/')) {
        return `${resolveCurrentServicePrefix()}${normalized}`
    }
    return normalized
}

function buildRequestPath(path: string, pageNum: number, params: Record<string, unknown>) {
    const [pathname, query = ''] = path.split('?', 2)
    const searchParams = new URLSearchParams(query)
    Object.entries(params)
        .sort(([left], [right]) => left.localeCompare(right))
        .forEach(([name, value]) => {
            if (value !== undefined && value !== null && value !== '') {
                searchParams.set(name, String(value))
            }
        })
    searchParams.set('pageNum', String(Math.max(pageNum, 1)))
    return `${pathname}?${searchParams.toString()}`
}

export function getCommonApiOptions<
    T extends string | number = string | number,
    O extends LabelValue<T> = LabelValue<T>
>(path: string, pageNum = 1, params: Record<string, unknown> = {}, showError = true) {
    const apiPath = normalizeApiPath(path)
    const requestPath = buildRequestPath(apiPath, pageNum, params)
    const cached = optionRequestCache.get(requestPath)
    if (cached) {
        return cached as Promise<LabelValuePage<T, O>>
    }

    const [pathname, embeddedQuery = ''] = apiPath.split('?', 2)
    const response = OBJECT_QUERY_OPTION_PATHS.has(pathname)
        ? queryRequest<{ data?: LabelValuePage<T, O> | O[] }>(pathname, {
            ...Object.fromEntries(new URLSearchParams(embeddedQuery)), ...params, pageNum: Math.max(pageNum, 1)
        }, {showError})
        : request<{ data?: LabelValuePage<T, O> | O[] }>({path: requestPath, method: 'GET', showError})
    const pending = response
        .then(response => {
            const data = response.data
            if (Array.isArray(data)) {
                return {rows: data, total: data.length, pageNum: 1, pageSize: data.length, hasMore: false}
            }
            return data || {rows: [], total: 0, pageNum, pageSize: 10, hasMore: false}
        })
        .catch(error => {
            optionRequestCache.delete(requestPath)
            throw error
        })
    optionRequestCache.set(requestPath, pending as Promise<LabelValuePage<string | number, LabelValue<string | number>>>)
    return pending
}

export async function getAllCommonApiOptions<
    T extends string | number = string | number,
    O extends LabelValue<T> = LabelValue<T>
>(path: string, params: Record<string, unknown> = {}, refresh = false) {
    const rows: O[] = []
    let pageNum = 1
    let hasMore = true
    while (hasMore) {
        if (refresh) {
            const apiPath = normalizeApiPath(path)
            optionRequestCache.delete(buildRequestPath(apiPath, pageNum, params))
        }
        const page = await getCommonApiOptions<T, O>(path, pageNum, params)
        rows.push(...page.rows)
        hasMore = page.hasMore
        pageNum += 1
    }
    return rows
}
