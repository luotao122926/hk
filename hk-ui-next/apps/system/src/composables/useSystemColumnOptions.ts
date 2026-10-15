import {DataType} from '@hk/core'
import {computed, inject, reactive, ref, shallowRef, watch} from 'vue'
import {routeLocationKey} from 'vue-router'
import {getCommonApiOptions, getCommonEnumOptions, parseArrayOptions, type LabelValue} from '@hk/core'
import {SYSTEM_PAGE_ACCESS_KEY} from './systemPageAccess'
import {
    parseSystemApiDataSourceParams,
    resolveSystemApiDataSourceParams,
    type SystemApiDataSourceScopes
} from './systemApiDataSource'

export interface UseSystemColumnOptionsConfig {
    enumServicePrefix: string
    scopes?: SystemApiDataSourceScopes
}

export function useSystemColumnOptions(
    columnCode: string,
    config: UseSystemColumnOptionsConfig
) {
    const route = inject(routeLocationKey, null)
    const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined)
    const options = ref<LabelValue[]>([])
    const loading = shallowRef(false)
    const loadingMore = shallowRef(false)
    const pageNum = shallowRef(0)
    const hasMore = shallowRef(false)
    const loadedKey = shallowRef('')
    const reactiveScopes = reactive(config.scopes || {})
    const routeQuery = computed<Record<string, unknown>>(() => route?.query || {})
    const routeParams = computed<Record<string, unknown>>(() => route?.params || {})
    const column = computed(() => pageAccess?.value.columns.find(item => String(item.code) === columnCode))
    const sourceState = computed(() => {
        const metadata = column.value
        const dataType = String(metadata?.dataType || '').toUpperCase()
        const dataSource = String(metadata?.dataSource || '').trim()
        const resolved = resolveSystemApiDataSourceParams(
            parseSystemApiDataSourceParams(metadata?.dataSourceParams),
            {...reactiveScopes, routeParams: routeParams.value, routeQuery: routeQuery.value}
        )
        return {
            dataType,
            dataSource,
            params: resolved.params,
            ready: resolved.ready,
            key: `${dataType}:${dataSource}:${config.enumServicePrefix}:${resolved.signature}`
        }
    })

    async function load(loadMore = false) {
        const source = sourceState.value
        if (!source.dataSource || !source.ready
            || (source.dataType !== DataType.API && source.dataType !== DataType.ENUM && source.dataType !== DataType.ARRAY)) {
          return
        }
        if (loading.value || loadingMore.value || (loadMore && !hasMore.value)) {
          return
        }
        if (!loadMore && loadedKey.value === source.key) {
          return
        }
        const stateKey = source.key
        if (loadMore) {
          loadingMore.value = true
        }
        else {
          loading.value = true
        }
        try {
            if (source.dataType === DataType.ARRAY) {
                options.value = parseArrayOptions(source.dataSource)
                pageNum.value = 1
                hasMore.value = false
            } else if (source.dataType === DataType.API) {
                const nextPage = loadMore ? pageNum.value + 1 : 1
                const result = await getCommonApiOptions(source.dataSource, nextPage, source.params)
                const merged = loadMore ? [...options.value, ...result.rows] : result.rows
                options.value = [...new Map(merged.map(item => [String(item.value), item])).values()]
                pageNum.value = result.pageNum
                hasMore.value = result.hasMore
            } else {
                options.value = await getCommonEnumOptions(source.dataSource, config.enumServicePrefix)
                pageNum.value = 1
                hasMore.value = false
            }
            loadedKey.value = stateKey
        } finally {
            loading.value = false
            loadingMore.value = false
        }
    }

    watch(() => sourceState.value.key, () => {
        options.value = []
        pageNum.value = 0
        hasMore.value = false
        loadedKey.value = ''
        void load().catch(() => undefined)
    }, {immediate: true})

    return {
        column,
        options,
        loading,
        loadingMore,
        hasMore,
        loadMore: () => load(true),
        reload: () => load(false)
    }
}
