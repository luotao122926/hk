import {runtimeEnv} from '@hk/config'
import {clearAuthSession, getAccessToken, getPermissionContext} from './storage'
import {showError} from './prompt'
import {createCurrentLoginRedirect} from './auth-guards'

export interface RequestOptions extends RequestInit {
    path: string
    withToken?: boolean
    redirectOnUnauthorized?: boolean
}

let redirectingToLogin = false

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
    if (redirect) loginUrl.searchParams.set('redirect', redirect)

    redirectingToLogin = true
    window.location.replace(loginUrl.toString())
}

async function parseResponse(response: Response) {
    const contentType = response.headers.get('content-type') || ''
    if (contentType.includes('application/json')) {
        return response.json()
    }
    return response.text()
}

export async function request<T>(options: RequestOptions): Promise<T> {
    const headers = new Headers(options.headers || {})
    const token = getAccessToken()

    if (!headers.has('Content-Type') && options.body && !(options.body instanceof FormData)) {
        headers.set('Content-Type', 'application/json')
    }

    if (options.withToken !== false && token) {
        headers.set('Authorization', `Bearer ${token}`)
    }

    if (typeof window !== 'undefined') {
        const query = new URLSearchParams(window.location.search)
        const stored = getPermissionContext()
        const systemId = query.get('systemId') || stored.systemId
        const menuId = query.get('menuId') || stored.menuId
        const pageId = query.get('pageId') || stored.pageId
        if (systemId != null && systemId !== '') headers.set('X-System-Id', String(systemId))
        if (menuId != null && menuId !== '') headers.set('X-Menu-Id', String(menuId))
        if (pageId != null && pageId !== '') headers.set('X-Page-Id', String(pageId))
    }

    let response: Response
    try {
        response = await fetch(`${runtimeEnv.gatewayOrigin}${options.path}`, {
            ...options,
            headers
        })
    } catch (error) {
        if (error instanceof DOMException && error.name === 'AbortError') {
            throw error
        }
        const message = error instanceof Error && error.message
            ? error.message
            : '网络请求失败，请检查后端服务或网络连接'
        void showError(message)
        throw error
    }

    const payload = await parseResponse(response)
    const payloadCode = getPayloadCode(payload)

    if (response.status === 401 || payloadCode === 401) {
        clearAuthSession()
        if (options.withToken !== false && options.redirectOnUnauthorized !== false) {
            redirectToLogin()
        } else {
            void showError(getPayloadMessage(payload, '认证失败，请检查登录信息'))
        }
        throw new Error(getPayloadMessage(payload, '登录状态已过期，请重新登录'))
    }

    if (!response.ok) {
        const message = getPayloadMessage(payload, `Request failed with status ${response.status}`)
        void showError(message)
        throw new Error(message)
    }

    if (payloadCode !== undefined) {
        if (payloadCode !== 200) {
            const message = getPayloadMessage(payload, '请求失败')
            void showError(message)
            throw new Error(message)
        }
    }

    return payload as T
}
