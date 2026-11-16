<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {createEmptyRoutingResourcePool, getCommonApiOptions, getCommonEnumOptions, type LabelValue, type RoutingResourcePoolRow} from 'core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: RoutingResourcePoolRow
}>()
const emit = defineEmits<{close: []; submit: [payload: RoutingResourcePoolRow]}>()
const model = reactive<RoutingResourcePoolRow>(createEmptyRoutingResourcePool())
const routings = ref<LabelValue[]>([])
const pools = ref<LabelValue[]>([])
const priorities = ref<LabelValue<string>[]>([])
const routingPage = shallowRef(0)
const poolPage = shallowRef(0)
const routingHasMore = shallowRef(true)
const poolHasMore = shallowRef(true)
const routingLoading = shallowRef(false)
const poolLoading = shallowRef(false)
const priorityLoading = shallowRef(false)
const optionError = shallowRef('')
const busy = computed(() => props.loading || routingLoading.value || poolLoading.value || priorityLoading.value)
const routingOptions = computed(() => model.routingId && !routings.value.some(row => String(row.value) === String(model.routingId))
    ? [{value: model.routingId, label: model.routingName ? `${model.routingName}（${model.routingCode}）` : '当前工序'}, ...routings.value]
    : routings.value)
const poolOptions = computed(() => model.poolCode && !pools.value.some(row => row.value === model.poolCode)
    ? [{value: model.poolCode, label: model.poolName ? `${model.poolName}（${model.poolCode}）` : '当前资源池'}, ...pools.value]
    : pools.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyRoutingResourcePool(), value)
}, {immediate: true, deep: true})

async function loadOptions(kind: 'routing' | 'pool') {
  const loading = kind === 'routing' ? routingLoading : poolLoading
  const page = kind === 'routing' ? routingPage : poolPage
  const more = kind === 'routing' ? routingHasMore : poolHasMore
  if (loading.value || !more.value) return
  loading.value = true
  try {
    const result = await getCommonApiOptions(`/basic-data/routingResourcePool/${kind}Options`, page.value + 1, {}, false)
    const options = kind === 'routing' ? routings : pools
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
      routingPage.value === 0 ? loadOptions('routing') : Promise.resolve(),
      poolPage.value === 0 ? loadOptions('pool') : Promise.resolve(),
      getCommonEnumOptions('RoutingPoolPriority', runtimeEnv.prefixes.basicData, false).then(rows => {priorities.value = rows})
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载优先级选项失败'
  } finally {
    priorityLoading.value = false
  }
}, {immediate: true})

function selectRouting(value: string | number | Array<string | number> | null) {
  model.routingId = Array.isArray(value) ? null : value
  model.routingCode = ''
  model.routingName = ''
}

function selectPool(value: string | number | Array<string | number> | null) {
  model.poolCode = value == null || Array.isArray(value) ? '' : String(value)
  model.poolId = null
  model.poolName = ''
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError"
                       eyebrow="工序资源池" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="routingCode"><span>工序</span>
        <SystemPagedSelectField :model-value="model.routingId" :options="routingOptions" :has-more="routingHasMore"
                                :loading-more="routingLoading" :disabled="loading" searchable placeholder="请选择工序"
                                @update:model-value="selectRouting" @load-more="loadOptions('routing')"/>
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
