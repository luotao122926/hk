import {DataType, getCommonApiOptions, getCommonEnumOptions, parseArrayOptions, type PermissionColumn} from '@hk/core'
import {computed, inject, reactive, ref, watch} from 'vue'
import {routeLocationKey} from 'vue-router'
import {SYSTEM_PAGE_ACCESS_KEY} from './systemPageAccess'
import {parseSystemApiDataSourceParams, resolveSystemApiDataSourceParams} from './systemApiDataSource'
import type {SystemQueryControlType, SystemQueryFieldDefinition} from '../types/systemDynamicQuery'

export interface SystemDynamicQueryValueScopes {
    form?: Record<string, unknown>
    context?: Record<string, unknown>
}

function isEmptyQueryValue(value: unknown) {
    return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0)
}

function resolveControlType(column: PermissionColumn): SystemQueryControlType {
    if (column.code === 'createTime' || column.code === 'updateTime') {
        return 'date-range'
    }
    const dataType = String(column.dataType || DataType.STRING).toUpperCase()
    if (dataType === DataType.NUMBER) {
        return 'number'
    }
    if (dataType === DataType.ENUM || dataType === DataType.ARRAY || dataType === DataType.API || dataType === DataType.BOOLEAN) {
        return 'select'
    }
    if (dataType === DataType.DATE || dataType === 'DATA') {
        return 'date'
    }
    if (dataType === DataType.DATA_INTERVAL) {
        return 'date-range'
    }
    if (dataType === DataType.DATETIME) {
        return 'datetime-local'
    }
    return 'text'
}

function toQueryField<T extends Record<string, unknown>>(
    column: PermissionColumn, query: T, valueScopes: SystemDynamicQueryValueScopes,
    routeParams: Record<string, unknown>, routeQuery: Record<string, unknown>,
    optionByCode: Map<string, SystemQueryFieldDefinition<T>['options']>, loadingCodes: Set<string>,
    loadingMoreCodes: Set<string>, hasMoreCodes: Map<string, boolean>
): SystemQueryFieldDefinition<T> {
    const code = String(column.code || '')
    const dataType = String(column.dataType || DataType.STRING).toUpperCase()
    const dataSource = String(column.dataSource || '').trim()
    const dataSourceParams = String(column.dataSourceParams || '').trim()
    const apiState = resolveSystemApiDataSourceParams(parseSystemApiDataSourceParams(dataSourceParams), {
        query, form: valueScopes.form, context: valueScopes.context, routeParams, routeQuery
    })
    return {
        code: code as Extract<keyof T, string>, label: column.name, type: resolveControlType(column),
        options: dataType === DataType.BOOLEAN
            ? [{value: 'true', label: '是'}, {value: 'false', label: '否'}]
            : dataType === DataType.ARRAY ? parseArrayOptions(dataSource)
                : dataType === DataType.ENUM || dataType === DataType.API ? optionByCode.get(code) || [] : undefined,
        optionsLoading: (dataType === DataType.ENUM || dataType === DataType.API) && loadingCodes.has(code),
        optionsLoadingMore: dataType === DataType.API && loadingMoreCodes.has(code),
        optionsHasMore: dataType === DataType.API && hasMoreCodes.get(code) === true,
        dataSource: dataType === DataType.ENUM || dataType === DataType.ARRAY || dataType === DataType.API ? dataSource : undefined,
        dataSourceParams: dataType === DataType.API ? dataSourceParams : undefined,
        dataType, apiParams: apiState.params, apiParamsReady: dataType !== DataType.API || apiState.ready,
        optionStateKey: `${dataSource}:${apiState.signature}`
    }
}

