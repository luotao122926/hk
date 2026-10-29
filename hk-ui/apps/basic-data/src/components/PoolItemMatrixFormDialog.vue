<script lang="ts" setup>
import {reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyPoolItemMatrix, getCommonApiOptions, type LabelValue, type PoolItemMatrixRow} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean;
  loading: boolean;
  title: string;
  errorMessage: string;
  modelValue: PoolItemMatrixRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: PoolItemMatrixRow] }>()
const model = reactive<PoolItemMatrixRow>(createEmptyPoolItemMatrix())
const optionError = shallowRef('')
const poolOptions = ref<LabelValue[]>([])
const poolPage = shallowRef(0)
const poolHasMore = shallowRef(true)
const poolLoading = shallowRef(false)
const itemOptions = ref<LabelValue[]>([])
const itemPage = shallowRef(0)
const itemHasMore = shallowRef(true)
const itemLoading = shallowRef(false)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyPoolItemMatrix(), value)
}, {immediate: true, deep: true})

async function loadPoolOptions() {
  if (poolLoading.value || !poolHasMore.value) {
    return
  }
  poolLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/resourcePool/labelValueOptions', poolPage.value + 1, {}, false)
    poolOptions.value.push(...result.rows)
    poolPage.value = result.pageNum
    poolHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    poolLoading.value = false
  }
}

async function loadItemOptions() {
  if (itemLoading.value || !itemHasMore.value) {
    return
  }
  itemLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/planUnit/itemOptions', itemPage.value + 1, {}, false)
    itemOptions.value.push(...result.rows)
    itemPage.value = result.pageNum
    itemHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    itemLoading.value = false
  }
}

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      poolPage.value === 0 ? loadPoolOptions() : Promise.resolve(),
      itemPage.value === 0 ? loadItemOptions() : Promise.resolve(),
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open" :title="title"
                       eyebrow="消耗矩阵" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池编码</span>
        <SystemPagedSelectField v-model="model.poolCode" :has-more="poolHasMore" :loading-more="poolLoading"
                                :options="poolOptions" placeholder="请选择资源池编码"
                                @load-more="loadPoolOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料编码</span>
        <SystemPagedSelectField v-model="model.itemCode" :has-more="itemHasMore" :loading-more="itemLoading"
                                :options="itemOptions" placeholder="请选择物料编码" @load-more="loadItemOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="stdHoursPerUnit">
        <span>单件标准工时</span><input v-model="model.stdHoursPerUnit" min="0.0001" required step="0.0001"
                                        type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="setupTime">
        <span>准备时间</span><input v-model="model.setupTime" min="0" step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="yieldRate">
        <span>良率</span><input v-model="model.yieldRate" max="1" min="0" step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="changeoverCost">
        <span>换型成本</span><input v-model="model.changeoverCost" min="0" step="0.0001" type="number"/>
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
