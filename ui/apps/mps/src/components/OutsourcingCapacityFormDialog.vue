<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyOutsourcingCapacity, getCommonApiOptions, getCapacitySupplierSnapshot, type LabelValue, type OutsourcingCapacityRow} from 'core'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: OutsourcingCapacityRow; types: LabelValue<string>[]; units: LabelValue<string>[]}>()
const emit = defineEmits<{close: []; submit: [payload: OutsourcingCapacityRow]}>()
const model = reactive<OutsourcingCapacityRow>(createEmptyOutsourcingCapacity())
const suppliers = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const loadingSupplier = shallowRef(false)
const optionError = shallowRef('')
const busy = computed(() => props.loading || loadingOptions.value || loadingSupplier.value)
const finite = computed(() => model.capacityType === 'FINITE')
const supplierOptions = computed(() => model.supplierId && !suppliers.value.some(row => String(row.value) === String(model.supplierId))
    ? [{value: model.supplierId, label: model.supplierName ? `${model.supplierName}（${model.supplierCode}） / ${model.supplierOrgName || model.supplierOrgCode || '未关联组织'}` : '当前厂家'}, ...suppliers.value]
    : suppliers.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyOutsourcingCapacity(), value)
}, {immediate: true, deep: true})
watch(() => model.capacityType, type => {
  if (type === 'INFINITE') {model.capacityValue = null; model.unit = null}
  else if (type === 'FINITE') {model.capacityValue ??= 0; model.unit ||= 'PIECE'}
})

async function loadSuppliers() {
  if (loadingOptions.value || !hasMore.value) return
  loadingOptions.value = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/supplier/capacityOptions', page.value + 1, {}, false)
    suppliers.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {optionError.value = error instanceof Error ? error.message : '加载厂家失败'}
  finally {loadingOptions.value = false}
}
watch(() => props.open, open => {if (open && page.value === 0) void loadSuppliers()}, {immediate: true})

async function selectSupplier(value: string | number | Array<string | number> | null) {
  const id = value == null || Array.isArray(value) ? null : String(value)
  Object.assign(model, {supplierId: id, supplierCode: '', supplierName: '', supplierOrgId: null, supplierOrgCode: '', supplierOrgName: ''})
  optionError.value = ''
  loadingSupplier.value = !!id
  if (!id) return
  try {
    const result = await getCapacitySupplierSnapshot(id)
    if (String(model.supplierId) !== id) return
    const source = result.data.find(row => String(row.id) === id)
    if (!source) throw new Error('厂家对应的供应商不存在')
    Object.assign(model, {supplierCode: source.supplierCode, supplierName: source.supplierName, supplierOrgId: source.orgId ?? null, supplierOrgCode: source.orgCode || '', supplierOrgName: source.orgName || ''})
  } catch (error) {if (String(model.supplierId) === id) optionError.value = error instanceof Error ? error.message : '加载厂家快照失败'}
  finally {if (String(model.supplierId) === id) loadingSupplier.value = false}
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError" eyebrow="外协产能"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="supplierCode"><span>厂家编码</span>
        <SystemPagedSelectField :model-value="model.supplierId" :options="supplierOptions" :has-more="hasMore" :loading-more="loadingOptions" :disabled="loading" searchable placeholder="请选择厂家"
                                @update:model-value="selectSupplier" @load-more="loadSuppliers"/>
      </label>
      <label class="system-dialog-field" data-column-code="supplierName"><span>厂家名称</span><input :value="model.supplierName" readonly/></label>
      <label class="system-dialog-field" data-column-code="supplierOrgCode"><span>厂家组织编码</span><input :value="model.supplierOrgCode" readonly/></label>
      <label class="system-dialog-field" data-column-code="supplierOrgName"><span>厂家组织名称</span><input :value="model.supplierOrgName" readonly/></label>
      <label class="system-dialog-field" data-column-code="capacityType"><span>产能类型</span><SystemSelectField v-model="model.capacityType" :options="types" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="capacityValue"><span>产能值（天）</span><input v-model="model.capacityValue" inputmode="decimal" maxlength="21" :disabled="loading || !finite" :placeholder="finite ? '请输入每日产能数量' : '无限产能'"/></label>
      <label class="system-dialog-field" data-column-code="unit"><span>单位</span><SystemSelectField v-model="model.unit" :options="units" :disabled="loading || !finite"/></label>
      <label class="system-dialog-field" data-column-code="leadTimeDays"><span>周期（天）</span><input v-model.number="model.leadTimeDays" type="number" min="0" max="2147483647" step="1" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>
