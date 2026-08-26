import {computed, inject, reactive, ref, watch} from 'vue'
import {routeLocationKey} from 'vue-router'
import {
    getCommonApiOptions,
    getCommonEnumOptions,
    type ApiDataSourceParam,
    type PermissionColumn
} from '@hk/core'
import {SYSTEM_PAGE_ACCESS_KEY} from './systemPageAccess'
import type {SystemQueryControlType, SystemQueryFieldDefinition} from '../types/systemDynamicQuery'

export interface SystemDynamicQueryValueScopes {
    form?: Record<string, unknown>
    context?: Record<string, unknown>
}

function isEmptyQueryValue(value: unknown) {
    return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0)
}

function resolveControlType(column: PermissionColumn): SystemQueryControlType {
    const dataType = String(column.dataType || 'STRING').toUpperCase()
    if (dataType === 'NUMBER') return 'number'
    if (dataType === 'ENUM' || dataType === 'API' || dataType === 'BOOLEAN') return 'select'
    if (dataType === 'DATE' || dataType === 'DATA') return 'date'
    if (dataType === 'DATA_INTERVAL') return 'date-range'
    if (dataType === 'DATETIME') return 'datetime-local'
    return 'text'
}

function parseApiParamDefinitions(value?: string): ApiDataSourceParam[] {
    if (!value?.trim()) return []
    try {
        const parsed = JSON.parse(value)
        return Array.isArray(parsed) ? parsed : []
    } catch {
        return []
    }
}

function resolveApiParams(
    definitions: ApiDataSourceParam[], query: Record<string, unknown>, form: Record<string, unknown>,
    context: Record<string, unknown>,
    routeParams: Record<string, unknown>, routeQuery: Record<string, unknown>
) {
    const params: Record<string, unknown> = {}
    let ready = true
    definitions.forEach(definition => {
        let value: unknown
        if (definition.source === 'FIXED') value = definition.value
        else if (definition.source === 'QUERY_FIELD') {
            value = query[definition.sourceField || '']
        } else if (definition.source === 'FORM_FIELD') {
            value = form[definition.sourceField || '']
        } else if (definition.source === 'CONTEXT') {
            value = context[definition.sourceField || ''] ?? routeQuery[definition.sourceField || '']
        }
        else if (definition.source === 'ROUTE') {
            value = routeParams[definition.sourceField || ''] ?? routeQuery[definition.sourceField || '']
        }
        if (isEmptyQueryValue(value)) {
            if (definition.required) ready = false
            return
        }
        params[definition.name] = Array.isArray(value) ? value[0] : value
    })
    const sortedParams = Object.fromEntries(Object.entries(params).sort(([left], [right]) => left.localeCompare(right)))
    return {params, ready, signature: JSON.stringify(sortedParams)}
}

function toQueryField<T extends Record<string, unknown>>(
    column: PermissionColumn, query: T, valueScopes: SystemDynamicQueryValueScopes,
    routeParams: Record<string, unknown>, routeQuery: Record<string, unknown>,
    optionByCode: Map<string, SystemQueryFieldDefinition<T>['options']>, loadingCodes: Set<string>,
    loadingMoreCodes: Set<string>, hasMoreCodes: Map<string, boolean>
): SystemQueryFieldDefinition<T> {
    const code = String(column.code || '')
    const dataType = String(column.dataType || 'STRING').toUpperCase()
    const dataSource = String(column.dataSource || '').trim()
    const dataSourceParams = String(column.dataSourceParams || '').trim()
    const apiState = resolveApiParams(
        parseApiParamDefinitions(dataSourceParams), query, valueScopes.form || {}, valueScopes.context || {},
        routeParams, routeQuery
    )
    return {
        code: code as Extract<keyof T, string>, label: column.name, type: resolveControlType(column),
        options: dataType === 'BOOLEAN'
            ? [{value: 'true', label: '是'}, {value: 'false', label: '否'}]
            : dataType === 'ENUM' || dataType === 'API' ? optionByCode.get(code) || [] : undefined,
        optionsLoading: (dataType === 'ENUM' || dataType === 'API') && loadingCodes.has(code),
        optionsLoadingMore: dataType === 'API' && loadingMoreCodes.has(code),
        optionsHasMore: dataType === 'API' && hasMoreCodes.get(code) === true,
        dataSource: dataType === 'ENUM' || dataType === 'API' ? dataSource : undefined,
        dataSourceParams: dataType === 'API' ? dataSourceParams : undefined,
        dataType, apiParams: apiState.params, apiParamsReady: dataType !== 'API' || apiState.ready,
        optionStateKey: `${dataSource}:${apiState.signature}`
    }
}

