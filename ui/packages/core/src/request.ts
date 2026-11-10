import {runtimeEnv} from 'config/runtime'
import {clearAuthSession, getAccessToken, getCurrentTenantId, getPermissionContext} from './storage'
import {showError} from 'core/prompt'
import {createCurrentLoginRedirect} from './auth-guards'
import {resolveListRequestSort} from './list-sort'

export interface RequestOptions extends RequestInit {
    path: string
    withToken?: boolean
    redirectOnUnauthorized?: boolean
    showError?: boolean
}

export type DownloadQuery = object

export interface DownloadOptions {
    includePagination?: boolean
}

let redirectingToLogin = false
const REQUEST_WARN_MS = 300
const TRACE_ID_HEADER = 'X-Trace-Id'

/** 接口错误保留服务端链路编号，便于反馈与日志定位。 */
export class RequestError extends Error {
    readonly traceId?: string

    constructor(message: string, traceId?: string, cause?: unknown) {
        super(traceId ? `${message}（请求编号：${traceId}）` : message, {cause})
        this.name = 'RequestError'
        this.traceId = traceId
    }
}
const DEFAULT_DATA_SOURCE_SERVICES = new Set([
    'auth',
    'system',
    'integration',
    'job',
    'workflow',
])

function resolveRequestPath(options: RequestOptions) {
    const method = String(options.method || 'GET').toUpperCase()
    const [pathname, queryString = ''] = options.path.split('?', 2)
    if (!['GET', 'POST'].includes(method) || !pathname.toLowerCase().endsWith('/list')) {
        return options.path
    }

    const query = new URLSearchParams(queryString)
    if (!query.has('pageNum')) {
        query.set('pageNum', '1')
    }
    if (!query.has('pageSize')) {
        query.set('pageSize', '10')
    }
    const sort = resolveListRequestSort(pathname)
    if (sort && !query.has('orderByColumn')) {
        query.set('orderByColumn', sort.column)
    }
    if (sort && !query.has('isAsc')) {
        query.set('isAsc', sort.direction)
    }
    return `${pathname}?${query.toString()}`
}

/**
 * 按实际请求的服务模块决定是否携带租户上下文。
 * 平台外壳只负责导航，不能作为租户判断依据；系统服务和 Integration 服务是全局服务。
 */
function requiresTenantContext(path: string) {
    const pathname = path.split('?', 1)[0].replace(/^\/+/, '')
    const moduleName = pathname.split('/', 1)[0].toLowerCase()
    return !DEFAULT_DATA_SOURCE_SERVICES.has(moduleName)
}

function isPerformanceLoggingEnabled() {
    return typeof window !== 'undefined'
        && localStorage.getItem('hk-render-performance') !== 'false'
}

function logRequestDuration(options: RequestOptions, startedAt: number, failed = false) {
    if (!isPerformanceLoggingEnabled()) {
        return
    }
    const duration = performance.now() - startedAt
    const method = String(options.method || 'GET').toUpperCase()
    const path = options.path.split('?')[0]
    const message = `[HK性能][接口] ${method} ${path}: ${duration.toFixed(2)}ms${failed ? '（失败）' : ''}`
    if (duration >= REQUEST_WARN_MS || failed) {
        console.warn(message)
    } else {
        console.info(message)
    }
}

function getPayloadCode(payload: unknown) {
    if (typeof payload !== 'object' || !payload || !('code' in payload)) {
        return undefined
    }
    return Number(payload.code)
}

function getPayloadMessage(payload: unknown, fallback: string) {
    if (typeof payload === 'object' && payload && 'msg' in payload) {
        return String(payload.msg || fallback)
    }
    return fallback
}

function redirectToLogin() {
    if (typeof window === 'undefined' || redirectingToLogin) {
        return
    }

    const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
    const authBaseUrl = new URL(`${authAppOrigin.replace(/\/$/, '')}/`, window.location.origin)
    const loginUrl = new URL('login', authBaseUrl)
    const redirect = createCurrentLoginRedirect()
    if (redirect) {
        loginUrl.searchParams.set('redirect', redirect)
    }

    redirectingToLogin = true
    window.location.replace(loginUrl.toString())
}

