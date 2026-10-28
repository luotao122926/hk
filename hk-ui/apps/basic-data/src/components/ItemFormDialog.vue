<script lang="ts" setup>
import {computed, reactive, ref, watch} from 'vue'
import {createEmptyItem, getCommonApiOptions, getCommonEnumOptions, type ItemRow, type LabelValue} from '@hk/core'
import {runtimeEnv} from '@hk/config/runtime'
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
const categoryOptions = ref<LabelValue<string>[]>([])
const makeOrBuyOptions = ref<LabelValue<string>[]>([])
const uomOptions = ref<LabelValue<string>[]>([])
const hasMore = ref(false)
const loadingOptions = ref(false)
const optionError = ref('')
let pageNum = 0
const productFamilyOptions = computed(() => {
  const selected = localModel.productFamilyId
  return selected && localModel.productFamilyName && !groupOptions.value.some(option => option.value === selected)
      ? [{value: selected, label: localModel.productFamilyName}, ...groupOptions.value] : groupOptions.value
})

watch(() => props.modelValue, value => Object.assign(localModel, createEmptyItem(), {id: undefined}, value),
    {immediate: true, deep: true})
watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    const [categories, modes, units] = await Promise.all([
      getCommonEnumOptions('MaterialCategory', runtimeEnv.prefixes.basicData, false),
      getCommonEnumOptions('ItemMakeOrBuy', runtimeEnv.prefixes.basicData, false),
      getCommonApiOptions<string>('/system/dict/data/options/item_uom', 1, {}, false)
    ])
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
    const response = await getCommonApiOptions('/basic-data/productFamily/labelValueOptions', pageNum + 1, {}, false)
    groupOptions.value.push(...response.rows.map(option => ({...option, value: String(option.value)})))
    pageNum = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载产品组失败'
  } finally {
    loadingOptions.value = false
  }
}

function selectProductFamily(value: string | number | Array<string | number> | null) {
  localModel.productFamilyId = value == null || Array.isArray(value) ? '' : String(value)
  localModel.productFamilyName = groupOptions.value.find(option => option.value === localModel.productFamilyId)?.label
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open" :title="title"
                       eyebrow="物料主数据" width="min(960px, 100%)"
                       @close="emit('close')" @submit="emit('submit', {...localModel})">
    <div class="item-form-grid system-dialog-grid">
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料代码</span>
        <input v-model.trim="localModel.itemCode" maxlength="20" placeholder="请输入物料代码" required/>
      </label>
      <label class="system-dialog-field" data-column-code="itemName">
        <span>物料名称</span>
        <input v-model.trim="localModel.itemName" maxlength="50" placeholder="请输入物料名称" required/>
      </label>
      <label class="system-dialog-field" data-column-code="productFamilyId">
        <span>产品组标识</span>
        <SystemPagedSelectField :has-more="hasMore" :loading-more="loadingOptions"
                                :model-value="localModel.productFamilyId" :options="productFamilyOptions" placeholder="请选择产品组"
                                @update:model-value="selectProductFamily" @load-more="loadMoreGroups"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemCategory">
        <span>物料类别</span>
        <SystemSelectField v-model="localModel.itemCategory" :clearable="false" :options="categoryOptions"/>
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
      <label class="system-dialog-field" data-column-code="enabledFlag">
        <span>是否启用</span>
        <SystemBooleanSwitch v-model="localModel.enabledFlag" active-label="是" active-value="是" inactive-label="否"
                             inactive-value="否"/>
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
