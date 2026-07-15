import { runtimeEnv } from '@hk/config'
import { clearAuthSession, getAccessToken } from './storage'

export interface RequestOptions extends RequestInit {
  path: string
  withToken?: boolean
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

  const response = await fetch(`${runtimeEnv.gatewayOrigin}${options.path}`, {
    ...options,
    headers
  })

  const payload = await parseResponse(response)

  if (!response.ok) {
    const message = typeof payload === 'object' && payload && 'msg' in payload
      ? String(payload.msg)
      : `Request failed with status ${response.status}`
    throw new Error(message)
  }

  if (typeof payload === 'object' && payload && 'code' in payload) {
    const code = Number(payload.code)
    if (code === 401) {
      clearAuthSession()
      throw new Error(String(payload.msg || 'Login expired'))
    }
    if (code !== 200) {
      throw new Error(String(payload.msg || 'Request failed'))
    }
  }

  return payload as T
}
