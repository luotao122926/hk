<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyPoolConsumable, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type PoolConsumableRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: PoolConsumableRow
}>()
const emit = defineEmits<{close: []; submit: [payload: PoolConsumableRow]}>()
const model = reactive<PoolConsumableRow>(createEmptyPoolConsumable())
const optionError = shallowRef('')
const types = ref<LabelValue<string>[]>([])
const pages = reactive({pool: 0, item: 0})
const hasMore = reactive({pool: true, item: true})
const busy = reactive({pool: false, item: false})
const options = reactive<{pool: LabelValue<string>[]; item: LabelValue<string>[]}>({pool: [], item: []})
const poolOptions = computed(() => model.poolCode && !options.pool.some(option => option.value === model.poolCode)
    ? [{value: model.poolCode, label: model.poolName || model.poolCode}, ...options.pool] : options.pool)
const itemOptions = computed(() => {
  const current = [
    {value: model.outputItemCode, label: model.outputItemName || model.outputItemCode},
    {value: model.consumableItemCode, label: model.consumableItemName || model.consumableItemCode}
  ].filter(option => option.value)
  return [...new Map([...current, ...options.item].map(option => [option.value, option])).values()]
})

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyPoolConsumable(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'pool' | 'item') {
  if (busy[kind] || !hasMore[kind]) {
    return
  }
  busy[kind] = true
  try {
    const path = kind === 'pool' ? '/basic-data/resourcePool/labelValueOptions' : '/basic-data/item/codeOptions'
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
    try {
      await Promise.all([
        pages.pool === 0 ? loadOptions('pool') : Promise.resolve(),
        pages.item === 0 ? loadOptions('item') : Promise.resolve(),
        types.value.length === 0 ? getCommonEnumOptions('ConsumptionBaseType', runtimeEnv.prefixes.basicData, false)
          .then(result => {types.value = result}) : Promise.resolve()
      ])
    } catch (error) {
      optionError.value = error instanceof Error ? error.message : '加载消耗基数类型失败'
    }
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="资源池耗材消耗" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池</span>
        <SystemPagedSelectField v-model="model.poolCode" :options="poolOptions" :has-more="hasMore.pool"
                                :loading-more="busy.pool" @load-more="loadOptions('pool')" placeholder="请选择资源池"/>
      </label>
      <label class="system-dialog-field" data-column-code="outputItemCode">
        <span>产出物料</span>
        <SystemPagedSelectField v-model="model.outputItemCode" :options="itemOptions" :has-more="hasMore.item"
                                :loading-more="busy.item" @load-more="loadOptions('item')" placeholder="可不选择产出物料"/>
      </label>
      <label class="system-dialog-field" data-column-code="consumableItemCode">
        <span>耗材备件</span>
        <SystemPagedSelectField v-model="model.consumableItemCode" :options="itemOptions" :has-more="hasMore.item"
                                :loading-more="busy.item" @load-more="loadOptions('item')" placeholder="请选择耗材备件"/>
      </label>
      <label class="system-dialog-field" data-column-code="consumptionBaseType">
        <span>消耗基数类型</span><SystemSelectField v-model="model.consumptionBaseType" :options="types" placeholder="请选择消耗基数类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="consumptionRate">
        <span>消耗系数</span><input v-model="model.consumptionRate" type="number" min="0.0001" max="99999999.9999" step="0.0001" required/>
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
