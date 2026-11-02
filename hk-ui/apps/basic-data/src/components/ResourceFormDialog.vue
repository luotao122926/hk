<script lang="ts" setup>
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  createEmptyResource,
  getCommonApiOptions,
  getCommonEnumOptions,
  type LabelValue,
  type ResourceRow
} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ResourceRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: ResourceRow] }>()
const model = reactive<ResourceRow>(createEmptyResource())
const types = ref<LabelValue<string>[]>([])
const pools = ref<LabelValue[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const orgOptions = computed(() => model.poolCode && !pools.value.some(option => option.value === model.poolCode)
    ? [{value: model.poolCode, label: model.poolName || model.poolCode}, ...pools.value] : pools.value)

watch(() => props.modelValue, value => Object.assign(model, {id: undefined, poolId: undefined, poolName: undefined},
    createEmptyResource(), value), {immediate: true, deep: true})

async function loadResourcePools() {
  if (loadingOptions.value || !hasMore.value) {
    return
  }
  loadingOptions.value = true
  optionError.value = ''
  try {
    const response = await getCommonApiOptions('/basic-data/resourcePool/labelValueOptions', pageNum.value + 1, {}, false)
    pools.value.push(...response.rows)
    pageNum.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载资源池选项失败'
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
      getCommonEnumOptions('ResourceType', runtimeEnv.prefixes.basicData, false),
      pageNum.value === 0 ? loadResourcePools() : Promise.resolve()
    ])
    types.value = options
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载资源类型失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage || optionError" :loading="loading" :open="open"
                       :title="title" eyebrow="资源"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="resourceCode">
        <span>资源编码</span><input v-model.trim="model.resourceCode" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="resourceName">
        <span>资源名称</span><input v-model.trim="model.resourceName" maxlength="50" required/>
      </label>
      <label class="system-dialog-field" data-column-code="resourceType">
        <span>资源类型</span>
        <SystemSelectField v-model="model.resourceType" :options="types" placeholder="请选择资源类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="poolCode">
        <span>资源池</span>
        <SystemPagedSelectField v-model="model.poolCode" :has-more="hasMore" :loading-more="loadingOptions"
                                :options="orgOptions" placeholder="请选择资源池"
                                @load-more="loadResourcePools"/>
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
