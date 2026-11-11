<script setup lang="ts">
import {reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyResourceCalendarInstance, getCommonEnumOptions, listResourcePools, listResources, type LabelValue, type ResourceCalendarInstanceRow} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ResourceCalendarInstanceRow}>()
const emit = defineEmits<{close: []; submit: [payload: ResourceCalendarInstanceRow]}>()
const model = reactive(createEmptyResourceCalendarInstance())
const types = ref<LabelValue<string>[]>([])
const optionError = shallowRef('')
const options = ref<LabelValue<number>[]>([])
const sources = new Map<number, {code: string; name: string}>()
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
      sources.set(item.id, {code: item.resourceCode || item.poolCode || '', name: item.resourceName || item.poolName || ''})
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
  options.value = []
}
function changeType() {
  model.objectId = null
  model.objectCode = ''
  model.objectName = ''
  resetOptions()
  void loadOptions()
}
function selectObject(value: unknown) {
  const source = sources.get(Number(value))
  model.objectCode = source?.code || ''
  model.objectName = source?.name || ''
}
watch(() => props.modelValue, value => {
  Object.assign(model, createEmptyResourceCalendarInstance(), value)
  resetOptions()
  if (value.objectId && value.objectCode) {
    sources.set(value.objectId, {code: value.objectCode, name: value.objectName})
    options.value = [{value: value.objectId, label: `${value.objectName}（${value.objectCode}）`}]
  }
  if (props.open) void loadOptions()
}, {immediate: true, deep: true})
watch(() => props.open, async open => {
  if (!open) return
  optionError.value = ''
  try { types.value = await getCommonEnumOptions('CalendarObjectType', runtimeEnv.prefixes.basicData, false) }
  catch (error) { optionError.value = error instanceof Error ? error.message : '加载对象类型失败' }
  if (!page.value) void loadOptions()
})
</script>
<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="资源日历实例" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="objectType"><span>对象类型</span><SystemSelectField v-model="model.objectType" :options="types" @change="changeType"/></label>
      <label class="system-dialog-field" data-column-code="objectId"><span>对象</span><SystemPagedSelectField v-model="model.objectId" :options="options" :has-more="more" :loading-more="loadingOptions" @change="selectObject" @load-more="loadOptions"/></label>
      <label class="system-dialog-field" data-column-code="objectCode"><span>对象编码</span><input v-model="model.objectCode" readonly/></label>
      <label class="system-dialog-field" data-column-code="objectName"><span>对象名称</span><input v-model="model.objectName" readonly/></label>
      <label class="system-dialog-field" data-column-code="calDate"><span>日期</span><SystemDatePicker v-model="model.calDate" type="date"/></label>
      <label class="system-dialog-field" data-column-code="effectiveAvailableHours"><span>有效可用小时数</span><input v-model="model.effectiveAvailableHours" type="number" readonly placeholder="保存时根据时间段计算"/></label>
      <label class="system-dialog-field" data-column-code="generatedAt"><span>日期内可用时间</span><textarea v-model="model.generatedAt" maxlength="2000" rows="3"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>启停状态</span><BasicDataStatusSwitch v-model="model.status"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500"/></label>
    </div>
  </BasicDataFormDialog>
</template>
