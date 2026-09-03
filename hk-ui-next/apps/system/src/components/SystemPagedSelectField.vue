<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import type {SystemSelectOption} from './SystemSelectField.vue'

withDefaults(defineProps<{
  modelValue?: string | number | Array<string | number> | null
  options?: SystemSelectOption[] | Array<string | number>
  placeholder?: string
  disabled?: boolean
  multiple?: boolean
  clearable?: boolean
  size?: 'default' | 'small'
  optionValue?: string
  optionLabel?: string
  loadingMore?: boolean
  hasMore?: boolean
}>(), {options: () => [], clearable: true, loadingMore: false, hasMore: false, size: 'default'})

const emit = defineEmits<{
  'update:modelValue': [value: string | number | Array<string | number> | null]
  change: [value: string | number | Array<string | number> | null]
  'load-more': []
}>()
</script>

<template>
  <SystemSelectField v-bind="$props" @update:model-value="emit('update:modelValue', $event)"
                     @change="emit('change', $event)" @load-more="emit('load-more')"/>
</template>
