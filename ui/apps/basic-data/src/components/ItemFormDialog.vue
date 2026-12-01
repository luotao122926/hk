<script lang="ts" setup>
import {computed, reactive, ref, watch} from 'vue'
import {createEmptyItem, getCommonApiOptions, getCommonEnumOptions, type ItemRow, type LabelValue} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ItemRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ItemRow] }>()
const localModel = reactive<ItemRow>(createEmptyItem())
const groupOptions = ref<LabelValue<string>[]>([])
const productTypeOptions = ref<LabelValue<string>[]>([])
const materialOptions = ref<LabelValue<string>[]>([])
const processTypeOptions = ref<LabelValue<string>[]>([])
const categoryOptions = ref<LabelValue<string>[]>([])
const makeOrBuyOptions = ref<LabelValue<string>[]>([])
const uomOptions = ref<LabelValue<string>[]>([])
const hasMore = ref(false)
const loadingOptions = ref(false)
const optionError = ref('')
let pageNum = 0
const itemFamilyOptions = computed(() => {
  const selected = localModel.itemFamilyId
  return selected && localModel.itemFamilyName && !groupOptions.value.some(option => option.value === selected)
      ? [{value: selected, label: localModel.itemFamilyName}, ...groupOptions.value] : groupOptions.value
})

watch(() => props.modelValue, value => Object.assign(localModel, createEmptyItem(), {id: undefined}, value),
    {immediate: true, deep: true})
watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    const [categories, modes, units, products, processes, materials] = await Promise.all([
      getCommonEnumOptions('MaterialCategory', runtimeEnv.prefixes.basicData, false),
      getCommonEnumOptions('ItemMakeOrBuy', runtimeEnv.prefixes.basicData, false),
      getCommonApiOptions<string>('/system/dict/data/options/item_uom', 1, {}, false),
      getCommonEnumOptions('ProductType', runtimeEnv.prefixes.basicData, false),
      getCommonEnumOptions('ProcessType', runtimeEnv.prefixes.basicData, false),
      getCommonEnumOptions('ItemMaterial', runtimeEnv.prefixes.basicData, false)
    ])
    productTypeOptions.value = products
    processTypeOptions.value = processes
    materialOptions.value = materials
    categoryOptions.value = categories
    makeOrBuyOptions.value = modes
    uomOptions.value = units.rows
    if (pageNum === 0) {
      await loadMoreGroups()
    }
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})

async function loadMoreGroups() {
  if (loadingOptions.value) {
    return
  }
  loadingOptions.value = true
  try {
    const response = await getCommonApiOptions('/basic-data/itemFamily/labelValueOptions', pageNum + 1, {}, false)
    groupOptions.value.push(...response.rows.map(option => ({...option, value: String(option.value)})))
    pageNum = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载产品大类失败'
  } finally {
    loadingOptions.value = false
  }
}