export function useSystemDynamicQuery<T extends Record<string, unknown>>(
    query: T, enumServicePrefix: string, valueScopes: SystemDynamicQueryValueScopes = {}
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
        if (!access?.loaded) {
            return []
        }
        const seen = new Set<string>()
        return [...access.columns]
            .sort((left, right) => (left.orderNum ?? 0) - (right.orderNum ?? 0)
                || Number(left.columnId) - Number(right.columnId))
            .filter(column => {
                const code = String(column.code || '').trim()
                if (!code || seen.has(code)) {
                    return false
                }
                seen.add(code)
                return true
            })
            .map(column => toQueryField<T>(
                column, query, valueScopes, routeParams.value, routeQuery.value,
                optionByCode, loadingCodes, loadingMoreCodes, hasMoreCodes
            ))
    })
    const selectedCodes = ref<string[]>([])
    const selectionCustomized = ref(false)

    function synchronizeSelection() {
        if (!permissionReady.value) {
            return
        }
        const available = new Set<string>(availableFields.value.map(field => field.code))
        const selected = selectedCodes.value.filter(code => available.has(code))
        const associationCodes = new Set(pageAccess?.value.associationColumnCodes || [])
        const prioritized = [
            ...availableFields.value.filter(field => associationCodes.has(String(field.code))),
            ...availableFields.value.filter(field => !associationCodes.has(String(field.code)))
        ]
        const defaults = prioritized.slice(0, 3)
        selectedCodes.value = selectionCustomized.value ? selected : defaults.map(field => field.code)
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
        selectionCustomized.value = true
    }

    function buildRequestBody() {
        const body: Record<string, unknown> = Object.fromEntries(
            Object.entries(query).filter(([, value]) => !isEmptyQueryValue(value))
        )
        for (const code of ['createTime', 'updateTime']) {
            delete body[code]
            for (const boundary of ['Start', 'End']) {
                const key = `${code}${boundary}`
                const value = body[key]
                if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
                    body[key] = `${value} ${boundary === 'Start' ? '00:00:00' : '23:59:59'}`
                }
            }
        }
        return body as Partial<T>
    }

    function prepareSearch() {
        if ('pageNum' in query) {
            (query as Record<string, unknown>).pageNum = 1
        }
        return buildRequestBody()
    }

    function clearAvailableValues() {
        availableFields.value.forEach(field => {
            ;(query as Record<string, unknown>)[field.code] = ''
            if (field.type === 'date-range') {
                ;(query as Record<string, unknown>)[`${String(field.code)}Start`] = ''
                ;(query as Record<string, unknown>)[`${String(field.code)}End`] = ''
            }
        })
    }

    async function loadOptions(field: SystemQueryFieldDefinition<T>, loadMore = false) {
        const code = String(field.code)
        const dataSource = field.dataSource || ''
        const stateKey = field.optionStateKey || dataSource
        // 依赖字段为空时仍然请求数据源，后端按缺少筛选参数返回全部选项。
        // 这样页面管理的菜单编号、父页面不会因为系统编号未输入/未选中而没有候选数据。
        if (!dataSource) {
            return
        }
        if (field.dataType === DataType.ARRAY) {
            return
        }
        if (field.dataType !== DataType.API && loadedStateKeys.get(code) === stateKey) {
            return
        }
        if (loadingCodes.has(code) || loadingMoreCodes.has(code)) {
            return
        }
        if (loadMore && hasMoreCodes.get(code) !== true) {
            return
        }
        const loadingSet = loadMore ? loadingMoreCodes : loadingCodes
        loadingSet.add(code)
        try {
            if (field.dataType === DataType.API) {
                const pageNum = loadMore ? (apiPages.get(code) || 1) + 1 : 1
                const result = await getCommonApiOptions(dataSource, pageNum, field.apiParams)
                const previous = loadMore ? optionByCode.get(code) || [] : []
                const merged = [...previous, ...result.rows]
                optionByCode.set(code, [...new Map(merged.map(item => [String(item.value), item])).values()])
                apiPages.set(code, result.pageNum)
                hasMoreCodes.set(code, result.hasMore)
            } else {
                optionByCode.set(code, await getCommonEnumOptions(dataSource, enumServicePrefix))
            }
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
        if (field.dataType !== DataType.API) {
            return Promise.resolve()
        }
        return loadOptions(field, true)
    }

    watch(() => `${permissionReady.value}:${availableFields.value.map(field => field.code).join('|')}`,
        synchronizeSelection, {immediate: true})

    watch(
        () => selectedFields.value
            .filter(field => field.type === 'select' && field.dataType !== DataType.BOOLEAN)
            .map(field => `${String(field.code)}=${field.dataType}:${field.optionStateKey}:${field.apiParamsReady}`)
            .sort().join('|'),
        () => {
            selectedFields.value.filter(field => field.type === 'select' && field.dataType !== DataType.BOOLEAN)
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
