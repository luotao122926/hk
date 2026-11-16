<script lang="ts" setup>
import {computed} from 'vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const model = defineModel<string>({required: true})
const props = withDefaults(defineProps<{
  allLabel?: string
  enabledLabel?: string
  disabledLabel?: string
  includeAll?: boolean
}>(), {
  allLabel: '全部',
  enabledLabel: '启用',
  disabledLabel: '停用',
  includeAll: true
})

const options = computed(() => [
  ...(props.includeAll ? [{value: '', label: props.allLabel}] : []),
  {value: '0', label: props.enabledLabel},
  {value: '1', label: props.disabledLabel}
])
</script>

<template>
  <SystemSelectField v-model="model" :clearable="includeAll" :options="options"
                     :placeholder="includeAll ? allLabel : '请选择状态'"/>
</template>