function selectItemFamily(value: string | number | Array<string | number> | null) {
  localModel.itemFamilyId = value == null || Array.isArray(value) ? '' : String(value)
  localModel.itemFamilyName = groupOptions.value.find(option => option.value === localModel.itemFamilyId)?.label
}
function submit() {
  const payload = {...localModel}
  payload.groupCount = String(payload.groupCount) === '' ? null : payload.groupCount
  payload.unitWeight = payload.unitWeight === '' ? null : payload.unitWeight
  payload.yieldRate = payload.yieldRate === '' ? null : payload.yieldRate
  emit('submit', payload)
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open" :title="title"
                       eyebrow="物料主数据" width="min(960px, 100%)"
                       @close="emit('close')" @submit="submit">
    <div class="item-form-grid system-dialog-grid">
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料代码</span>
        <input v-model.trim="localModel.itemCode" maxlength="20" placeholder="请输入物料代码" required/>
      </label>
      <label class="system-dialog-field" data-column-code="itemName">
        <span>物料名称</span>
        <input v-model.trim="localModel.itemName" maxlength="50" placeholder="请输入物料名称" required/>
      </label>
      <label class="system-dialog-field" data-column-code="itemFamilyId">
        <span>产品大类</span>
        <SystemPagedSelectField :has-more="hasMore" :loading-more="loadingOptions"
                                :model-value="localModel.itemFamilyId" :options="itemFamilyOptions"
                                placeholder="请选择产品大类"
                                @update:model-value="selectItemFamily" @load-more="loadMoreGroups"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemCategory">
        <span>物料类型</span>
        <SystemSelectField v-model="localModel.itemCategory" :clearable="false" :options="categoryOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="drawingNo">
        <span>图号</span>
        <input v-model.trim="localModel.drawingNo" maxlength="100"/>
      </label>
      <label class="system-dialog-field" data-column-code="productType">
        <span>产品类型</span>
        <SystemSelectField v-model="localModel.productType" :options="productTypeOptions" placeholder="请选择产品类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="processType">
        <span>工艺类型</span>
        <SystemSelectField v-model="localModel.processType" :options="processTypeOptions" placeholder="请选择工艺类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="specification">
        <span>规格</span>
        <input v-model.trim="localModel.specification" maxlength="200"/>
      </label>
      <label class="system-dialog-field" data-column-code="model">
        <span>型号</span>
        <input v-model.trim="localModel.model" maxlength="100"/>
      </label>
      <label class="system-dialog-field" data-column-code="unitWeight">
        <span>单件重量</span>
        <input v-model="localModel.unitWeight" type="text" inputmode="decimal" placeholder="非负数，最多6位小数"/>
      </label>
      <label class="system-dialog-field" data-column-code="material">
        <span>材料</span>
        <SystemSelectField v-model="localModel.material" :options="materialOptions" placeholder="请选择材料"/>
      </label>
      <label class="system-dialog-field" data-column-code="groupCount">
        <span>组数</span>
        <input v-model.number="localModel.groupCount" type="number" min="1" max="2147483647" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="yieldRate">
        <span>合格率</span>
        <input v-model="localModel.yieldRate" type="text" inputmode="decimal" placeholder="0～1，最多6位小数"/>
      </label>
      <label class="system-dialog-field" data-column-code="orderMergeFlag">
        <span>订单可串</span>
        <SystemBooleanSwitch v-model="localModel.orderMergeFlag" active-label="是" active-value="YES" inactive-label="否" inactive-value="NO"/>
      </label>
      <label class="system-dialog-field" data-column-code="uom">
        <span>计量单位编码</span>
        <SystemSelectField v-model="localModel.uom" :options="uomOptions" placeholder="请选择计量单位"/>
      </label>
      <label class="system-dialog-field" data-column-code="makeOrBuy">
        <span>获取方式</span>
        <SystemSelectField v-model="localModel.makeOrBuy" :clearable="false" :options="makeOrBuyOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="mfgLeadTimeDays">
        <span>制造周期（天）</span>
        <input v-model.number="localModel.mfgLeadTimeDays" max="999999999" min="0" required step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="purLeadTimeDays">
        <span>采购周期（天）</span>
        <input v-model.number="localModel.purLeadTimeDays" max="999999999" min="0" required step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="maintainValidFrom">
        <span>维护有效期起</span>
        <SystemDatePicker v-model="localModel.maintainValidFrom" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="maintainValidTo">
        <span>维护有效期止</span>
        <SystemDatePicker v-model="localModel.maintainValidTo" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="substituteFlag">
        <span>替代标识</span>
        <SystemBooleanSwitch v-model="localModel.substituteFlag" active-label="是" active-value="是" inactive-label="否"
                             inactive-value="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="shelfLife">
        <span>保质期</span>
        <input v-model.trim="localModel.shelfLife" maxlength="2" placeholder="请输入保质期"/>
      </label>
      <label class="system-dialog-field" data-column-code="phantomFlag">
        <span>虚拟件</span>
        <SystemBooleanSwitch v-model="localModel.phantomFlag" :active-value="true" :inactive-value="false"
                             active-label="是" inactive-label="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="packagingFlag">
        <span>包装类型标识</span>
        <SystemBooleanSwitch v-model="localModel.packagingFlag" :active-value="true" :inactive-value="false"
                             active-label="是" inactive-label="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="criticalItemFlag">
        <span>关键物料</span>
        <SystemBooleanSwitch v-model="localModel.criticalItemFlag" :active-value="true" :inactive-value="false"
                             active-label="是" inactive-label="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="expiryCostRate">
        <span>过期成本率（元/件·天）</span>
        <input v-model="localModel.expiryCostRate" inputmode="decimal" placeholder="非负数，最多4位小数" type="text"/>
      </label>
      <label class="system-dialog-field" data-column-code="unitCost">
        <span>单位生产成本（元/件）</span>
        <input v-model="localModel.unitCost" inputmode="decimal" placeholder="非负数，最多4位小数" type="text"/>
      </label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span>
        <BasicDataStatusSwitch v-model="localModel.status"/>
      </label>
      <label class="system-dialog-field item-form-full" data-column-code="remark"><span>备注</span>
        <textarea v-model="localModel.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

<style scoped>
.item-form-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.item-form-full {
  grid-column: 1 / -1;
}

@media (max-width: 760px) {
  .item-form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
