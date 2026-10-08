import {readonly, shallowRef} from 'vue'
import {getCommonEnumOptions, showError, type LabelValue} from '@hk/core'
import {runtimeEnv} from '@hk/config/runtime'

const ENUM_NAME = 'WorkflowBusinessTypeEnum'

export function useWorkflowBusinessTypeOptions() {
  const options = shallowRef<LabelValue<string>[]>([])
  const loading = shallowRef(false)

  async function load() {
    if (loading.value || options.value.length > 0) return
    loading.value = true
    try {
      options.value = await getCommonEnumOptions(ENUM_NAME, runtimeEnv.prefixes.workflow)
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '业务类型选项加载失败')
    } finally {
      loading.value = false
    }
  }

  function getLabel(code?: string) {
    if (!code) return ''
    return options.value.find(option => option.value === code)?.label || code
  }

  return {
    options: readonly(options),
    loading: readonly(loading),
    load,
    getLabel
  }
}
