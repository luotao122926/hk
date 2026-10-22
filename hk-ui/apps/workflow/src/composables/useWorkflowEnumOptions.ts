import {onMounted, readonly, shallowRef} from 'vue'
import {getCommonEnumOptions, type LabelValue, showError} from '@hk/core'
import {runtimeEnv} from '@hk/config/runtime'

/** 工作流下拉和展示共用服务端枚举，缓存按服务前缀和枚举名称隔离。 */
export function useWorkflowEnumOptions(enumName: string) {
    const options = shallowRef<LabelValue<string>[]>([])
    const loading = shallowRef(false)

    async function load() {
        if (loading.value || options.value.length > 0) {
            return
        }
        loading.value = true
        try {
            options.value = await getCommonEnumOptions(enumName, runtimeEnv.prefixes.workflow)
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '工作流枚举加载失败')
        } finally {
            loading.value = false
        }
    }

    function getLabel(code?: string) {
        if (!code) {
            return '-'
        }
        return options.value.find(option => option.value === code)?.label || code
    }

    onMounted(() => void load())
    return {options: readonly(options), loading: readonly(loading), load, getLabel}
}
