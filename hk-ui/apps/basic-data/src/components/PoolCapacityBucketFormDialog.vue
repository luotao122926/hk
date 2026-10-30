<script lang="ts" setup>
import {reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  createEmptyPoolCapacityBucket,
  getCommonApiOptions,
  getCommonEnumOptions,
  type LabelValue,
  type PoolCapacityBucketRow
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean;
  loading: boolean;
  title: string;
  errorMessage: string;
  modelValue: PoolCapacityBucketRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: PoolCapacityBucketRow] }>()
const model = reactive<PoolCapacityBucketRow>(createEmptyPoolCapacityBucket())
const optionError = shallowRef('')
const granularities = ref<LabelValue<string>[]>([])
const poolOptions = ref<LabelValue[]>([])
const poolPage = shallowRef(0)
const poolHasMore = shallowRef(true)
const poolLoading = shallowRef(false)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyPoolCapacityBucket(), value)
}, {immediate: true, deep: true})

async function loadPoolOptions() {
  if (poolLoading.value || !poolHasMore.value) {
    return
  }
  poolLoading.value = true
  try {
    const result = await getCommonApiOptions('/basic-data/resourcePool/labelValueOptions', poolPage.value + 1, {}, false)
    poolOptions.value.push(...result.rows)
    poolPage.value = result.pageNum
    poolHasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载关联选项失败'
  } finally {
    poolLoading.value = false
  }
}

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    await Promise.all([
      poolPage.value === 0 ? loadPoolOptions() : Promise.resolve(),
      getCommonEnumOptions('PlanBucketGranularity', runtimeEnv.prefixes.basicData, false).then(options => {
        granularities.value = options
      }),
    ])
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载选项失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open" :title="title"
                       eyebrow="池产能桶" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池编码</span>
        <SystemPagedSelectField v-model="model.poolCode" :has-more="poolHasMore" :loading-more="poolLoading"
                                :options="poolOptions" placeholder="请选择资源池编码"
                                @load-more="loadPoolOptions"/>
      </label>
      <label class="system-dialog-field" data-column-code="bucketStartDate">
        <span>时桶起始日期</span>
        <SystemDatePicker v-model="model.bucketStartDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="bucketGranularity">
        <span>时桶粒度</span>
        <SystemSelectField v-model="model.bucketGranularity" :options="granularities"/>
      </label>
      <label class="system-dialog-field" data-column-code="availableHours">
        <span>可用量（小时）</span><input v-model="model.availableHours" min="0" required step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="sourceType">
        <span>来源</span><input v-model="model.sourceType" maxlength="20"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>启停状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
