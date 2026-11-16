<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyRoutingStep, getCommonApiOptions, type LabelValue, type RoutingStepRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: RoutingStepRow
}>()
const emit = defineEmits<{close: []; submit: [payload: RoutingStepRow]}>()
const model = reactive<RoutingStepRow>(createEmptyRoutingStep())
const options = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const routingOptions = computed(() => model.routingId && !options.value.some(row => String(row.value) === String(model.routingId))
    ? [{value: model.routingId, label: model.routingName ? `${model.routingName}（${model.routingCode}）` : '当前工序'}, ...options.value]
    : options.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyRoutingStep(), value)
}, {immediate: true, deep: true})

async function loadOptions() {
  if (loadingOptions.value || !hasMore.value) return
  loadingOptions.value = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/routingStep/routingOptions', page.value + 1, {}, false)
    options.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载工序选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, open => {
  if (open && page.value === 0) void loadOptions()
}, {immediate: true})

function selectRouting(value: string | number | Array<string | number> | null) {
  model.routingId = Array.isArray(value) ? null : value
  model.routingCode = ''
  model.routingName = ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading || loadingOptions" :title="title"
                       :error-message="errorMessage || optionError" eyebrow="工艺路径"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="routingStepCode">
        <span>工艺路径编号</span><input v-model.trim="model.routingStepCode" maxlength="20" required :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="seqNo">
        <span>顺序号</span><input v-model.number="model.seqNo" type="number" min="1" max="9999" step="1" required :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="routingCode">
        <span>工序</span>
        <SystemPagedSelectField :model-value="model.routingId" :options="routingOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" :disabled="loading" searchable placeholder="请选择工序"
                                @update:model-value="selectRouting" @load-more="loadOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
