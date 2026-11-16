<script setup lang="ts">
import {reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {createEmptySupplier, getCommonApiOptions, getCommonEnumOptions, showError, type LabelValue, type SupplierRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: SupplierRow
}>()
const emit = defineEmits<{close: []; submit: [payload: SupplierRow]}>()
const model = reactive<SupplierRow>(createEmptySupplier())
const orgOptions = ref<LabelValue<string>[]>([])
const typeOptions = ref<LabelValue<string>[]>([])
const optionPage = shallowRef(0)
const hasMore = shallowRef(true)
const optionLoading = shallowRef(false)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptySupplier(), value)
}, {immediate: true, deep: true})

async function loadOrganizations() {
  if (optionLoading.value || !hasMore.value) return
  optionLoading.value = true
  try {
    const response = await getCommonApiOptions<string>('/basic-data/organization/codeLabelValueOptions', optionPage.value + 1, {}, false)
    orgOptions.value = [...new Map([...orgOptions.value, ...response.rows].map(option => [option.value, option])).values()]
    optionPage.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载组织选项失败')
  } finally {
    optionLoading.value = false
  }
}

watch(() => [props.open, props.modelValue.orgCode] as const, async ([open]) => {
  if (!open) return
  try {
    await Promise.all([
      optionPage.value === 0 ? loadOrganizations() : Promise.resolve(),
      getCommonEnumOptions('SupplierType', runtimeEnv.prefixes.basicData, false).then(options => {typeOptions.value = options})
    ])
    if (model.orgCode && !orgOptions.value.some(option => option.value === model.orgCode)) {
      orgOptions.value.unshift({label: model.orgName || '所属组织', value: model.orgCode})
    }
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载供应商类别失败')
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage" eyebrow="供应商"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="supplierCode"><span>供应商编码</span><input v-model.trim="model.supplierCode" maxlength="20" required/></label>
      <label class="system-dialog-field" data-column-code="supplierName"><span>供应商名称</span><input v-model.trim="model.supplierName" maxlength="50" required/></label>
      <label class="system-dialog-field" data-column-code="supplierType"><span>供应商类别</span><SystemSelectField v-model="model.supplierType" :options="typeOptions" placeholder="请选择供应商类别"/></label>
      <label class="system-dialog-field" data-column-code="supplierGrade"><span>供应商等级</span><input v-model.trim="model.supplierGrade" maxlength="10" placeholder="例如 A、B、C"/></label>
      <label class="system-dialog-field" data-column-code="orgCode"><span>所属组织</span><SystemPagedSelectField v-model="model.orgCode" :options="orgOptions" :has-more="hasMore" :loading-more="optionLoading" placeholder="请选择组织（可空）" @load-more="loadOrganizations"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span><BasicDataStatusSwitch v-model="model.status"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/></label>
    </div>
  </BasicDataFormDialog>
</template>
