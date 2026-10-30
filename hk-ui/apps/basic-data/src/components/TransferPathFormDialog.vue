<script setup lang="ts">
import {computed, reactive, shallowRef, watch} from 'vue'
import {createEmptyTransferPath, getCommonApiOptions, type LabelValue, type TransferPathRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: TransferPathRow
}>()
const emit = defineEmits<{close: []; submit: [payload: TransferPathRow]}>()
const model = reactive<TransferPathRow>(createEmptyTransferPath())
const optionError = shallowRef('')
const pages = reactive({item: 0, location: 0})
const hasMore = reactive({item: true, location: true})
const busy = reactive({item: false, location: false})
const options = reactive<{item: LabelValue<string>[]; location: LabelValue<string>[]}>({item: [], location: []})
const itemOptions = computed(() => model.itemCode && !options.item.some(option => option.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemName || model.itemCode}, ...options.item] : options.item)
const locationOptions = computed(() => {
  const current = [
    {value: model.fromPlanLocation, label: model.fromPlanLocationName || model.fromPlanLocation},
    {value: model.toPlanLocation, label: model.toPlanLocationName || model.toPlanLocation}
  ].filter(option => option.value)
  return [...new Map([...current, ...options.location].map(option => [option.value, option])).values()]
})

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyTransferPath(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'item' | 'location') {
  if (busy[kind] || !hasMore[kind]) {
    return
  }
  busy[kind] = true
  try {
    const path = kind === 'item' ? '/basic-data/item/codeOptions' : '/basic-data/planLocation/labelValueOptions'
    const result = await getCommonApiOptions<string>(path, pages[kind] + 1, {}, false)
    options[kind] = [...new Map([...options[kind], ...result.rows].map(option => [option.value, option])).values()]
    pages[kind] = result.pageNum
    hasMore[kind] = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    busy[kind] = false
  }
}

watch(() => props.open, async open => {
  if (open) {
    optionError.value = ''
    await Promise.all([
      pages.item === 0 ? loadOptions('item') : Promise.resolve(),
      pages.location === 0 ? loadOptions('location') : Promise.resolve()
    ])
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="转运路径" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="fromPlanLocation">
        <span>来源计划地点</span>
        <SystemPagedSelectField v-model="model.fromPlanLocation" :options="locationOptions" :has-more="hasMore.location"
                                :loading-more="busy.location" @load-more="loadOptions('location')" placeholder="请选择来源计划地点"/>
      </label>
      <label class="system-dialog-field" data-column-code="toPlanLocation">
        <span>终点计划地点</span>
        <SystemPagedSelectField v-model="model.toPlanLocation" :options="locationOptions" :has-more="hasMore.location"
                                :loading-more="busy.location" @load-more="loadOptions('location')" placeholder="请选择终点计划地点"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料</span>
        <SystemPagedSelectField v-model="model.itemCode" :options="itemOptions" :has-more="hasMore.item"
                                :loading-more="busy.item" @load-more="loadOptions('item')" placeholder="请选择物料"/>
      </label>
      <label class="system-dialog-field" data-column-code="transitTimeDays">
        <span>转运时长（天）</span><input v-model="model.transitTimeDays" type="number" min="0.0001" max="99999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="unitTransferCost">
        <span>单位转运成本（元/件）</span><input v-model="model.unitTransferCost" type="number" min="0" max="99999999.9999" step="0.0001"/>
      </label>
      <label class="system-dialog-field" data-column-code="minTransferQty">
        <span>最小转运批量</span><input v-model="model.minTransferQty" type="text" inputmode="decimal" maxlength="21" placeholder="最多16位整数和4位小数"/>
      </label>
      <label class="system-dialog-field" data-column-code="maxTransferQty">
        <span>最大转运批量</span><input v-model="model.maxTransferQty" type="text" inputmode="decimal" maxlength="21" placeholder="最多16位整数和4位小数"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveFrom">
        <span>生效日期起</span><SystemDatePicker v-model="model.effectiveFrom" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveTo">
        <span>生效日期止</span><SystemDatePicker v-model="model.effectiveTo" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>启停状态</span><BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

