import {
    type DataScopeCondition,
    type DataScopeMetadata,
    DataType,
    getCommonApiOptions,
    getCommonEnumOptions,
    type LabelValue
} from '@hk/core'
import {computed, onBeforeUnmount, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {parseSystemApiDataSourceParams, resolveSystemApiDataSourceParams} from './systemApiDataSource'

export function useDataScopeConditionOptions(props: {
    readonly modelValue: DataScopeCondition;
    readonly metadata: DataScopeMetadata
}) {
    const column = computed(() => props.metadata.columns.find(item => String(item.pageId) === String(props.modelValue.pageId)
        && String(item.id) === String(props.modelValue.columnId)))
    const dataType = computed(() => column.value?.dataType || props.modelValue.dataType || DataType.STRING)
    const options = ref<LabelValue[]>([])
    const loading = shallowRef(false)
    const hasMore = shallowRef(false)
    const optionError = shallowRef('')
    const pageNum = shallowRef(0)
    let generation = 0
    onBeforeUnmount(() => {
        generation += 1
    })

    async function loadMore() {
        if (loading.value || !hasMore.value || !column.value?.dataSource) {
            return
        }
        const current = generation
        loading.value = true
        optionError.value = ''
        try {
            const parameters = resolveSystemApiDataSourceParams(parseSystemApiDataSourceParams(column.value.dataSourceParams), {form: props.modelValue as unknown as Record<string, unknown>})
            if (!parameters.ready) {
                throw new Error('此数据来源需要额外业务参数，请先完善参数来源')
            }
            const result = await getCommonApiOptions(column.value.dataSource, pageNum.value + 1, parameters.params, false)
            if (current !== generation) {
                return
            }
            const merged = new Map(options.value.map(item => [String(item.value), item]))
            result.rows.forEach(item => merged.set(String(item.value), {...item, value: String(item.value)}))
            options.value = [...merged.values()]
            pageNum.value = result.pageNum
            hasMore.value = result.hasMore
        } catch (error) {
            if (current === generation) {
                optionError.value = error instanceof Error ? error.message : '选项加载失败'
            }
        } finally {
            if (current === generation) {
                loading.value = false
            }
        }
    }

    async function reload() {
        const current = ++generation
        loading.value = false
        pageNum.value = 0
        hasMore.value = false
        optionError.value = ''
        options.value = props.modelValue.valueContent.map((value, index) => ({
            value,
            label: props.modelValue.valueLabels?.[index] || '已选值'
        }))
        if (dataType.value === DataType.BOOLEAN) {
            options.value = [{value: '0', label: '否'}, {value: '1', label: '是'}]
        } else if (dataType.value === DataType.ENUM && column.value?.dataSource) {
            loading.value = true
            try {
                const page = props.metadata.pages.find(item => String(item.id) === String(props.modelValue.pageId))
                const module = page?.component?.split('/')[0]?.replace(/^hk-/, '').replace(/-/g, '').toLowerCase()
                const servicePrefix = Object.entries(runtimeEnv.prefixes)
                    .find(([key]) => key.toLowerCase() === module)?.[1] || runtimeEnv.prefixes.system
                const result = await getCommonEnumOptions(column.value.dataSource, servicePrefix, false)
                if (current === generation) {
                    const merged = new Map(options.value.map(item => [String(item.value), item]))
                    result.forEach(item => merged.set(String(item.value), item))
                    options.value = [...merged.values()]
                }
            } catch (error) {
                if (current === generation) {
                    optionError.value = error instanceof Error ? error.message : '枚举加载失败'
                }
            } finally {
                if (current === generation) {
                    loading.value = false
                }
            }
        } else if (dataType.value === DataType.API) {
            hasMore.value = true
            await loadMore()
        }
    }

    watch(() => [props.modelValue.columnId, column.value?.dataSource, column.value?.dataSourceParams], reload, {immediate: true})

    return {options, loading, hasMore, optionError, loadMore, reload}
}

