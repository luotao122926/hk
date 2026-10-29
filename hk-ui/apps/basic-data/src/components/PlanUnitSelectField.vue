<script lang="ts" setup>
import {computed, ref, shallowRef, watch} from 'vue'
import {getCommonApiOptions, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'

const props = defineProps<{ modelValue: number | null }>()
const emit = defineEmits<{ 'update:modelValue': [value: number | null] }>()
const rows = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loading = shallowRef(false)
const errorMessage = shallowRef('')
const options = computed(() => props.modelValue != null && !rows.value.some(row => String(row.value) === String(props.modelValue))
    ? [{value: props.modelValue, label: '未找到计划单元'}, ...rows.value] : rows.value)

async function loadMore() {
  if (loading.value || !hasMore.value) {
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/planUnit/labelValueOptions', page.value + 1, {}, false)
    rows.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载计划单元失败'
  } finally {
    loading.value = false
  }
}

watch(() => props.modelValue, () => {
  if (page.value === 0) {
    void loadMore()
  }
}, {immediate: true})
</script>

<template>
  <SystemPagedSelectField :has-more="hasMore" :loading-more="loading" :model-value="modelValue" :options="options"
                          placeholder="请选择计划单元" @load-more="loadMore"
                          @update:model-value="emit('update:modelValue', $event == null ? null : Number($event))"/>
  <span v-if="errorMessage" role="alert">{{ errorMessage }}</span>
</template>
