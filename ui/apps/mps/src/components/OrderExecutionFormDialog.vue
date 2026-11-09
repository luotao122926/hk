<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyOrderExecution, getCommonApiOptions, getCommonEnumOptions, getOrderLineReference,
    type LabelValue, type OrderExecutionRow} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'

const props = defineProps<{open: boolean; loading: boolean; ready: boolean; title: string;
    errorMessage: string; modelValue: OrderExecutionRow}>()
const emit = defineEmits<{close: []; submit: [payload: OrderExecutionRow]}>()
const model = reactive(createEmptyOrderExecution())
const options = ref<LabelValue[]>([])
const statuses = ref<LabelValue<string>[]>([])
const sources = ref<LabelValue<string>[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const resolving = shallowRef(false)
const optionError = shallowRef('')
let session = 0
let referenceVersion = 0
const selectedOptions = computed(() => model.orderLineId && !options.value.some(row => String(row.value) === model.orderLineId)
    ? [{value: model.orderLineId, label: model.orderCode ? `${model.orderCode} / ${model.orderLineNo || '-'}` : '未找到订单行'}, ...options.value]
    : options.value)
watch(() => props.modelValue, value => {
    Object.keys(model).forEach(key => delete (model as unknown as Record<string, unknown>)[key])
    Object.assign(model, createEmptyOrderExecution(), value)
}, {immediate: true, deep: true})

async function loadMore() {
    if (loadingOptions.value || !hasMore.value) return
    const version = session
    loadingOptions.value = true
    try {
        const result = await getCommonApiOptions('/basic-data/salesOrder/lineOptions', page.value + 1, {}, false)
        if (version !== session) return
        options.value.push(...result.rows)
        page.value = result.pageNum
        hasMore.value = result.hasMore
        optionError.value = ''
    } catch (error) {
        if (version === session) optionError.value = error instanceof Error ? error.message : '加载订单行失败'
    } finally {
        if (version === session) loadingOptions.value = false
    }
}
async function selectLine(value: string | number | (string | number)[] | null | undefined) {
    const version = ++referenceVersion
    model.orderLineId = value == null ? null : String(value)
    for (const key of ['orderCode','orderLineNo','planUnitId','itemCode','itemName','planLocationCode','planLocationName'] as const) model[key] = null
    optionError.value = ''
    if (!model.orderLineId) {resolving.value = false; return}
    resolving.value = true
    try {
        const result = await getOrderLineReference(model.orderLineId)
        if (version !== referenceVersion) return
        const source = result.data?.find(row => String(row.id) === model.orderLineId)
        if (!source) throw new Error('客户订单行不存在或无权引用')
        for (const key of ['orderCode','orderLineNo','planUnitId','itemCode','itemName','planLocationCode','planLocationName'] as const) model[key] = source[key] ?? null
    } catch (error) {
        if (version === referenceVersion) optionError.value = error instanceof Error ? error.message : '加载订单行关联失败'
    } finally {
        if (version === referenceVersion) resolving.value = false
    }
}
watch(() => props.open, async open => {
    ++session
    ++referenceVersion
    loadingOptions.value = false
    resolving.value = false
    if (!open) return
    options.value = []
    page.value = 0
    hasMore.value = true
    optionError.value = ''
    void loadMore()
    const version = session
    try {
        const values = await Promise.all([getCommonEnumOptions('OrderExecutionStatus', runtimeEnv.prefixes.mps, false),
            getCommonEnumOptions('OrderExecutionDataSource', runtimeEnv.prefixes.mps, false)])
        if (version === session) {statuses.value = values[0]; sources.value = values[1]}
    } catch (error) {
        if (version === session) optionError.value = error instanceof Error ? error.message : '加载执行枚举失败'
    }
}, {immediate: true})
</script>

<template>
  <SystemDialog :open="open" :title="title" eyebrow="订单行执行" :loading="loading || resolving"
                :confirm-disabled="!ready || !!optionError" width="min(820px, 100%)"
                @close="emit('close')" @submit="emit('submit', {...model})">
    <p v-if="errorMessage || optionError" class="system-dialog-error" role="alert">{{ errorMessage || optionError }}</p>
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="orderLineId">
        <span>客户订单行</span>
        <SystemPagedSelectField :model-value="model.orderLineId" :options="selectedOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" placeholder="请选择订单编码 / 行号"
                                @load-more="loadMore" @update:model-value="selectLine"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemName"><span>物料名称</span><input :value="model.itemName || '-'" readonly/></label>
      <label class="system-dialog-field" data-column-code="itemCode"><span>物料编码</span><input :value="model.itemCode || '-'" readonly/></label>
      <label class="system-dialog-field" data-column-code="planLocationCode"><span>计划地点编码</span><input :value="model.planLocationCode || '-'" readonly/></label>
      <label class="system-dialog-field" data-column-code="planLocationName"><span>计划地点名称</span><input :value="model.planLocationName || '-'" readonly/></label>
      <label class="system-dialog-field" data-column-code="actualCompletedQty"><span>实际完成数量</span>
        <input v-model.trim="model.actualCompletedQty" inputmode="numeric" maxlength="20" pattern="[0-9]{1,20}" required/>
      </label>
      <label class="system-dialog-field" data-column-code="actualStartDate"><span>实际开工日期</span><SystemDatePicker v-model="model.actualStartDate" type="date"/></label>
      <label class="system-dialog-field" data-column-code="expectedFinishDate"><span>预计完工日期</span><SystemDatePicker v-model="model.expectedFinishDate" type="date"/></label>
      <label class="system-dialog-field" data-column-code="actualFinishDate"><span>实际完工日期</span><SystemDatePicker v-model="model.actualFinishDate" type="date"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>执行状态</span><SystemSelectField v-model="model.status" :options="statuses"/></label>
      <label class="system-dialog-field" data-column-code="dataSource"><span>数据来源</span><SystemSelectField v-model="model.dataSource" :options="sources"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/></label>
    </div>
  </SystemDialog>
</template>
