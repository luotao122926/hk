<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptySalesOrder, getCommonApiOptions, type LabelValue, type SalesOrderRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import PlanUnitSelectField from './PlanUnitSelectField.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: SalesOrderRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: SalesOrderRow] }>()
const model = reactive<SalesOrderRow>(createEmptySalesOrder())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => delete (model as unknown as Record<string, unknown>)[key])
  Object.assign(model, createEmptySalesOrder(), value)
}, {immediate: true, deep: true})

const options = ref<LabelValue[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const selectedOptions = computed(() => model.customerCode && !options.value.some(option => option.value === model.customerCode)
    ? [{value: model.customerCode, label: model.customerName || model.customerCode}, ...options.value] : options.value)

async function loadOptions() {
  if (loadingOptions.value || !hasMore.value) {
    return
  }
  loadingOptions.value = true
  optionError.value = ''
  try {
    const response = await getCommonApiOptions('/basic-data/customer/labelValueOptions', pageNum.value + 1, {}, false)
    options.value.push(...response.rows)
    pageNum.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, open => {
  if (open) {
    options.value = []
    pageNum.value = 0
    hasMore.value = true
    void loadOptions()
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="客户订单行"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="orderCode">
        <span>订单编码</span><input v-model.trim="model.orderCode" maxlength="20" placeholder="留空自动生成"/>
      </label>
      <label class="system-dialog-field" data-column-code="orderLineNo">
        <span>订单行号</span><input v-model.trim="model.orderLineNo" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="customerCode">
        <span>客户编码</span>
        <SystemPagedSelectField v-model="model.customerCode" :has-more="hasMore" :loading-more="loadingOptions"
                                :options="selectedOptions" placeholder="请选择客户编码" @load-more="loadOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元</span>
        <PlanUnitSelectField v-model="model.planUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="orderQty">
        <span>订单数量</span><input v-model.number="model.orderQty" min="0.0001" required step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="deliveryDate">
        <span>交付日期</span>
        <SystemDatePicker v-model="model.deliveryDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="priority">
        <span>优先级</span><input v-model.number="model.priority" max="99" min="0" step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="acceptEarlyFlag">
        <span>是否接受提前</span>
        <SystemBooleanSwitch v-model="model.acceptEarlyFlag" :active-value="true" :inactive-value="false"
                             aria-label="是否接受提前"/>
      </label>
      <label class="system-dialog-field" data-column-code="earlyToleranceDays">
        <span>提前交付时长</span><input v-model.number="model.earlyToleranceDays" max="999" min="0" step="1"
                                        type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="lateToleranceDays">
        <span>延迟交付时长</span><input v-model.number="model.lateToleranceDays" max="999" min="0" step="1"
                                        type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="delayCostRate">
        <span>延迟成本率</span><input v-model.number="model.delayCostRate" min="0" step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="customerOrderNo">
        <span>客户订单号</span><input v-model.trim="model.customerOrderNo" maxlength="30"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
