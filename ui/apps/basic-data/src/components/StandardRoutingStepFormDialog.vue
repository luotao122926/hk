<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyStandardRoutingStep, getCommonApiOptions, type LabelValue, type StandardRoutingStepRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: StandardRoutingStepRow
}>()
const emit = defineEmits<{close: []; submit: [payload: StandardRoutingStepRow]}>()
const model = reactive<StandardRoutingStepRow>(createEmptyStandardRoutingStep())
const options = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const standardRoutingOptions = computed(() => model.standardRoutingId && !options.value.some(row => String(row.value) === String(model.standardRoutingId))
    ? [{value: model.standardRoutingId, label: model.standardRoutingName ? `${model.standardRoutingName}（${model.standardRoutingCode}）` : '当前标准工序'}, ...options.value]
    : options.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyStandardRoutingStep(), value)
}, {immediate: true, deep: true})

async function loadOptions() {
  if (loadingOptions.value || !hasMore.value) return
  loadingOptions.value = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/standardRoutingStep/standardRoutingOptions', page.value + 1, {}, false)
    options.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载标准工序选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, open => {
  if (open && page.value === 0) void loadOptions()
}, {immediate: true})

function selectStandardRouting(value: string | number | Array<string | number> | null) {
  model.standardRoutingId = Array.isArray(value) ? null : value
  model.standardRoutingCode = ''
  model.standardRoutingName = ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading || loadingOptions" :title="title"
                       :error-message="errorMessage || optionError" eyebrow="标准工艺路径"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="standardRoutingStepCode">
        <span>标准工艺路径编号</span><input v-model.trim="model.standardRoutingStepCode" maxlength="20" required :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="seqNo">
        <span>顺序号</span><input v-model.number="model.seqNo" type="number" min="1" max="9999" step="1" required :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="standardRoutingCode">
        <span>标准工序</span>
        <SystemPagedSelectField :model-value="model.standardRoutingId" :options="standardRoutingOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" :disabled="loading" searchable placeholder="请选择标准工序"
                                @update:model-value="selectStandardRouting" @load-more="loadOptions"/>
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