async function parseResponse(response: Response) {
    const contentType = response.headers.get('content-type') || ''
    if (contentType.includes('application/json')) {
        try {
            return await response.json()
        } catch (error) {
            if (!response.ok) {
                return null
            }
            throw error
        }
    }
    return response.text()
}

function buildRequestHeaders(options: RequestOptions) {
    const headers = new Headers(options.headers || {})
    const token = getAccessToken()

    if (!headers.has('Content-Type') && options.body && !(options.body instanceof FormData)) {
        headers.set('Content-Type', 'application/json')
    }

    if (options.withToken !== false && token) {
        headers.set('Authorization', `Bearer ${token}`)
    }

    const tenantId = getCurrentTenantId()
    if (requiresTenantContext(options.path) && options.withToken !== false && tenantId) {
        headers.set('tenant', tenantId)
    } else {
        // 即使调用方误传租户头，全局服务也不能接收租户上下文。
        headers.delete('tenant')
    }

    if (typeof window !== 'undefined') {
        const query = new URLSearchParams(window.location.search)
        const stored = getPermissionContext()
        const systemId = query.get('systemId') || stored.systemId
        const menuId = query.get('menuId') || stored.menuId
        const pageId = query.get('pageId') || stored.pageId
        if (systemId != null && systemId !== '') {
            headers.set('X-System-Id', String(systemId))
        }
        if (menuId != null && menuId !== '') {
            headers.set('X-Menu-Id', String(menuId))
        }
        if (pageId != null && pageId !== '') {
            headers.set('X-Page-Id', String(pageId))
        }
    }

    return headers
}

function resolveDownloadFilename(response: Response, fallbackFilename: string) {
    const disposition = response.headers.get('content-disposition') || ''
    const encodedMatch = disposition.match(/filename\*=UTF-8''([^;]+)/i)
    const plainMatch = disposition.match(/filename="?([^";]+)"?/i)
    const encodedName = encodedMatch?.[1]
    let filename = plainMatch?.[1] || fallbackFilename
    if (encodedName) {
        try {
            filename = decodeURIComponent(encodedName)
        } catch {
            filename = encodedName
        }
    }
    return filename.replace(/[\\/]/g, '_')
}

function buildDownloadBody(query: DownloadQuery, options: DownloadOptions = {}) {
    const body = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        const isPageControl = key === 'pageNum' || key === 'pageSize' || key === 'orderByColumn' || key === 'isAsc'
        if ((!options.includePagination && isPageControl)
            || value === undefined || value === null || value === '') {
            return
        }
        const requestKey = key === 'beginTime' || key === 'endTime' ? `params[${key}]` : key
        if (Array.isArray(value)) {
            value.forEach(item => body.append(requestKey, String(item)))
            return
        }
        body.set(requestKey, String(value))
    })
    return body
}

export async function downloadFile(path: string, query: DownloadQuery, fallbackFilename: string,
                                   downloadOptions: DownloadOptions = {}): Promise<void> {
    const options: RequestOptions = {
        path,
        method: 'POST',
        body: buildDownloadBody(query, downloadOptions),
        headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'}
    }
    const requestStartedAt = performance.now()
    let response: Response
    try {
        response = await fetch(`${runtimeEnv.gatewayOrigin}${path}`, {
            ...options,
            headers: buildRequestHeaders(options)
        })
    } catch (error) {
        logRequestDuration(options, requestStartedAt, true)
        const message = error instanceof Error && error.message
            ? error.message
            : '文件导出失败，请检查后端服务或网络连接'
        void showError(message)
        throw error
    }

    const contentType = response.headers.get('content-type') || ''
    if (!response.ok || contentType.includes('application/json')) {
        const payload = await parseResponse(response)
        logRequestDuration(options, requestStartedAt, true)
        const payloadCode = getPayloadCode(payload)
        if (response.status === 401 || payloadCode === 401) {
            clearAuthSession()
            redirectToLogin()
            throw new Error(getPayloadMessage(payload, '登录状态已过期，请重新登录'))
        }
        const message = getPayloadMessage(payload, `文件导出失败，状态码 ${response.status}`)
        void showError(message)
        throw new Error(message)
    }

    const blob = await response.blob()
    logRequestDuration(options, requestStartedAt)
    const objectUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = resolveDownloadFilename(response, fallbackFilename)
    link.style.display = 'none'
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(objectUrl)
}

