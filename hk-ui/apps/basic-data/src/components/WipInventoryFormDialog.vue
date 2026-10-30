<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  createEmptyWipInventory,
  getCommonApiOptions,
  getCommonEnumOptions,
  type LabelValue,
  type WipInventoryRow
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: WipInventoryRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: WipInventoryRow] }>()
const model = reactive<WipInventoryRow>(createEmptyWipInventory())
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})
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

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyWipInventory(), value)
}, {immediate: true, deep: true})

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      planUnitIdPage.value === 0 ? loadplanUnitId() : Promise.resolve(),
      ...["WipStatus"].map(async type => {
        enumOptions.value[type] = await getCommonEnumOptions(type, runtimeEnv.prefixes.basicData, false)
      })
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载枚举失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="在制库存"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元</span>
        <SystemPagedSelectField v-model="model.planUnitId" :has-more="planUnitIdHasMore" :loading-more="planUnitIdLoading"
                                :options="planUnitIdOptions" @load-more="loadplanUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="wipQty">
        <span>在制数量</span><input v-model="model.wipQty" min="0.0001" required step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="expectedCompletionDate">
        <span>预计完工日期</span>
        <SystemDatePicker v-model="model.expectedCompletionDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="wipStatus">
        <span>在制状态</span>
        <SystemSelectField v-model="model.wipStatus" :options="enumOptions.WipStatus || []"/>
      </label>
      <label class="system-dialog-field" data-column-code="sourceProdOrderNo">
        <span>来源生产订单号</span><input v-model="model.sourceProdOrderNo" maxlength="30"/>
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

