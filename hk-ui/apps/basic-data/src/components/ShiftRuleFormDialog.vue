<script setup lang="ts">
import {reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyShiftRule, getCommonApiOptions, type LabelValue, type ShiftRuleRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ShiftRuleRow
}>()
const emit = defineEmits<{close: []; submit: [payload: ShiftRuleRow]}>()
const model = reactive<ShiftRuleRow>(createEmptyShiftRule())
const relatedOptions = ref<LabelValue<string>[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const optionLoading = shallowRef(false)
const optionError = shallowRef('')

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyShiftRule(), value)
}, {immediate: true, deep: true})

async function loadRelatedOptions() {
  if (optionLoading.value || !hasMore.value) {
    return
  }
  optionLoading.value = true
  try {
    const result = await getCommonApiOptions<string>('/basic-data/resourcePool/labelValueOptions', pageNum.value + 1, {}, false)
    relatedOptions.value = [...new Map([...relatedOptions.value, ...result.rows]
        .map(option => [option.value, option])).values()]
    pageNum.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    optionLoading.value = false
  }
}

watch(() => [props.open, props.modelValue.poolCode] as const, async ([open]) => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      pageNum.value === 0 ? loadRelatedOptions() : Promise.resolve(),

    ])
    const code = model.poolCode
    if (code && !relatedOptions.value.some(option => option.value === code)) {
      relatedOptions.value.unshift({label: model.poolName || code, value: code})
    }
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="班次规则" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池编码</span>
        <SystemPagedSelectField v-model="model.poolCode" :options="relatedOptions" :has-more="hasMore"
                                :loading-more="optionLoading" @load-more="loadRelatedOptions" placeholder="请选择资源池"/>
      </label>
      <label class="system-dialog-field" data-column-code="startDate">
        <span>起始日期</span>
        <SystemDatePicker v-model="model.startDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="endDate">
        <span>截止日期</span>
        <SystemDatePicker v-model="model.endDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="shiftHoursPerDay">
        <span>每天班次时长（小时）</span>
        <input v-model="model.shiftHoursPerDay" type="number" min="0.0001" max="99999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>启停状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
