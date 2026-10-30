<script setup lang="ts">
import {reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyExceptionCalendar, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type ExceptionCalendarRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ExceptionCalendarRow
}>()
const emit = defineEmits<{close: []; submit: [payload: ExceptionCalendarRow]}>()
const model = reactive<ExceptionCalendarRow>(createEmptyExceptionCalendar())
const relatedOptions = ref<LabelValue<string>[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const optionLoading = shallowRef(false)
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyExceptionCalendar(), value)
}, {immediate: true, deep: true})

async function loadRelatedOptions() {
  if (optionLoading.value || !hasMore.value) {
    return
  }
  optionLoading.value = true
  try {
    const result = await getCommonApiOptions<string>('/basic-data/resource/labelValueOptions', pageNum.value + 1, {}, false)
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

watch(() => [props.open, props.modelValue.resourceCode] as const, async ([open]) => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      pageNum.value === 0 ? loadRelatedOptions() : Promise.resolve(),
      getCommonEnumOptions('ExceptionCalendarSourceType', runtimeEnv.prefixes.basicData, false).then(options => {
        enumOptions.value.ExceptionCalendarSourceType = options
      }),
    ])
    const code = model.resourceCode
    if (code && !relatedOptions.value.some(option => option.value === code)) {
      relatedOptions.value.unshift({label: model.resourceName || code, value: code})
    }
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="异常日历" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="resourceCode">
        <span>资源编码</span>
        <SystemPagedSelectField v-model="model.resourceCode" :options="relatedOptions" :has-more="hasMore"
                                :loading-more="optionLoading" @load-more="loadRelatedOptions" placeholder="请选择资源"/>
      </label>
      <label class="system-dialog-field" data-column-code="rule">
        <span>规则</span>
        <input v-model.trim="model.rule" maxlength="100"/>
      </label>
      <label class="system-dialog-field" data-column-code="maintenanceHours">
        <span>维护保养时长（小时）</span>
        <input v-model="model.maintenanceHours" type="number" min="0" max="99999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="sourceType">
        <span>来源</span>
        <SystemSelectField v-model="model.sourceType" :options="enumOptions.ExceptionCalendarSourceType || []"/>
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
