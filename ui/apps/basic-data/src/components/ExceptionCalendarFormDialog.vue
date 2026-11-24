<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyExceptionCalendar, getCommonEnumOptions, listResourcePools, listResources, type LabelValue, type ExceptionCalendarRow} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ExceptionCalendarRow}>()
const emit = defineEmits<{close: []; submit: [payload: ExceptionCalendarRow]}>()
const model = reactive(createEmptyExceptionCalendar())
const selectedObjects = computed({
  get: () => model.objectId ? String(model.objectId).split(',') : [],
  set: (values: Array<string | number>) => { selectObject(values) }
})
const types = ref<LabelValue<string>[]>([])
const recurrences = ref<LabelValue<string>[]>([])
const optionError = shallowRef('')
const options = ref<LabelValue<string>[]>([])
const sources = new Map<string, {code: string; name: string}>()
const page = shallowRef(0)
const more = shallowRef(true)
const loadingOptions = shallowRef(false)
let revision = 0
async function loadOptions() {
  if (loadingOptions.value || !more.value) return
  const current = revision
  loadingOptions.value = true
  try {
    const result = model.objectType === 'RESOURCE_POOL'
      ? await listResourcePools({pageNum: page.value + 1, pageSize: 20})
      : await listResources({pageNum: page.value + 1, pageSize: 20})
    if (current !== revision) return
    for (const row of result.rows || []) {
      const item = row as unknown as {id: number; poolCode?: string; poolName?: string; resourceCode?: string; resourceName?: string}
      sources.set(String(item.id), {code: item.resourceCode || item.poolCode || '', name: item.resourceName || item.poolName || ''})
    }
    options.value = [...sources].map(([value, item]) => ({value, label: `${item.name}（${item.code}）`}))
    page.value++
    more.value = page.value * 20 < result.total
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载对象失败'
  } finally {
    if (current === revision) loadingOptions.value = false
  }
}
function resetOptions() {
  revision++
  loadingOptions.value = false
  page.value = 0
  more.value = true
  sources.clear()
  sources.set("*", {code: "*", name: model.objectType === "RESOURCE_POOL" ? "全部资源池" : "全部资源"})
  options.value = [...sources].map(([value, item]) => ({value, label: `${item.name}（${item.code}）`}))
}
function changeType() {
  model.objectId = null
  model.objectCode = ''
  model.objectName = ''
  resetOptions()
  void loadOptions()
}
function selectObject(value: unknown) {
  let ids = Array.isArray(value) ? value.map(String) : []
  if (ids.includes('*')) {
    ids = ids[ids.length - 1] === '*' ? ['*'] : ids.filter(id => id !== '*')
  }
  model.objectId = ids.length ? ids.join(',') : null
  model.objectCode = ids.map(id => sources.get(id)?.code || '').join(',')
  model.objectName = ids.map(id => sources.get(id)?.name || '').join(',')
}
watch(() => props.modelValue, value => {
  Object.assign(model, createEmptyExceptionCalendar(), value)
  resetOptions()
  if (value.objectId && value.objectCode) {
    model.objectId = String(value.objectId)
    const ids = String(value.objectId).split(',')
    const codes = value.objectCode.split(',')
    const names = (value.objectName || '').split(',')
    ids.forEach((id, index) => sources.set(id, {code: codes[index] || '', name: names[index] || ''}))
    options.value = [...sources].map(([value, item]) => ({value, label: `${item.name}（${item.code}）`}))
  }
  if (props.open) void loadOptions()
}, {immediate: true, deep: true})
watch(() => props.open, async open => {
  if (!open) return
  optionError.value = ''
  try {
    [types.value, recurrences.value] = await Promise.all([
      getCommonEnumOptions('CalendarObjectType', runtimeEnv.prefixes.basicData, false),
      getCommonEnumOptions('ExceptionCalendarRecurrenceType', runtimeEnv.prefixes.basicData, false)
    ])
  }
  catch (error) { optionError.value = error instanceof Error ? error.message : '加载对象类型失败' }
  if (!page.value) void loadOptions()
})
function changeRecurrence() {
  model.specificDate = null
  model.weekDay = null
  model.monthDay = null
}
</script>
<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="异常日历" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="ruleCode"><span>规则编码</span><input v-model.trim="model.ruleCode" maxlength="20"/></label>
      <label class="system-dialog-field" data-column-code="ruleName"><span>规则名称</span><input v-model.trim="model.ruleName" maxlength="100"/></label>
      <label class="system-dialog-field" data-column-code="objectType"><span>对象类型</span><SystemSelectField v-model="model.objectType" :options="types" @change="changeType"/></label>
      <label class="system-dialog-field" data-column-code="objectCode"><span>对象</span><SystemPagedSelectField v-model="selectedObjects" multiple :options="options" :has-more="more" :loading-more="loadingOptions" @load-more="loadOptions"/></label>
      <label class="system-dialog-field" data-column-code="objectCode"><span>对象编码</span><input v-model="model.objectCode" readonly/></label>
      <label class="system-dialog-field" data-column-code="objectName"><span>对象名称</span><input v-model="model.objectName" readonly/></label>
      <label class="system-dialog-field" data-column-code="recurrenceType"><span>日期模式</span><SystemSelectField v-model="model.recurrenceType" :options="recurrences" @change="changeRecurrence"/></label>
      <label v-if="model.recurrenceType === 'ONCE'" class="system-dialog-field" data-column-code="specificDate"><span>指定日期</span><SystemDatePicker v-model="model.specificDate" type="date"/></label>
      <label v-if="model.recurrenceType === 'WEEKLY'" class="system-dialog-field" data-column-code="weekDay"><span>星期几（1周一，7周日）</span><input v-model.number="model.weekDay" type="number" min="1" max="7" step="1"/></label>
      <label v-if="model.recurrenceType === 'MONTHLY'" class="system-dialog-field" data-column-code="monthDay"><span>每月几号</span><input v-model.number="model.monthDay" type="number" min="1" max="31" step="1"/></label>
      <label class="system-dialog-field" data-column-code="effectiveFrom"><span>生效开始日期</span><SystemDatePicker v-model="model.effectiveFrom" type="date"/></label>
      <label class="system-dialog-field" data-column-code="effectiveTo"><span>生效结束日期</span><SystemDatePicker v-model="model.effectiveTo" type="date"/></label>
      <label class="system-dialog-field" data-column-code="timeRanges"><span>异常时间段</span><textarea v-model="model.timeRanges" maxlength="2000" rows="3" placeholder="10:00:00-12:00:00,14:00:00-15:00:00"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>启停状态</span><BasicDataStatusSwitch v-model="model.status"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500"/></label>
    </div>
  </BasicDataFormDialog>
</template>
