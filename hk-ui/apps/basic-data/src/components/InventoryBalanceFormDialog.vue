<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyInventoryBalance, getCommonApiOptions, getCommonEnumOptions, type InventoryBalanceRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: InventoryBalanceRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: InventoryBalanceRow] }>()
const model = reactive<InventoryBalanceRow>(createEmptyInventoryBalance())
const optionError = shallowRef('')
const planUnitIdRows = ref<LabelValue[]>([])
const planUnitIdPage = shallowRef(0)
const planUnitIdHasMore = shallowRef(true)
const planUnitIdLoading = shallowRef(false)
const planUnitIdOptions = computed(() => model.planUnitId && !planUnitIdRows.value.some(option => option.value === model.planUnitId)
    ? [{value: model.planUnitId, label: "未找到计划单元"}, ...planUnitIdRows.value] : planUnitIdRows.value)

async function loadplanUnitId() {
  if (planUnitIdLoading.value || !planUnitIdHasMore.value) {
    return
  }
  planUnitIdLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/planUnit/labelValueOptions', planUnitIdPage.value + 1, {}, false)
    planUnitIdRows.value.push(...result.rows)
    planUnitIdPage.value = result.pageNum
    planUnitIdHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载计划单元失败'
  } finally {
    planUnitIdLoading.value = false
  }
}

const warehouseIdRows = ref<LabelValue[]>([])
const warehouseIdPage = shallowRef(0)
const warehouseIdHasMore = shallowRef(true)
const warehouseIdLoading = shallowRef(false)
const warehouseIdOptions = computed(() => model.warehouseId && !warehouseIdRows.value.some(option => option.value === model.warehouseId)
    ? [{
      value: model.warehouseId,
      label: model.warehouseName || '当前仓库'
    }, ...warehouseIdRows.value] : warehouseIdRows.value)

async function loadwarehouseId() {
  if (warehouseIdLoading.value || !warehouseIdHasMore.value) {
    return
  }
  warehouseIdLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/itemWarehouse/warehouseOptions', warehouseIdPage.value + 1, {}, false)
    warehouseIdRows.value.push(...result.rows)
    warehouseIdPage.value = result.pageNum
    warehouseIdHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载仓库失败'
  } finally {
    warehouseIdLoading.value = false
  }
}

const inventoryTypeOptions = ref<LabelValue<string>[]>([])

async function loadInventoryTypes() {
  inventoryTypeOptions.value = await getCommonEnumOptions('InventoryType', runtimeEnv.prefixes.basicData, false)
}

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyInventoryBalance(), value)
}, {immediate: true, deep: true})

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      planUnitIdPage.value === 0 ? loadplanUnitId() : Promise.resolve(),
      warehouseIdPage.value === 0 ? loadwarehouseId() : Promise.resolve(),
      loadInventoryTypes()
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载枚举失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="库存余额"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元</span>
        <SystemPagedSelectField v-model="model.planUnitId" :has-more="planUnitIdHasMore" :loading-more="planUnitIdLoading"
                                :options="planUnitIdOptions" @load-more="loadplanUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="warehouseCode">
        <span>仓库</span>
        <SystemPagedSelectField v-model="model.warehouseId" :has-more="warehouseIdHasMore" :loading-more="warehouseIdLoading"
                                :options="warehouseIdOptions" @load-more="loadwarehouseId"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotNo">
        <span>批次号</span><input v-model="model.lotNo" maxlength="20"/>
      </label>
      <label class="system-dialog-field" data-column-code="shelfLifeUntil">
        <span>保质期至</span>
        <SystemDatePicker v-model="model.shelfLifeUntil" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="onHandQty">
        <span>库存数量</span><input v-model="model.onHandQty" min="0" required step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="allocatedQty">
        <span>已分配量</span><input v-model="model.allocatedQty" min="0" required step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="inventoryType">
        <span>库存类型</span>
        <SystemSelectField v-model="model.inventoryType" :options="inventoryTypeOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="inventoryUpperLimit">
        <span>库存上限</span><input v-model="model.inventoryUpperLimit" min="0" step="0.0001" type="number"/>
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

