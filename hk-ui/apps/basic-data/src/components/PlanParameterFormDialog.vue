<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyPlanParameter, getCommonApiOptions, getCommonEnumOptions, type PlanParameterRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: PlanParameterRow
}>()
const emit = defineEmits<{close: []; submit: [payload: PlanParameterRow]}>()
const model = reactive<PlanParameterRow>(createEmptyPlanParameter())
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})
const planUnitIdRows = ref<LabelValue[]>([])
const planUnitIdPage = shallowRef(0)
const planUnitIdHasMore = shallowRef(true)
const planUnitIdLoading = shallowRef(false)
const planUnitIdOptions = computed(() => model.planUnitId && !planUnitIdRows.value.some(option => option.value === model.planUnitId)
    ? [{value: model.planUnitId, label: model.planUnitId}, ...planUnitIdRows.value] : planUnitIdRows.value)

async function loadplanUnitId() {
  if (planUnitIdLoading.value || !planUnitIdHasMore.value) {
    return
  }
  planUnitIdLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/planUnit/labelValueOptions', planUnitIdPage.value + 1, {}, false)
    planUnitIdRows.value.push(...result.rows)
    planUnitIdPage.value = result.pageNum
    planUnitIdHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载计划单元失败'
  } finally {
    planUnitIdLoading.value = false
  }
}

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyPlanParameter(), value)
}, {immediate: true, deep: true})

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      planUnitIdPage.value === 0 ? loadplanUnitId() : Promise.resolve(),
      ...["LotSizeRule","PlanBucketGranularity"].map(async type => {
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
                       :error-message="errorMessage || optionError" eyebrow="计划参数"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元编号</span><SystemPagedSelectField v-model="model.planUnitId" :options="planUnitIdOptions" :has-more="planUnitIdHasMore"
                                :loading-more="planUnitIdLoading" placeholder="请选择计划单元编号" @load-more="loadplanUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeRule">
        <span>批量规则</span><SystemSelectField v-model="model.lotSizeRule" :options="enumOptions.LotSizeRule || []" placeholder="请选择批量规则"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeBase">
        <span>批量基数</span><input v-model="model.lotSizeBase" type="number" min="0.0001" max="99999999999999999999.9999" step="0.0001" :required="model.lotSizeRule === 'FOQ'"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeMax">
        <span>最大批量</span><input v-model="model.lotSizeMax" type="number" min="0.0001" max="99999999999999999999.9999" step="0.0001"/>
      </label>
      <label class="system-dialog-field" data-column-code="safetyStockLevel">
        <span>安全库存水位</span><input v-model="model.safetyStockLevel" type="number" min="0" max="99999999999999999999.9999" step="0.0001"/>
      </label>
      <label class="system-dialog-field" data-column-code="safetyCoverageDays">
        <span>安全覆盖天数</span><input v-model.number="model.safetyCoverageDays" type="number" min="0" max="99999" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="frozenDays">
        <span>冻结天数</span><input v-model.number="model.frozenDays" type="number" min="0" max="999" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="slushyDays">
        <span>协商期天数</span><input v-model.number="model.slushyDays" type="number" min="0" max="999" step="1"/>
      </label>
      <label class="system-dialog-field" data-column-code="planBucketGranularity">
        <span>计划时间粒度</span><SystemSelectField v-model="model.planBucketGranularity" :options="enumOptions.PlanBucketGranularity || []" placeholder="请选择计划时间粒度"/>
      </label>
      <label class="system-dialog-field" data-column-code="inventoryTarget">
        <span>目标库存</span><input v-model="model.inventoryTarget" type="number" min="0" max="9999999999.9999" step="0.0001"/>
      </label>
      <label class="system-dialog-field" data-column-code="holdingCostRate">
        <span>持有成本费率</span><input v-model="model.holdingCostRate" type="number" min="0" max="99999.9999" step="0.0001"/>
      </label>
      <label class="system-dialog-field" data-column-code="maxInventory">
        <span>最大库存</span><input v-model="model.maxInventory" type="number" min="0" max="99999999999999999999.9999" step="0.0001"/>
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

