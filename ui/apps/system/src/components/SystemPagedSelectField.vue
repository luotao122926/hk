<script lang="ts" setup>
import type {SystemSelectOption} from './SystemSelectField.vue'
import SystemSelectField from './SystemSelectField.vue'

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
  searchable?: boolean
}>(), {options: () => [], clearable: true, loadingMore: false, hasMore: false, searchable: false, size: 'default'})

const emit = defineEmits<{
  'update:modelValue': [value: string | number | Array<string | number> | null]
  change: [value: string | number | Array<string | number> | null]
  'load-more': []
}>()
</script>

<template>
  <SystemSelectField v-bind="$props" @change="emit('change', $event)"
                     @update:model-value="emit('update:modelValue', $event)" @load-more="emit('load-more')"/>
</template>
