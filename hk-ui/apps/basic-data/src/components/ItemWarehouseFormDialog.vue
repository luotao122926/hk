<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {
  createEmptyItemWarehouse,
  getCommonApiOptions,
  getWarehouse,
  type ItemWarehouseRow,
  type LabelValue
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ItemWarehouseRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ItemWarehouseRow] }>()
const model = reactive<ItemWarehouseRow>(createEmptyItemWarehouse())
const items = ref<LabelValue[]>([])
const warehouses = ref<LabelValue[]>([])
const itemPage = shallowRef(0)
const warehousePage = shallowRef(0)
const itemHasMore = shallowRef(true)
const warehouseHasMore = shallowRef(true)
const itemLoading = shallowRef(false)
const warehouseLoading = shallowRef(false)
const optionError = shallowRef('')
const itemOptions = computed(() => model.itemCode && !items.value.some(option => option.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemName || model.itemCode}, ...items.value] : items.value)
const warehouseOptions = computed(() => model.warehouseId && !warehouses.value.some(option => option.value === model.warehouseId)
    ? [{value: model.warehouseId, label: model.warehouseName || '当前仓库'}, ...warehouses.value] : warehouses.value)

watch(() => props.modelValue, value => Object.assign(model, createEmptyItemWarehouse(), {
  id: undefined, itemId: undefined, itemName: '', warehouseId: undefined, warehouseName: '',
  orgId: undefined, orgCode: '', orgName: ''
}, value), {immediate: true, deep: true})

async function loadOptions(kind: 'item' | 'warehouse') {
  const busy = kind === 'item' ? itemLoading : warehouseLoading
  const page = kind === 'item' ? itemPage : warehousePage
  const hasMore = kind === 'item' ? itemHasMore : warehouseHasMore
  if (busy.value || !hasMore.value) {
    return
  }
  busy.value = true
  try {
    const result = await getCommonApiOptions(`/basic-data/itemWarehouse/${kind}Options`, page.value + 1, {}, false)
    const options = kind === 'item' ? items : warehouses
    options.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  } finally {
    busy.value = false
  }
}

watch(() => props.open, async open => {
  if (open) {
    optionError.value = ''
    await Promise.all([
      itemPage.value === 0 ? loadOptions('item') : Promise.resolve(),
      warehousePage.value === 0 ? loadOptions('warehouse') : Promise.resolve()
    ])
  }
}, {immediate: true})

async function selectWarehouse(value: string | number | Array<string | number> | null) {
  model.warehouseId = value == null || Array.isArray(value) ? undefined : Number(value)
  model.warehouseCode = ''
  model.warehouseName = ''
  model.orgId = undefined
  model.orgCode = ''
  model.orgName = ''
  const selected = model.warehouseId
  if (!selected) {
    return
  }
  warehouseLoading.value = true
  try {
    const result = await getWarehouse(selected)
    if (model.warehouseId !== selected) {
      return
    }
    if (!result.data) {
      throw new Error('所选仓库不存在')
    }
    Object.assign(model, {
      warehouseCode: result.data.warehouseCode, warehouseName: result.data.warehouseName,
      orgId: result.data.orgId, orgCode: result.data.orgCode, orgName: result.data.orgName
    })
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载仓库信息失败'
  } finally {
    warehouseLoading.value = false
  }
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading || warehouseLoading" :open="open"
                       :title="title" eyebrow="物料仓库关系"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料代码</span>
        <SystemPagedSelectField v-model="model.itemCode" :has-more="itemHasMore" :loading-more="itemLoading"
                                :options="itemOptions" placeholder="请选择物料" searchable
                                @load-more="loadOptions('item')"/>
      </label>
      <label class="system-dialog-field" data-column-code="warehouseCode">
        <span>仓库</span>
        <SystemPagedSelectField :has-more="warehouseHasMore" :loading-more="warehouseLoading"
                                :model-value="model.warehouseId" :options="warehouseOptions"
                                placeholder="请选择仓库" @update:model-value="selectWarehouse"
                                @load-more="loadOptions('warehouse')"/>
      </label>
      <label class="system-dialog-field" data-column-code="orgCode">
        <span>组织编码</span><input :value="model.orgCode" disabled/>
      </label>
      <label class="system-dialog-field" data-column-code="orgName">
        <span>组织名称</span><input :value="model.orgName" disabled/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