export function useSystemDynamicQuery<T extends Record<string, unknown>>(
    query: T, valueScopes: SystemDynamicQueryValueScopes = {}
) {
    const route = inject(routeLocationKey, null)
    const fallbackRouteQuery = typeof window === 'undefined'
        ? {}
        : Object.fromEntries(new URLSearchParams(window.location.search))
    const routeParams = computed<Record<string, unknown>>(() => route?.params || {})
    const routeQuery = computed<Record<string, unknown>>(() => route?.query || fallbackRouteQuery)
    const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined)
    const optionByCode = reactive(new Map<string, SystemQueryFieldDefinition<T>['options']>())
    const loadingCodes = reactive(new Set<string>())
    const loadingMoreCodes = reactive(new Set<string>())
    const apiPages = reactive(new Map<string, number>())
    const hasMoreCodes = reactive(new Map<string, boolean>())
    const loadedStateKeys = new Map<string, string>()
    const permissionReady = computed(() => Boolean(pageAccess?.value.loaded))
    const availableFields = computed(() => {
        const access = pageAccess?.value
        if (!access?.loaded) return []
        const seen = new Set<string>()
        return [...access.columns]
            .sort((left, right) => (left.orderNum ?? 0) - (right.orderNum ?? 0)
                || Number(left.columnId) - Number(right.columnId))
            .filter(column => {
                const code = String(column.code || '').trim()
                if (!code || seen.has(code)) return false
                seen.add(code)
                return true
            })
            .map(column => toQueryField<T>(
                column, query, valueScopes, routeParams.value, routeQuery.value,
                optionByCode, loadingCodes, loadingMoreCodes, hasMoreCodes
            ))
    })
    const selectedCodes = ref<string[]>([])
    const initialized = ref(false)

    function synchronizeSelection() {
        if (!permissionReady.value) return
        const available = new Set<string>(availableFields.value.map(field => field.code))
        const selected = selectedCodes.value.filter(code => available.has(code))
        const defaultCandidates = availableFields.value.filter(field => field.defaultSelected !== false)
        const associationCodes = new Set(pageAccess?.value.associationColumnCodes || [])
        const defaults = pageAccess?.value.showAssociationColumnsInTable
            ? defaultCandidates.slice(0, 3)
            : [...defaultCandidates.filter(field => associationCodes.has(field.code)),
                ...defaultCandidates.filter(field => !associationCodes.has(field.code))
                    .slice(0, Math.max(0, 3 - associationCodes.size))]
        selectedCodes.value = initialized.value ? selected : defaults.map(field => field.code)
        initialized.value = true
    }

    const selectedFields = computed(() => {
        const selected = new Set(selectedCodes.value)
        return availableFields.value.filter(field => selected.has(field.code))
    })

    function setSelectedCodes(codes: string[]) {
        const available = new Set<string>(availableFields.value.map(field => field.code))
        const next = [...new Set(codes)].filter(code => available.has(code))
        selectedCodes.value.filter(code => !next.includes(code)).forEach(code => {
            ;(query as Record<string, unknown>)[code] = ''
            ;(query as Record<string, unknown>)[`${code}Start`] = ''
            ;(query as Record<string, unknown>)[`${code}End`] = ''
        })
        selectedCodes.value = next
    }

    function buildRequestBody() {
        return Object.fromEntries(Object.entries(query).filter(([, value]) => !isEmptyQueryValue(value))) as Partial<T>
    }

    function prepareSearch() {
        if ('pageNum' in query) (query as Record<string, unknown>).pageNum = 1
        return buildRequestBody()
    }

    function clearAvailableValues() {
        availableFields.value.forEach(field => {
            ;(query as Record<string, unknown>)[field.code] = ''
            if (field.dataType === 'DATA_INTERVAL') {
                ;(query as Record<string, unknown>)[`${String(field.code)}Start`] = ''
                ;(query as Record<string, unknown>)[`${String(field.code)}End`] = ''
            }
        })
    }

    async function loadOptions(field: SystemQueryFieldDefinition<T>, loadMore = false) {
        const code = String(field.code)
        const dataSource = field.dataSource || ''
        const stateKey = field.optionStateKey || dataSource
        if (!dataSource || field.apiParamsReady === false) return
        if (field.dataType !== 'API' && loadedStateKeys.get(code) === stateKey) return
        if (loadingCodes.has(code) || loadingMoreCodes.has(code)) return
        if (loadMore && hasMoreCodes.get(code) !== true) return
        const loadingSet = loadMore ? loadingMoreCodes : loadingCodes
        loadingSet.add(code)
        try {
            if (field.dataType === 'API') {
                const pageNum = loadMore ? (apiPages.get(code) || 1) + 1 : 1
                const result = await getCommonApiOptions(dataSource, pageNum, field.apiParams)
                const previous = loadMore ? optionByCode.get(code) || [] : []
                const merged = [...previous, ...result.rows]
                optionByCode.set(code, [...new Map(merged.map(item => [String(item.value), item])).values()])
                apiPages.set(code, result.pageNum)
                hasMoreCodes.set(code, result.hasMore)
            } else optionByCode.set(code, await getCommonEnumOptions(dataSource))
            loadedStateKeys.set(code, stateKey)
        } finally {
            loadingSet.delete(code)
            const currentField = selectedFields.value.find(item => String(item.code) === code)
            if (currentField && currentField.optionStateKey !== stateKey) {
                optionByCode.delete(code)
                apiPages.delete(code)
                hasMoreCodes.delete(code)
                loadedStateKeys.delete(code)
                void loadOptions(currentField).catch(() => undefined)
            }
        }
    }

    function loadMoreOptions(field: SystemQueryFieldDefinition<T>) {
        if (field.dataType !== 'API') return Promise.resolve()
        return loadOptions(field, true)
    }

    watch(() => `${permissionReady.value}:${availableFields.value.map(field => field.code).join('|')}`,
        synchronizeSelection, {immediate: true})

    watch(
        () => selectedFields.value
            .filter(field => field.type === 'select' && field.dataType !== 'BOOLEAN')
            .map(field => `${String(field.code)}=${field.dataType}:${field.optionStateKey}:${field.apiParamsReady}`)
            .sort().join('|'),
        () => {
            selectedFields.value.filter(field => field.type === 'select' && field.dataType !== 'BOOLEAN')
                .forEach(field => {
                    const code = String(field.code)
                    const nextStateKey = field.optionStateKey || field.dataSource || ''
                    const previousStateKey = loadedStateKeys.get(code)
                    if (previousStateKey && previousStateKey !== nextStateKey) {
                        ;(query as Record<string, unknown>)[field.code] = ''
                        optionByCode.delete(code)
                        apiPages.delete(code)
                        hasMoreCodes.delete(code)
                        loadedStateKeys.delete(code)
                    }
                    void loadOptions(field).catch(() => undefined)
                })
        },
        {immediate: true}
    )

    return {
        availableFields, selectedCodes, selectedFields, setSelectedCodes, buildRequestBody,
        prepareSearch, clearAvailableValues, synchronizeSelection, loadMoreOptions
    }
}
