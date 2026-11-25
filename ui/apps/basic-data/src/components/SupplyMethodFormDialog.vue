<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {createEmptySupplyMethod, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type SupplyMethodRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: SupplyMethodRow
}>()
const emit = defineEmits<{close: []; submit: [payload: SupplyMethodRow]}>()
const model = reactive<SupplyMethodRow>(createEmptySupplyMethod())
const methodTypes = ref<LabelValue<string>[]>([])
const optionError = shallowRef('')
const pages = reactive({item: 0, location: 0})
const hasMore = reactive({item: true, location: true})
const busy = reactive({item: false, location: false})
const options = reactive<{item: LabelValue<string>[]; location: LabelValue<string>[]}>({item: [], location: []})
const itemOptions = computed(() => model.itemCode && !options.item.some(option => option.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemName || model.itemCode}, ...options.item] : options.item)
const locationOptions = computed(() => model.planLocationCode && !options.location.some(option => option.value === model.planLocationCode)
    ? [{value: model.planLocationCode, label: model.planLocationName || model.planLocationCode}, ...options.location] : options.location)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptySupplyMethod(), value)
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
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    const [types] = await Promise.all([
      getCommonEnumOptions('SupplyMethodType', runtimeEnv.prefixes.basicData, false),
      pages.item === 0 ? loadOptions('item') : Promise.resolve(),
      pages.location === 0 ? loadOptions('location') : Promise.resolve()
    ])
    methodTypes.value = types
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载方法类型失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="物料供应方法" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料编码</span>
        <SystemPagedSelectField v-model="model.itemCode" :options="itemOptions" :has-more="hasMore.item"
                                :loading-more="busy.item" @load-more="loadOptions('item')" placeholder="请选择物料"/>
      </label>
      <label class="system-dialog-field" data-column-code="methodType">
        <span>方法类型</span>
        <SystemSelectField v-model="model.methodType" :options="methodTypes" placeholder="请选择方法类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="bomVersion">
        <span>BOM版本（制造必填）</span><input v-model.trim="model.bomVersion" maxlength="20"/>
      </label>
      <label class="system-dialog-field" data-column-code="standardRoutingId">
        <span>标准工艺路线编码（制造必填）</span><input v-model.trim="model.standardRoutingId" maxlength="20"/>
      </label>
      <label class="system-dialog-field" data-column-code="planLocationCode">
        <span>计划地点（空为全地点）</span>
        <SystemPagedSelectField v-model="model.planLocationCode" :options="locationOptions" :has-more="hasMore.location"
                                :loading-more="busy.location" @load-more="loadOptions('location')" placeholder="全地点"/>
      </label>
      <label class="system-dialog-field" data-column-code="sourceCode">
        <span>来源编码（采购、调拨必填）</span><input v-model.trim="model.sourceCode" maxlength="20"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeMin">
        <span>批量下限</span><input v-model="model.lotSizeMin" type="number" min="0" max="9999999999999999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeInc">
        <span>批量增量</span><input v-model="model.lotSizeInc" type="number" min="0.0001" max="9999999999999999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeMax">
        <span>批量上限</span><input v-model="model.lotSizeMax" type="number" min="0" max="9999999999999999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="fixedLeadTimeDays">
        <span>固定提前期（天）</span><input v-model.number="model.fixedLeadTimeDays" type="number" min="0" max="999999999" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="yieldRate">
        <span>产出率</span><input v-model="model.yieldRate" type="number" min="0" max="1" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="methodPriority">
        <span>优先级</span><input v-model.number="model.methodPriority" type="number" min="0" max="99" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveFrom">
        <span>生效日期起</span><SystemDatePicker v-model="model.effectiveFrom" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveTo">
        <span>生效日期止</span><SystemDatePicker v-model="model.effectiveTo" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="defaultFlag">
        <span>是否默认</span><SystemBooleanSwitch v-model="model.defaultFlag" active-value="Y" inactive-value="N" aria-label="是否默认"/>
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

