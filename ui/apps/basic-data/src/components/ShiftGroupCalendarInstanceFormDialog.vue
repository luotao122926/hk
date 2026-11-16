<script setup lang="ts">
import {reactive, shallowRef, watch} from 'vue'
import {createEmptyShiftGroupCalendarInstance, getCommonApiOptions, type LabelValue, type ShiftGroupCalendarInstanceRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ShiftGroupCalendarInstanceRow}>()
const emit = defineEmits<{close: []; submit: [payload: ShiftGroupCalendarInstanceRow]}>()
const model = reactive(createEmptyShiftGroupCalendarInstance())
const optionError = shallowRef('')
const shifts = reactive({options: [] as LabelValue<number>[], page: 0, more: true, loading: false})

async function loadOptions() {
  const state = shifts
  if (state.loading || !state.more) return
  state.loading = true
  try {
    const result = await getCommonApiOptions<number>('/basic-data/shiftRule/labelValueOptions', state.page + 1, {}, false)
    state.options = [...new Map([...state.options, ...result.rows].map(option => [option.value, option])).values()]
    state.page = result.pageNum
    state.more = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载规则选项失败'
  } finally {
    state.loading = false
  }
}
watch(() => props.modelValue, value => {
  Object.assign(model, createEmptyShiftGroupCalendarInstance(), value)
  if (value.shiftRuleId && value.shiftRuleName && !shifts.options.some(option => option.value === value.shiftRuleId)) {
    shifts.options.unshift({value: value.shiftRuleId, label: `${value.shiftRuleName}（${value.shiftRuleCode}）`})
  }
}, {immediate: true, deep: true})
watch(() => props.open, open => {
  if (!open) return
  optionError.value = ''
  if (!shifts.page) void loadOptions()
}, {immediate: true})
function selectShift(value: unknown) {
  const label = shifts.options.find(option => option.value === value)?.label || ''
  const match = /^(.*)（(.*)）$/.exec(label)
  model.shiftRuleCode = match?.[2] || ''
  model.shiftRuleName = match?.[1] || ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="班组日历实例" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="calDate">
        <span>日期</span><SystemDatePicker v-model="model.calDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveAvailableHours">
        <span>有效可用小时数</span><input v-model="model.effectiveAvailableHours" type="number" readonly placeholder="保存时根据可用时间段计算"/>
      </label>
      <label class="system-dialog-field" data-column-code="shiftRuleId">
        <span>班次规则</span>
        <SystemPagedSelectField v-model="model.shiftRuleId" :options="shifts.options" :has-more="shifts.more"
                                :loading-more="shifts.loading" @change="selectShift" @load-more="loadOptions()" placeholder="请选择班次规则"/>
      </label>
      <label class="system-dialog-field" data-column-code="generatedAt">
        <span>日期内可用时间</span><textarea v-model="model.generatedAt" maxlength="2000" rows="3"/>
      </label>
      <label class="system-dialog-field" data-column-code="status"><span>启停状态</span><BasicDataStatusSwitch v-model="model.status"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/></label>
    </div>
  </BasicDataFormDialog>
</template>
