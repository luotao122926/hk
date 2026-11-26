<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyItemRoutingStage, getCommonApiOptions, type LabelValue, type ItemRoutingStageRow} from 'core'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ItemRoutingStageRow}>()
const emit = defineEmits<{close: []; submit: [payload: ItemRoutingStageRow]}>()
const model = reactive<ItemRoutingStageRow>(createEmptyItemRoutingStage())
const items = ref<LabelValue[]>([])
const segments = ref<LabelValue[]>([])
const pages = reactive({item: 0, segment: 0})
const more = reactive({item: true, segment: true})
const pending = reactive({item: false, segment: false})
const optionError = shallowRef('')
const busy = computed(() => props.loading || pending.item || pending.segment)
const itemOptions = computed(() => model.itemCode && !items.value.some(row => row.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemName ? `${model.itemName}（${model.itemCode}）` : '当前物料'}, ...items.value] : items.value)
const segmentOptions = computed(() => model.processSegmentCode && !segments.value.some(row => row.value === model.processSegmentCode)
    ? [{value: model.processSegmentCode, label: model.processSegmentName ? `${model.processSegmentName}（${model.processSegmentCode}）` : '当前工艺段'}, ...segments.value] : segments.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyItemRoutingStage(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'item' | 'segment') {
  if (pending[kind] || !more[kind]) return
  pending[kind] = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions(kind === 'item' ? '/basic-data/item/codeOptions' : '/mps/processSegment/codeOptions', pages[kind] + 1, {}, false)
    ;(kind === 'item' ? items : segments).value.push(...result.rows)
    pages[kind] = result.pageNum
    more[kind] = result.hasMore
  } catch (error) {optionError.value = error instanceof Error ? error.message : '加载关联选项失败'}
  finally {pending[kind] = false}
}
watch(() => props.open, open => {
  if (open) {
    if (pages.item === 0) void loadOptions('item')
    if (pages.segment === 0) void loadOptions('segment')
  }
}, {immediate: true})

function selectSource(kind: 'item' | 'segment', value: string | number | Array<string | number> | null) {
  const code = value == null || Array.isArray(value) ? '' : String(value)
  const options = kind === 'item' ? items.value : segments.value
  const label = options.find(option => option.value === code)?.label || ''
  const suffix = `（${code}）`
  const name = label.endsWith(suffix) ? label.slice(0, -suffix.length) : label
  if (kind === 'item') {model.itemId = null; model.itemCode = code; model.itemName = name}
  else {model.processSegmentId = null; model.processSegmentCode = code; model.processSegmentName = name}
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError" eyebrow="物料工艺路线" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="itemCode"><span>物料编码</span>
        <SystemPagedSelectField :model-value="model.itemCode" :options="itemOptions" :has-more="more.item" :loading-more="pending.item" :disabled="loading" searchable placeholder="请选择物料" @update:model-value="selectSource('item', $event)" @load-more="loadOptions('item')"/>
      </label>
      <label class="system-dialog-field" data-column-code="itemName"><span>物料名称</span><input :value="model.itemName" readonly/></label>
      <label class="system-dialog-field" data-column-code="routingVersion"><span>工艺路线版本</span><input v-model="model.routingVersion" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="processSegmentCode"><span>工艺段编码</span>
        <SystemPagedSelectField :model-value="model.processSegmentCode" :options="segmentOptions" :has-more="more.segment" :loading-more="pending.segment" :disabled="loading" searchable placeholder="请选择工艺段" @update:model-value="selectSource('segment', $event)" @load-more="loadOptions('segment')"/>
      </label>
      <label class="system-dialog-field" data-column-code="processSegmentName"><span>工艺段名称</span><input :value="model.processSegmentName" readonly/></label>
      <label class="system-dialog-field" data-column-code="cycleDays"><span>周期（天）</span><input v-model="model.cycleDays" inputmode="decimal" maxlength="13" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>
