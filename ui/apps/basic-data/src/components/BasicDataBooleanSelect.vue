<script lang="ts" setup>
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const model = defineModel<string>({required: true})
const props = withDefaults(defineProps<{
  allLabel?: string
  trueLabel?: string
  falseLabel?: string
}>(), {
  allLabel: '全部',
  trueLabel: '是',
  falseLabel: '否'
})

const options = [
  {value: '', label: props.allLabel},
  {value: '1', label: props.trueLabel},
  {value: '0', label: props.falseLabel}
]
</script>

<template>
  <SystemSelectField v-model="model" :options="options" :placeholder="allLabel"/>
</template>
