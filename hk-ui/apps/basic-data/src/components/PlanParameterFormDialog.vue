<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  createEmptyPlanParameter,
  getCommonApiOptions,
  getCommonEnumOptions,
  type LabelValue,
  type PlanParameterRow
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: PlanParameterRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: PlanParameterRow] }>()
const model = reactive<PlanParameterRow>(createEmptyPlanParameter())
const optionError = shallowRef('')
const enumOptions = ref<Record<string, LabelValue<string>[]>>({})
const planUnitIdRows = ref<LabelValue[]>([])
const planUnitIdPage = shallowRef(0)
const planUnitIdHasMore = shallowRef(true)
const planUnitIdLoading = shallowRef(false)
const planUnitIdOptions = computed(() => model.planUnitId && !planUnitIdRows.value.some(option => option.value === model.planUnitId)
    ? [{value: model.planUnitId, label: "未找到计划单元"}, ...planUnitIdRows.value] : planUnitIdRows.value)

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
      ...["LotSizeRule", "PlanBucketGranularity"].map(async type => {
        enumOptions.value[type] = await getCommonEnumOptions(type, runtimeEnv.prefixes.basicData, false)
      })
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载枚举失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="计划参数"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元</span>
        <SystemPagedSelectField v-model="model.planUnitId" :has-more="planUnitIdHasMore" :loading-more="planUnitIdLoading"
                                :options="planUnitIdOptions" placeholder="请选择计划单元"
                                @load-more="loadplanUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeRule">
        <span>批量规则</span>
        <SystemSelectField v-model="model.lotSizeRule" :options="enumOptions.LotSizeRule || []"
                           placeholder="请选择批量规则"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeBase">
        <span>批量基数</span><input v-model="model.lotSizeBase" :required="model.lotSizeRule === 'FOQ'" max="99999999999999999999.9999"
                                    min="0.0001" step="0.0001"
                                    type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="lotSizeMax">
        <span>最大批量</span><input v-model="model.lotSizeMax" max="99999999999999999999.9999" min="0.0001"
                                    step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="safetyStockLevel">
        <span>安全库存水位</span><input v-model="model.safetyStockLevel" max="99999999999999999999.9999" min="0"
                                        step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="safetyCoverageDays">
        <span>安全覆盖天数</span><input v-model.number="model.safetyCoverageDays" max="99999" min="0" step="1"
                                        type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="frozenDays">
        <span>冻结天数</span><input v-model.number="model.frozenDays" max="999" min="0" step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="slushyDays">
        <span>协商期天数</span><input v-model.number="model.slushyDays" max="999" min="0" step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="planBucketGranularity">
        <span>计划时间粒度</span>
        <SystemSelectField v-model="model.planBucketGranularity" :options="enumOptions.PlanBucketGranularity || []"
                           placeholder="请选择计划时间粒度"/>
      </label>
      <label class="system-dialog-field" data-column-code="inventoryTarget">
        <span>目标库存</span><input v-model="model.inventoryTarget" max="9999999999.9999" min="0" step="0.0001"
                                    type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="holdingCostRate">
        <span>持有成本费率</span><input v-model="model.holdingCostRate" max="99999.9999" min="0" step="0.0001"
                                        type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="maxInventory">
        <span>最大库存</span><input v-model="model.maxInventory" max="99999999999999999999.9999" min="0" step="0.0001"
                                    type="number"/>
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

