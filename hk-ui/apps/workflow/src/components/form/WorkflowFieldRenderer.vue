<script lang="ts" setup>
import {DataType, type LabelValue, parseArrayOptions, type WorkflowDataField} from '@hk/core'
import {computed} from 'vue'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue'

const props = withDefaults(defineProps<{
  field: WorkflowDataField
  modelValue?: unknown
  disabled?: boolean
  options?: LabelValue[]
}>(), {modelValue: undefined, disabled: false, options: () => []})

const emit = defineEmits<{ 'update:modelValue': [value: unknown] }>()
const fieldOptions = computed(() => props.field.dataType === DataType.ARRAY
    ? parseArrayOptions(props.field.dataSource)
    : props.options)
const inputType = computed(() => {
  if (props.field.component === 'date') {
    return 'date'
  }
  if (props.field.component === 'datetime') {
    return 'datetime-local'
  }
  if (props.field.dataType === DataType.NUMBER) {
    return 'number'
  }
  return 'text'
})

function update(event: Event) {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
  if (target instanceof HTMLSelectElement && target.multiple) {
    emit('update:modelValue', Array.from(target.selectedOptions).map(option => option.value))
    return
  }
  if (props.field.dataType === DataType.NUMBER) {
    emit('update:modelValue', target.value === '' ? undefined : Number(target.value))
  } else {
    emit('update:modelValue', target.value)
  }
}

function updateCheckbox(optionValue: string | number, checked: boolean) {
  const current = Array.isArray(props.modelValue) ? [...props.modelValue] : []
  const next = checked
      ? [...current.filter(item => String(item) !== String(optionValue)), optionValue]
      : current.filter(item => String(item) !== String(optionValue))
  emit('update:modelValue', next)
}
</script>

<template>
  <p v-if="field.component === 'description'" class="workflow-field-description">{{
      field.placeholder || field.label
    }}</p>
  <textarea v-else-if="field.component === 'textarea'" :disabled="disabled" :maxlength="field.props?.maxLength"
            :placeholder="field.placeholder" :value="String(modelValue ?? '')" class="workflow-textarea"
            @input="update"/>
  <label v-else-if="field.component === 'switch'" class="workflow-switch">
    <input :checked="Boolean(modelValue)" :disabled="disabled" type="checkbox"
           @change="$emit('update:modelValue', ($event.target as HTMLInputElement).checked)">
    <span>{{ modelValue ? '是' : '否' }}</span>
  </label>
  <div v-else-if="field.component === 'radio'" class="workflow-option-list">
    <label v-for="option in fieldOptions" :key="String(option.value)">
      <input :checked="String(modelValue ?? '') === String(option.value)" :disabled="disabled" :name="field.key"
             type="radio" @change="$emit('update:modelValue', option.value)"> {{ option.label }}
    </label>
  </div>
  <div v-else-if="field.component === 'checkbox'" class="workflow-option-list">
    <label v-for="option in fieldOptions" :key="String(option.value)">
      <input :checked="Array.isArray(modelValue) && modelValue.some(item => String(item) === String(option.value))"
             :disabled="disabled"
             type="checkbox" @change="updateCheckbox(option.value, ($event.target as HTMLInputElement).checked)">
      {{ option.label }}
    </label>
  </div>
  <SystemSelectField v-else-if="['select','user','users','department','departments'].includes(field.component)"
                     :clearable="true" :disabled="disabled"
                     :model-value="(modelValue as string | number | Array<string | number> | null) || null"
                     :multiple="['users','departments'].includes(field.component)"
                     :options="fieldOptions" :placeholder="field.placeholder || '请选择'" option-label="label"
                     option-value="value"
                     @update:model-value="$emit('update:modelValue', $event)"/>
  <div v-else-if="['date-range','datetime-range'].includes(field.component)" class="workflow-range-field">
    <SystemDatePicker :disabled="disabled" :model-value="(modelValue as {start?: string} | undefined)?.start || ''"
                      :type="field.component === 'date-range' ? 'date' : 'datetime-local'" placeholder="开始日期"
                      @update:model-value="$emit('update:modelValue', {start: $event, end: (modelValue as {end?: string} | undefined)?.end || ''})"/>
    <span>至</span>
    <SystemDatePicker :disabled="disabled" :model-value="(modelValue as {end?: string} | undefined)?.end || ''"
                      :type="field.component === 'date-range' ? 'date' : 'datetime-local'" placeholder="结束日期"
                      @update:model-value="$emit('update:modelValue', {start: (modelValue as {start?: string} | undefined)?.start || '', end: $event})"/>
  </div>
  <input v-else :disabled="disabled" :max="field.props?.max" :maxlength="field.props?.maxLength" :min="field.props?.min"
         :minlength="field.props?.minLength" :placeholder="field.placeholder"
         :step="field.props?.scale === undefined ? undefined : 1 / 10 ** field.props.scale"
         :type="inputType" :value="modelValue as string | number | undefined"
         class="workflow-input" @input="update">
</template>

<style scoped>
.workflow-field-description {
  margin: 0;
  color: #657b87;
  font-size: 13px;
  line-height: 1.7;
}

.workflow-switch, .workflow-option-list {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 400;
  color: #365262;
}

.workflow-option-list {
  flex-wrap: wrap;
  min-height: 38px;
}

.workflow-range-field {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  gap: 8px;
}
</style>
