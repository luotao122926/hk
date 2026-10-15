import {ApiDataSourceParamSource} from '@hk/core'
import type {ApiDataSourceParam} from '@hk/core'

export interface SystemApiDataSourceScopes {
    query?: Record<string, unknown>
    form?: Record<string, unknown>
    context?: Record<string, unknown>
    routeParams?: Record<string, unknown>
    routeQuery?: Record<string, unknown>
}

function isEmptyValue(value: unknown) {
    return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0)
}

export function parseSystemApiDataSourceParams(value?: string): ApiDataSourceParam[] {
    if (!value?.trim()) {
      return []
    }
    try {
        const parsed = JSON.parse(value)
        return Array.isArray(parsed) ? parsed : []
    } catch {
        return []
    }
}

export function resolveSystemApiDataSourceParams(definitions: ApiDataSourceParam[], scopes: SystemApiDataSourceScopes) {
    const params: Record<string, unknown> = {}
    let ready = true
    definitions.forEach(definition => {
        let value: unknown
        if (definition.source === ApiDataSourceParamSource.FIXED) {
          value = definition.value
        }
        else if (definition.source === ApiDataSourceParamSource.QUERY_FIELD) {
          value = scopes.query?.[definition.sourceField || '']
        }
        else if (definition.source === ApiDataSourceParamSource.FORM_FIELD) {
          value = scopes.form?.[definition.sourceField || '']
        }
        else if (definition.source === ApiDataSourceParamSource.CONTEXT) {
            value = scopes.context?.[definition.sourceField || ''] ?? scopes.routeQuery?.[definition.sourceField || '']
        } else if (definition.source === ApiDataSourceParamSource.ROUTE) {
            value = scopes.routeParams?.[definition.sourceField || ''] ?? scopes.routeQuery?.[definition.sourceField || '']
        }
        if (isEmptyValue(value)) {
            if (definition.required) {
              ready = false
            }
            return
        }
        params[definition.name] = Array.isArray(value) ? value[0] : value
    })
    const sorted = Object.fromEntries(Object.entries(params).sort(([left], [right]) => left.localeCompare(right)))
    return {params, ready, signature: JSON.stringify(sorted)}
}
