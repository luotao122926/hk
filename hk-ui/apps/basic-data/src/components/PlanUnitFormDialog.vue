<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyPlanUnit, getCommonApiOptions, getCommonEnumOptions, type PlanUnitRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: PlanUnitRow
}>()
const emit = defineEmits<{close: []; submit: [payload: PlanUnitRow]}>()
const model = reactive<PlanUnitRow>(createEmptyPlanUnit())
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})
const itemCodeRows = ref<LabelValue[]>([])
const itemCodePage = shallowRef(0)
const itemCodeHasMore = shallowRef(true)
const itemCodeLoading = shallowRef(false)
const itemCodeOptions = computed(() => model.itemCode && !itemCodeRows.value.some(option => option.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemCode}, ...itemCodeRows.value] : itemCodeRows.value)

async function loaditemCode() {
  if (itemCodeLoading.value || !itemCodeHasMore.value) {
    return
  }
  itemCodeLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/planUnit/itemOptions', itemCodePage.value + 1, {}, false)
    itemCodeRows.value.push(...result.rows)
    itemCodePage.value = result.pageNum
    itemCodeHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载物料失败'
  } finally {
    itemCodeLoading.value = false
  }
}

const planLocationCodeRows = ref<LabelValue[]>([])
const planLocationCodePage = shallowRef(0)
const planLocationCodeHasMore = shallowRef(true)
const planLocationCodeLoading = shallowRef(false)
const planLocationCodeOptions = computed(() => model.planLocationCode && !planLocationCodeRows.value.some(option => option.value === model.planLocationCode)
    ? [{value: model.planLocationCode, label: model.planLocationCode}, ...planLocationCodeRows.value] : planLocationCodeRows.value)

async function loadplanLocationCode() {
  if (planLocationCodeLoading.value || !planLocationCodeHasMore.value) {
    return
  }
  planLocationCodeLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/planLocation/labelValueOptions', planLocationCodePage.value + 1, {}, false)
    planLocationCodeRows.value.push(...result.rows)
    planLocationCodePage.value = result.pageNum
    planLocationCodeHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载计划地点失败'
  } finally {
    planLocationCodeLoading.value = false
  }
}

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyPlanUnit(), value)
}, {immediate: true, deep: true})

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      itemCodePage.value === 0 ? loaditemCode() : Promise.resolve(),
      planLocationCodePage.value === 0 ? loadplanLocationCode() : Promise.resolve(),
      ...["PlanUnitGrowthRule"].map(async type => {
        enumOptions.value[type] = await getCommonEnumOptions(type, runtimeEnv.prefixes.basicData, false)
      })
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载枚举失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :title="title" :loading="loading"
                       :error-message="errorMessage || optionError" eyebrow="计划单元"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元编号</span><input :value="model.planUnitId || '保存后自动生成'" disabled/>
      </label>
      <label class="system-dialog-field" data-column-code="itemCode">
        <span>物料编码</span><SystemPagedSelectField v-model="model.itemCode" :options="itemCodeOptions" :has-more="itemCodeHasMore"
                                :loading-more="itemCodeLoading" placeholder="请选择物料编码" @load-more="loaditemCode"/>
      </label>
      <label class="system-dialog-field" data-column-code="planLocationCode">
        <span>计划地点代码</span><SystemPagedSelectField v-model="model.planLocationCode" :options="planLocationCodeOptions" :has-more="planLocationCodeHasMore"
                                :loading-more="planLocationCodeLoading" placeholder="请选择计划地点代码" @load-more="loadplanLocationCode"/>
      </label>
      <label class="system-dialog-field" data-column-code="growthRule">
        <span>建行规则</span><SystemSelectField v-model="model.growthRule" :options="enumOptions.PlanUnitGrowthRule || []" placeholder="请选择建行规则"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>状态</span><BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

