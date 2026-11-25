<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {createEmptyStandardRoutingResourcePool, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type StandardRoutingResourcePoolRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: StandardRoutingResourcePoolRow
}>()
const emit = defineEmits<{close: []; submit: [payload: StandardRoutingResourcePoolRow]}>()
const model = reactive<StandardRoutingResourcePoolRow>(createEmptyStandardRoutingResourcePool())
const standardRoutings = ref<LabelValue[]>([])
const pools = ref<LabelValue[]>([])
const priorities = ref<LabelValue<string>[]>([])
const standardRoutingPage = shallowRef(0)
const poolPage = shallowRef(0)
const standardRoutingHasMore = shallowRef(true)
const poolHasMore = shallowRef(true)
const standardRoutingLoading = shallowRef(false)
const poolLoading = shallowRef(false)
const priorityLoading = shallowRef(false)
const optionError = shallowRef('')
const busy = computed(() => props.loading || standardRoutingLoading.value || poolLoading.value || priorityLoading.value)
const standardRoutingOptions = computed(() => model.standardRoutingId && !standardRoutings.value.some(row => String(row.value) === String(model.standardRoutingId))
    ? [{value: model.standardRoutingId, label: model.standardRoutingName ? `${model.standardRoutingName}（${model.standardRoutingCode}）` : '当前标准工序'}, ...standardRoutings.value]
    : standardRoutings.value)
const poolOptions = computed(() => model.poolCode && !pools.value.some(row => row.value === model.poolCode)
    ? [{value: model.poolCode, label: model.poolName ? `${model.poolName}（${model.poolCode}）` : '当前资源池'}, ...pools.value]
    : pools.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyStandardRoutingResourcePool(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'standardRouting' | 'pool') {
  const loading = kind === 'standardRouting' ? standardRoutingLoading : poolLoading
  const page = kind === 'standardRouting' ? standardRoutingPage : poolPage
  const more = kind === 'standardRouting' ? standardRoutingHasMore : poolHasMore
  if (loading.value || !more.value) return
  loading.value = true
  try {
    const result = await getCommonApiOptions(`/basic-data/standardRoutingResourcePool/${kind}Options`, page.value + 1, {}, false)
    const options = kind === 'standardRouting' ? standardRoutings : pools
    options.value.push(...result.rows)
    page.value = result.pageNum
    more.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    loading.value = false
  }
}

watch(() => props.open, async open => {
  if (!open) return
  optionError.value = ''
  priorityLoading.value = true
  try {
    await Promise.all([
      standardRoutingPage.value === 0 ? loadOptions('standardRouting') : Promise.resolve(),
      poolPage.value === 0 ? loadOptions('pool') : Promise.resolve(),
      getCommonEnumOptions('StandardRoutingPoolPriority', runtimeEnv.prefixes.basicData, false).then(rows => {priorities.value = rows})
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载优先级选项失败'
  } finally {
    priorityLoading.value = false
  }
}, {immediate: true})

function selectStandardRouting(value: string | number | Array<string | number> | null) {
  model.standardRoutingId = Array.isArray(value) ? null : value
  model.standardRoutingCode = ''
  model.standardRoutingName = ''
}

function selectPool(value: string | number | Array<string | number> | null) {
  model.poolCode = value == null || Array.isArray(value) ? '' : String(value)
  model.poolId = null
  model.poolName = ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="标准工序资源池" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="standardRoutingCode"><span>标准工序</span>
        <SystemPagedSelectField :model-value="model.standardRoutingId" :options="standardRoutingOptions" :has-more="standardRoutingHasMore"
                                :loading-more="standardRoutingLoading" :disabled="loading" searchable placeholder="请选择标准工序"
                                @update:model-value="selectStandardRouting" @load-more="loadOptions('standardRouting')"/>
      </label>
      <label class="system-dialog-field" data-column-code="poolCode"><span>资源池</span>
        <SystemPagedSelectField :model-value="model.poolCode" :options="poolOptions" :has-more="poolHasMore"
                                :loading-more="poolLoading" :disabled="loading" searchable placeholder="请选择资源池"
                                @update:model-value="selectPool" @load-more="loadOptions('pool')"/>
      </label>
      <label class="system-dialog-field" data-column-code="priorityFlag"><span>优先级</span>
        <SystemSelectField v-model="model.priorityFlag" :options="priorities" :disabled="loading" placeholder="请选择主或备"/>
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
