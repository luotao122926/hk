<script lang="ts" setup>
import {onMounted, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {getCommonApiOptions, type LabelValue, showError} from '@hk/core'
import SystemPagedSelectField from '../../../../system/src/components/SystemPagedSelectField.vue'

withDefaults(defineProps<{
  modelValue?: string | number | Array<string | number> | null
  multiple?: boolean
  disabled?: boolean
}>(), {modelValue: null, multiple: false, disabled: false})
defineEmits<{ 'update:modelValue': [value: string | number | Array<string | number> | null] }>()
const options = ref<LabelValue[]>([])
const loading = shallowRef(false)
const hasMore = shallowRef(false)
const pageNum = shallowRef(0)

async function loadMore() {
  if (loading.value || (pageNum.value > 0 && !hasMore.value)) {
    return
  }
  loading.value = true
  try {
    const response = await getCommonApiOptions(`${runtimeEnv.prefixes.system}/user/options`, pageNum.value + 1)
    options.value = [...new Map([...options.value, ...response.rows].map(option =>
        [String(option.value), {...option, value: String(option.value)}])).values()]
    pageNum.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '人员选项加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => void loadMore())
</script>

<template>
  <SystemPagedSelectField :disabled="disabled" :has-more="hasMore" :loading-more="loading"
                          :model-value="modelValue" :multiple="multiple" :options="options"
                          placeholder="请选择人员" @load-more="loadMore"
                          @update:model-value="$emit('update:modelValue', $event)"/>
</template>
