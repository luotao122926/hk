<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyOutsourcingQuota, getCommonApiOptions, type LabelValue, type OutsourcingQuotaRow} from 'core'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{
  units: LabelValue<string>[]; open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: OutsourcingQuotaRow
}>()
const emit = defineEmits<{close: []; submit: [payload: OutsourcingQuotaRow]}>()
const model = reactive<OutsourcingQuotaRow>(createEmptyOutsourcingQuota())
const companies = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const busy = computed(() => props.loading || loadingOptions.value)
const companyOptions = computed(() => model.companyCode && !companies.value.some(row => row.value === model.companyCode)
    ? [{value: model.companyCode, label: model.companyName ? `${model.companyName}（${model.companyCode}）` : '当前公司'}, ...companies.value]
    : companies.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyOutsourcingQuota(), value)
}, {immediate: true, deep: true})

async function loadCompanies() {
  if (loadingOptions.value || !hasMore.value) return
  loadingOptions.value = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/organization/codeLabelValueOptions', page.value + 1, {}, false)
    companies.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载公司选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, open => {
  if (open && page.value === 0) void loadCompanies()
}, {immediate: true})

function selectCompany(value: string | number | Array<string | number> | null) {
  model.companyCode = value == null || Array.isArray(value) ? '' : String(value)
  const label = companyOptions.value.find(option => option.value === model.companyCode)?.label || ''
  const suffix = `（${model.companyCode}）`
  model.companyName = label.endsWith(suffix) ? label.slice(0, -suffix.length) : label
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError" eyebrow="外协限额"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="companyCode"><span>公司编码</span>
        <SystemPagedSelectField :model-value="model.companyCode" :options="companyOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" :disabled="loading" searchable placeholder="请选择公司"
                                @update:model-value="selectCompany" @load-more="loadCompanies"/>
      </label>
      <label class="system-dialog-field" data-column-code="companyName"><span>公司名称</span><input :value="model.companyName" readonly/></label>
      <label class="system-dialog-field" data-column-code="monthlyLimit"><span>单月上限</span><input v-model="model.monthlyLimit" inputmode="decimal" maxlength="21" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="unit"><span>单位</span><SystemSelectField v-model="model.unit" :options="units" :disabled="loading" placeholder="请选择单位"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>