/** 对象查询使用 JSON 请求体；分页、排序继续交给后端公共分页上下文解析。 */
export function queryRequest<T>(path: string, query: object = {},
                                options: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}): Promise<T> {
    const [pathname, queryString = ''] = path.split('?', 2)
    const params = new URLSearchParams(queryString)
    const controls = new Set(['pageNum', 'pageSize', 'orderByColumn', 'isAsc', 'reasonable'])
    const body: Record<string, unknown> = {}
    for (const [key, value] of Object.entries(query)) {
        if (value === undefined || value === null || value === '') {
            continue
        }
        if (controls.has(key)) {
            params.set(key, String(value))
        } else {
            // 日期时间控件使用本地 ISO 格式，后端统一使用带空格的日期时间格式。
            body[key] = typeof value === 'string' && /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?$/.test(value)
                ? value.replace('T', ' ') + (value.length === 16 ? ':00' : '')
                : value
        }
    }
    const search = params.toString()
    return request<T>({
        ...options,
        path: `${pathname}${search ? `?${search}` : ''}`,
        method: 'POST',
        body: JSON.stringify(body)
    })
}

export async function request<T>(options: RequestOptions): Promise<T> {
    const requestStartedAt = performance.now()
    const requestPath = resolveRequestPath(options)
    const headers = buildRequestHeaders(options)

    let response: Response
    try {
        response = await fetch(`${runtimeEnv.gatewayOrigin}${requestPath}`, {
            ...options,
            headers
        })
    } catch (error) {
        logRequestDuration(options, requestStartedAt, true)
        if (error instanceof DOMException && error.name === 'AbortError') {
            throw error
        }
        const message = error instanceof Error && error.message
            ? error.message
            : '网络请求失败，请检查后端服务或网络连接'
        if (options.showError !== false) {
            void showError(message)
        }
        throw error
    }

    const receivedTraceId = response.headers.get(TRACE_ID_HEADER)
    const traceId = receivedTraceId && /^[0-9a-f]{32}$/.test(receivedTraceId) ? receivedTraceId : undefined
    let payload: unknown
    try {
        payload = await parseResponse(response)
    } catch (error) {
        logRequestDuration(options, requestStartedAt, true)
        const requestError = new RequestError('接口响应解析失败，请稍后重试', traceId, error)
        if (options.showError !== false) {
            void showError(requestError.message)
        }
        throw requestError
    }
    logRequestDuration(options, requestStartedAt, !response.ok)
    const payloadCode = getPayloadCode(payload)

    if (response.status === 401 || payloadCode === 401) {
        clearAuthSession()
        if (options.withToken !== false && options.redirectOnUnauthorized !== false) {
            redirectToLogin()
        } else {
            if (options.showError !== false) {
                void showError(new RequestError(getPayloadMessage(payload, '认证失败，请检查登录信息'), traceId).message)
            }
        }
        throw new RequestError(getPayloadMessage(payload, '登录状态已过期，请重新登录'), traceId)
    }

    if (!response.ok) {
        const error = new RequestError(getPayloadMessage(payload, `请求失败（HTTP ${response.status}），请稍后重试`), traceId)
        if (options.showError !== false) {
            void showError(error.message)
        }
        throw error
    }

    if (payloadCode !== undefined) {
        if (payloadCode !== 200) {
            const error = new RequestError(getPayloadMessage(payload, '请求失败'), traceId)
            if (options.showError !== false) {
                void showError(error.message)
            }
            throw error
        }
    }

    return payload as T
}
