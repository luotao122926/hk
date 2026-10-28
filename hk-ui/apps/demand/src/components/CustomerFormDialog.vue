<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyCustomer, getCommonApiOptions, type CustomerRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: CustomerRow
}>()
const emit = defineEmits<{close: []; submit: [payload: CustomerRow]}>()
const model = reactive<CustomerRow>(createEmptyCustomer())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => delete (model as unknown as Record<string, unknown>)[key])
  Object.assign(model, createEmptyCustomer(), value)
}, {immediate: true, deep: true})

const options = ref<LabelValue[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const selectedOptions = computed(() => model.customerGrade && !options.value.some(option => option.value === model.customerGrade)
    ? [{value: model.customerGrade, label: model.customerGrade}, ...options.value] : options.value)

async function loadOptions() {
  if (loadingOptions.value || !hasMore.value) {
    return
  }
  loadingOptions.value = true
  optionError.value = ''
  try {
    const response = await getCommonApiOptions('/system/dict/data/options/customer_grade', pageNum.value + 1, {}, false)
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
  <BasicDataFormDialog :open="open" :title="title" :loading="loading"
                       :error-message="errorMessage || optionError" eyebrow="客户信息"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="customerCode">
        <span>客户编码</span><input v-model.trim="model.customerCode" maxlength="20" required />
      </label>
      <label class="system-dialog-field" data-column-code="customerName">
        <span>客户名称</span><input v-model.trim="model.customerName" maxlength="50" required />
      </label>
      <label class="system-dialog-field" data-column-code="customerGrade">
        <span>客户等级</span><SystemPagedSelectField v-model="model.customerGrade" :options="selectedOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" placeholder="请选择客户等级" @load-more="loadOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="enabledFlag">
        <span>是否启用</span><SystemBooleanSwitch v-model="model.enabledFlag" active-value="是" inactive-value="否" aria-label="是否启用"/>
      </label>
      <label class="system-dialog-field" data-column-code="contactPhone">
        <span>联系方式</span><input v-model.trim="model.contactPhone" maxlength="32"  />
      </label>
      <label class="system-dialog-field" data-column-code="address">
        <span>客户地址</span><textarea v-model="model.address" maxlength="500" rows="3"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span><BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
