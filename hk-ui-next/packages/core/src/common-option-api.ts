import {request} from './request'

export interface LabelValue<T extends string | number = string | number> {
    label: string
    value: T
}

export interface LabelValuePage<T extends string | number = string | number> {
    rows: LabelValue<T>[]
    total: number
    pageNum: number
    pageSize: number
    hasMore: boolean
}

const optionRequestCache = new Map<string, Promise<LabelValuePage>>()

function normalizeApiPath(path: string) {
    const normalized = path.trim()
    if (!normalized.startsWith('/') || normalized.startsWith('//')
        || normalized.includes('://') || normalized.includes('..')) {
        throw new Error('API 数据来源必须为网关相对路径')
    }
    return normalized
}

function buildRequestPath(path: string, pageNum: number, params: Record<string, unknown>) {
    const [pathname, query = ''] = path.split('?', 2)
    const searchParams = new URLSearchParams(query)
    Object.entries(params)
        .sort(([left], [right]) => left.localeCompare(right))
        .forEach(([name, value]) => {
            if (value !== undefined && value !== null && value !== '') searchParams.set(name, String(value))
        })
    searchParams.set('pageNum', String(Math.max(pageNum, 1)))
    return `${pathname}?${searchParams.toString()}`
}

export function getCommonApiOptions(path: string, pageNum = 1, params: Record<string, unknown> = {}) {
    const apiPath = normalizeApiPath(path)
    const requestPath = buildRequestPath(apiPath, pageNum, params)
    const cached = optionRequestCache.get(requestPath)
    if (cached) return cached

    const pending = request<{ data?: LabelValuePage | LabelValue[] }>({path: requestPath, method: 'GET'})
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
    optionRequestCache.set(requestPath, pending)
    return pending
}
