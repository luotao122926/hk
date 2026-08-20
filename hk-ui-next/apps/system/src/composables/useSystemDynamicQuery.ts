import {computed, inject, reactive, ref, watch} from 'vue'
import {getCommonApiOptions, getCommonEnumOptions, type PermissionColumn} from '@hk/core'
import {SYSTEM_PAGE_ACCESS_KEY} from './systemPageAccess'
import type {SystemQueryControlType, SystemQueryFieldDefinition} from '../types/systemDynamicQuery'

function isEmptyQueryValue(value: unknown) {
  return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0)
}

function resolveControlType(column: PermissionColumn): SystemQueryControlType {
  const dataType = String(column.dataType || 'STRING').toUpperCase()
  if (dataType === 'NUMBER') return 'number'
  if (dataType === 'ENUM' || dataType === 'API' || dataType === 'BOOLEAN') return 'select'
  if (dataType === 'DATE' || dataType === 'DATA') return 'date'
  if (dataType === 'DATETIME') return 'datetime-local'
  return 'text'
}

function toQueryField<T extends Record<string, unknown>>(
    column: PermissionColumn,
    enumOptions: Map<string, SystemQueryFieldDefinition<T>['options']>,
    loadingEnums: Set<string>,
    loadingMoreSources: Set<string>,
    hasMoreSources: Map<string, boolean>
): SystemQueryFieldDefinition<T> {
  const dataType = String(column.dataType || 'STRING').toUpperCase()
  const dataSource = String(column.dataSource || '').trim()
  return {
    code: column.code as Extract<keyof T, string>,
    label: column.name,
    type: resolveControlType(column),
    options: dataType === 'BOOLEAN'
        ? [{value: 'true', label: '是'}, {value: 'false', label: '否'}]
        : dataType === 'ENUM' || dataType === 'API' ? enumOptions.get(dataSource) || [] : undefined,
    optionsLoading: (dataType === 'ENUM' || dataType === 'API') && loadingEnums.has(dataSource),
    optionsLoadingMore: dataType === 'API' && loadingMoreSources.has(dataSource),
    optionsHasMore: dataType === 'API' && hasMoreSources.get(dataSource) === true,
    dataSource: dataType === 'ENUM' || dataType === 'API' ? dataSource : undefined,
    dataType
  }
}

export function useSystemDynamicQuery<T extends Record<string, unknown>>(query: T) {
  const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined)
  const enumOptions = reactive(new Map<string, SystemQueryFieldDefinition<T>['options']>())
  const loadingEnums = reactive(new Set<string>())
  const loadingMoreSources = reactive(new Set<string>())
  const apiPages = reactive(new Map<string, number>())
  const hasMoreSources = reactive(new Map<string, boolean>())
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
        .map(column => toQueryField<T>(column, enumOptions, loadingEnums, loadingMoreSources, hasMoreSources))
  })
  const selectedCodes = ref<string[]>([])
  const initialized = ref(false)

  function synchronizeSelection() {
    if (!permissionReady.value) return
    const available = new Set<string>(availableFields.value.map(field => field.code))
    const selected = selectedCodes.value.filter(code => available.has(code))
    const defaults = availableFields.value
        .filter(field => field.defaultSelected !== false)
        .slice(0, 3)
        .map(field => field.code)
    selectedCodes.value = initialized.value ? selected : defaults
    initialized.value = true
  }

  const selectedFields = computed(() => {
    const selected = new Set(selectedCodes.value)
    return availableFields.value.filter(field => selected.has(field.code))
  })

  function setSelectedCodes(codes: string[]) {
    const available = new Set<string>(availableFields.value.map(field => field.code))
    const next = [...new Set(codes)].filter(code => available.has(code))
    const removed = selectedCodes.value.filter(code => !next.includes(code))
    removed.forEach(code => {
      ;(query as Record<string, unknown>)[code] = ''
    })
    selectedCodes.value = next
  }

  function buildRequestBody() {
    return Object.fromEntries(
        Object.entries(query).filter(([, value]) => !isEmptyQueryValue(value))
    ) as Partial<T>
  }

  function prepareSearch() {
    if ('pageNum' in query) {
      ;(query as Record<string, unknown>).pageNum = 1
    }
    return buildRequestBody()
  }

  function clearAvailableValues() {
    availableFields.value.forEach(field => {
      ;(query as Record<string, unknown>)[field.code] = ''
    })
  }

  async function loadOptions(dataSource: string, dataType?: string, loadMore = false) {
    if (!dataSource) return
    if (dataType !== 'API' && (enumOptions.has(dataSource) || loadingEnums.has(dataSource))) return
    if (dataType === 'API' && (loadingEnums.has(dataSource) || loadingMoreSources.has(dataSource))) return
    if (loadMore && hasMoreSources.get(dataSource) !== true) return
    const loadingSet = loadMore ? loadingMoreSources : loadingEnums
    loadingSet.add(dataSource)
    try {
      if (dataType === 'API') {
        const pageNum = loadMore ? (apiPages.get(dataSource) || 1) + 1 : 1
        const result = await getCommonApiOptions(dataSource, pageNum)
        const previous = loadMore ? enumOptions.get(dataSource) || [] : []
        const merged = [...previous, ...result.rows]
        enumOptions.set(dataSource, [...new Map(merged.map(item => [String(item.value), item])).values()])
        apiPages.set(dataSource, result.pageNum)
        hasMoreSources.set(dataSource, result.hasMore)
      } else {
        enumOptions.set(dataSource, await getCommonEnumOptions(dataSource))
      }
    } finally {
      loadingSet.delete(dataSource)
    }
  }

  function loadMoreOptions(field: SystemQueryFieldDefinition<T>) {
    if (field.dataType !== 'API' || !field.dataSource) return Promise.resolve()
    return loadOptions(field.dataSource, field.dataType, true)
  }

  watch(
      () => `${permissionReady.value}:${availableFields.value.map(field => field.code).join('|')}`,
      synchronizeSelection,
      {immediate: true}
  )

  watch(
      () => selectedFields.value
          .filter(field => field.type === 'select')
          .map(field => field.dataSource || '')
          .filter(Boolean)
          .sort()
          .join('|') || '',
      sources => {
        sources.split('|').filter(Boolean).forEach(source => {
          const field = selectedFields.value.find(item => item.dataSource === source)
          void loadOptions(source, field?.dataType).catch(() => undefined)
        })
      },
      {immediate: true}
  )

  return {
    availableFields,
    selectedCodes,
    selectedFields,
    setSelectedCodes,
    buildRequestBody,
    prepareSearch,
    clearAvailableValues,
    synchronizeSelection,
    loadMoreOptions
  }
}
