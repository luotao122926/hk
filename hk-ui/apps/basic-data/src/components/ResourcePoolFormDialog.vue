<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  createEmptyResourcePool,
  getCommonApiOptions,
  getCommonEnumOptions,
  type LabelValue,
  type ResourcePoolRow
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ResourcePoolRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ResourcePoolRow] }>()
const model = reactive<ResourcePoolRow>(createEmptyResourcePool())
const types = ref<LabelValue<string>[]>([])
const planLocations = ref<LabelValue[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const orgOptions = computed(() => model.planLocationCode && !planLocations.value.some(option => option.value === model.planLocationCode)
    ? [{
      value: model.planLocationCode,
      label: model.planLocationName || model.planLocationCode
    }, ...planLocations.value] : planLocations.value)

watch(() => props.modelValue, value => Object.assign(model, {
      id: undefined,
      planLocationId: undefined,
      planLocationName: undefined
    },
    createEmptyResourcePool(), value), {immediate: true, deep: true})

async function loadPlanLocations() {
  if (loadingOptions.value || !hasMore.value) {
    return
  }
  loadingOptions.value = true
  optionError.value = ''
  try {
    const response = await getCommonApiOptions('/basic-data/planLocation/labelValueOptions', pageNum.value + 1, {}, false)
    planLocations.value.push(...response.rows)
    pageNum.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载计划地点选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, async open => {
  if (!open) {
    return
  }
  optionError.value = ''
  try {
    const [options] = await Promise.all([
      getCommonEnumOptions('ResourcePoolType', runtimeEnv.prefixes.basicData, false),
      pageNum.value === 0 ? loadPlanLocations() : Promise.resolve()
    ])
    types.value = options
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载资源池类型失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="资源池"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池编码</span><input v-model.trim="model.poolCode" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="poolName">
        <span>资源池名称</span><input v-model.trim="model.poolName" maxlength="50" required/>
      </label>
      <label class="system-dialog-field" data-column-code="poolType">
        <span>资源池类型</span>
        <SystemSelectField v-model="model.poolType" :options="types" placeholder="请选择资源池类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="planLocationCode">
        <span>计划地点</span>
        <SystemPagedSelectField v-model="model.planLocationCode" :has-more="hasMore" :loading-more="loadingOptions"
                                :options="orgOptions" placeholder="请选择计划地点"
                                @load-more="loadPlanLocations"/>
      </label>
      <label class="system-dialog-field" data-column-code="criticalResourceFlag">
        <span>是否关键资源</span>
        <SystemBooleanSwitch v-model="model.criticalResourceFlag" active-value="是" aria-label="是否关键资源"
                             inactive-value="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
