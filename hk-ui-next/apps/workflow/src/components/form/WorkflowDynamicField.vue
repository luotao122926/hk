<script setup lang="ts">
import {DataType, ApiDataSourceParamSource} from '@hk/core'
import {computed, ref, watch} from 'vue'
import {
  getCommonApiOptions,
  getCommonEnumOptions,
  parseArrayOptions,
  type ApiDataSourceParam,
  type LabelValue,
  type WorkflowDataField
} from '@hk/core'
import WorkflowFieldRenderer from './WorkflowFieldRenderer.vue'

const props = withDefaults(defineProps<{
  field: WorkflowDataField
  modelValue?: unknown
  formData?: Record<string, unknown>
  disabled?: boolean
  enumServicePrefix?: string
}>(), {modelValue: undefined, formData: () => ({}), disabled: false, enumServicePrefix: '/system'})

const emit = defineEmits<{
  'update:modelValue': [value: unknown]
  'update:displayValue': [value: unknown]
}>()
const options = ref<LabelValue[]>([])
const loading = ref(false)

const sourceSignature = computed(() => JSON.stringify({
  type: props.field.dataType,
  source: props.field.dataSource,
  params: props.field.dataSourceParams,
  form: props.formData
}))

function resolveParams(definitions: ApiDataSourceParam[] = []) {
  const params: Record<string, unknown> = {}
  let ready = true
  definitions.forEach(definition => {
    let value: unknown
    if (definition.source === ApiDataSourceParamSource.FIXED) {
      value = definition.value
    }
    else if (definition.source === ApiDataSourceParamSource.FORM_FIELD) {
      value = props.formData[definition.sourceField || '']
    }
    if (value === undefined || value === null || value === '') {
      if (definition.required) {
        ready = false
      }
      return
    }
    params[definition.name] = Array.isArray(value) ? value[0] : value
  })
  return {params, ready}
}

async function loadOptions() {
  if (!props.field.dataSource) {
    return
  }
  loading.value = true
  try {
    if (props.field.dataType === DataType.ARRAY) {
      options.value = parseArrayOptions(props.field.dataSource)
    } else if (props.field.dataType === DataType.ENUM) {
      options.value = await getCommonEnumOptions(props.field.dataSource, props.enumServicePrefix)
    } else if (props.field.dataType === DataType.API) {
      const resolved = resolveParams(props.field.dataSourceParams)
      options.value = resolved.ready
        ? (await getCommonApiOptions(props.field.dataSource, 1, resolved.params)).rows
        : []
    }
  } finally {
    loading.value = false
  }
}

function updateValue(value: unknown) {
  emit('update:modelValue', value)
  if (!new Set<string>([DataType.ARRAY, DataType.ENUM, DataType.API]).has(props.field.dataType)) {
    return
  }
  const selected = Array.isArray(value) ? value : [value]
  const labels = selected.map(item => options.value.find(option => String(option.value) === String(item))?.label ?? String(item))
  emit('update:displayValue', Array.isArray(value) ? labels : labels[0])
}

watch(sourceSignature, () => void loadOptions(), {immediate: true})
</script>

<template>
  <WorkflowFieldRenderer :disabled="disabled || loading" :field="field" :model-value="modelValue"
                         :options="options" @update:model-value="updateValue"/>
</template>
