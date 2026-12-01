<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyRoutingStep, listRoutings, listOperations, type RoutingRow, type OperationRow, type RoutingStepRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: RoutingStepRow}>()
const emit = defineEmits<{close: []; submit: [payload: RoutingStepRow]}>()
const model = reactive(createEmptyRoutingStep())
const routingRows = ref<RoutingRow[]>([])
const operationRows = ref<OperationRow[]>([])
const optionError = shallowRef('')
const paging = reactive({
  routing: {page: 0, loading: false, hasMore: true},
  operation: {page: 0, loading: false, hasMore: true}
})
const routingOptions = computed(() => {
  const options = routingRows.value.filter(row => row.id != null)
      .map(row => ({value: row.id!, label: `${row.routingName}（${row.routingCode}）`}))
  if (model.routingId && !options.some(row => String(row.value) === String(model.routingId))) {
    options.unshift({value: model.routingId, label: model.routingName ? `${model.routingName}（${model.routingCode}）` : '当前工艺路径'})
  }
  return options
})
const operationOptions = computed(() => {
  const options = operationRows.value.filter(row => row.id != null)
      .map(row => ({value: row.id!, label: `${row.operationName}（${row.operationCode}）`}))
  if (model.operationId && !options.some(row => String(row.value) === String(model.operationId))) {
    options.unshift({value: model.operationId, label: model.operationName ? `${model.operationName}（${model.operationCode}）` : '当前工序'})
  }
  return options
})

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyRoutingStep(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'routing' | 'operation') {
  const state = paging[kind]
  if (state.loading || !state.hasMore) {
    return
  }
  state.loading = true
  optionError.value = ''
  try {
    const query = {pageNum: state.page + 1, pageSize: 10}
    if (kind === 'routing') {
      const result = await listRoutings(query)
      routingRows.value.push(...result.rows)
      state.hasMore = routingRows.value.length < result.total
    } else {
      const result = await listOperations(query)
      operationRows.value.push(...result.rows)
      state.hasMore = operationRows.value.length < result.total
    }
    state.page++
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    state.loading = false
  }
}

watch(() => props.open, open => {
  if (open) {
    optionError.value = ''
    if (paging.routing.page === 0) {
      void loadOptions('routing')
    }
    if (paging.operation.page === 0) {
      void loadOptions('operation')
    }
  }
}, {immediate: true})

function selectRouting(value: string | number | Array<string | number> | null) {
  model.routingId = Array.isArray(value) ? null : value
  const row = routingRows.value.find(item => String(item.id) === String(model.routingId))
  model.routingCode = row?.routingCode || ''
  model.routingName = row?.routingName || ''
}

function selectOperation(value: string | number | Array<string | number> | null) {
  model.operationId = Array.isArray(value) ? null : value
  const row = operationRows.value.find(item => String(item.id) === String(model.operationId))
  model.operationCode = row?.operationCode || ''
  model.operationName = row?.operationName || ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="工艺路径步骤" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="routingCode"><span>工艺路径</span>
        <SystemPagedSelectField :model-value="model.routingId" :options="routingOptions" :has-more="paging.routing.hasMore"
                                :loading-more="paging.routing.loading" :disabled="loading" searchable placeholder="请选择工艺路径"
                                @update:model-value="selectRouting" @load-more="loadOptions('routing')"/>
      </label>
      <label class="system-dialog-field" data-column-code="operationCode"><span>工序</span>
        <SystemPagedSelectField :model-value="model.operationId" :options="operationOptions" :has-more="paging.operation.hasMore"
                                :loading-more="paging.operation.loading" :disabled="loading" searchable placeholder="请选择工序"
                                @update:model-value="selectOperation" @load-more="loadOptions('operation')"/>
      </label>
      <label class="system-dialog-field" data-column-code="seqNo"><span>顺序号</span>
        <input v-model.number="model.seqNo" type="number" min="1" max="9999" step="1" required :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="sandblastingNumber"><span>喷砂层数</span>
        <input v-model.number="model.sandblastingNumber" type="number" min="0" max="2147483647" step="1" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="sandblastingTime"><span>喷砂时间（分钟）</span>
        <input v-model.number="model.sandblastingTime" type="number" min="0" max="2147483647" step="1" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="dryTime"><span>干燥时间（小时）</span>
        <input v-model.number="model.dryTime" type="number" min="0" max="2147483647" step="1" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span>
        <BasicDataStatusSwitch v-model="model.status" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span>
        <textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
