<script setup lang="ts">
import {reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {createEmptyHolidayRule, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type HolidayRuleRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: HolidayRuleRow
}>()
const emit = defineEmits<{close: []; submit: [payload: HolidayRuleRow]}>()
const model = reactive<HolidayRuleRow>(createEmptyHolidayRule())
const relatedOptions = ref<LabelValue<string>[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const optionLoading = shallowRef(false)
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyHolidayRule(), value)
}, {immediate: true, deep: true})

async function loadRelatedOptions() {
  if (optionLoading.value || !hasMore.value) {
    return
  }
  optionLoading.value = true
  try {
    const result = await getCommonApiOptions<string>('/basic-data/organization/codeLabelValueOptions', pageNum.value + 1, {}, false)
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

watch(() => [props.open, props.modelValue.orgCode] as const, async ([open]) => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      pageNum.value === 0 ? loadRelatedOptions() : Promise.resolve(),
      getCommonEnumOptions('ExceptionCalendarRecurrenceType', runtimeEnv.prefixes.basicData, false).then(options => {
        enumOptions.value.ExceptionCalendarRecurrenceType = options
      }),
    ])
    const code = model.orgCode
    if (code && !relatedOptions.value.some(option => option.value === code)) {
      relatedOptions.value.unshift({label: model.orgName || code, value: code})
    }
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})
function changeRecurrence() {
  model.specificDate = null
  model.weekDay = null
  model.monthDay = null
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="假日规则" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="ruleCode"><span>规则编码</span><input v-model.trim="model.ruleCode" maxlength="20"/></label>
      <label class="system-dialog-field" data-column-code="ruleName"><span>规则名称</span><input v-model.trim="model.ruleName" maxlength="100"/></label>
      <label class="system-dialog-field" data-column-code="orgCode">
        <span>组织编码</span>
        <SystemPagedSelectField v-model="model.orgCode" :options="relatedOptions" :has-more="hasMore"
                                :loading-more="optionLoading" @load-more="loadRelatedOptions" placeholder="请选择组织"/>
      </label>
      <label class="system-dialog-field" data-column-code="recurrenceType"><span>日期模式</span><SystemSelectField v-model="model.recurrenceType" :options="enumOptions.ExceptionCalendarRecurrenceType || []" @change="changeRecurrence"/></label>
      <label v-if="model.recurrenceType === 'ONCE'" class="system-dialog-field" data-column-code="specificDate"><span>指定日期</span><SystemDatePicker v-model="model.specificDate" type="date"/></label>
      <label v-if="model.recurrenceType === 'WEEKLY'" class="system-dialog-field" data-column-code="weekDay"><span>星期几（1周一，7周日）</span><input v-model.number="model.weekDay" type="number" min="1" max="7" step="1"/></label>
      <label v-if="model.recurrenceType === 'MONTHLY'" class="system-dialog-field" data-column-code="monthDay"><span>每月几号</span><input v-model.number="model.monthDay" type="number" min="1" max="31" step="1"/></label>
      <label class="system-dialog-field" data-column-code="effectiveFrom"><span>生效开始日期</span><SystemDatePicker v-model="model.effectiveFrom" type="date"/></label>
      <label class="system-dialog-field" data-column-code="effectiveTo"><span>生效结束日期</span><SystemDatePicker v-model="model.effectiveTo" type="date"/></label>
      <label class="system-dialog-field" data-column-code="timeRanges"><span>放假时间段</span><textarea v-model="model.timeRanges" maxlength="2000" rows="3" placeholder="08:00:00-12:00:00,13:00:00-17:00:00"/></label>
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
