<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {createEmptyPlanLocation, getCommonApiOptions, getCommonEnumOptions, type PlanLocationRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: PlanLocationRow
}>()
const emit = defineEmits<{close: []; submit: [payload: PlanLocationRow]}>()
const model = reactive<PlanLocationRow>(createEmptyPlanLocation())
const types = ref<LabelValue<string>[]>([])
const organizations = ref<LabelValue[]>([])
const pageNum = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const orgOptions = computed(() => model.orgCode && !organizations.value.some(option => option.value === model.orgCode)
    ? [{value: model.orgCode, label: model.orgName || model.orgCode}, ...organizations.value] : organizations.value)

watch(() => props.modelValue, value => Object.assign(model, createEmptyPlanLocation(),
    {id: undefined, orgId: undefined, orgName: undefined}, value), {immediate: true, deep: true})

async function loadOrganizations() {
  if (loadingOptions.value || !hasMore.value) {
    return
  }
  loadingOptions.value = true
  optionError.value = ''
  try {
    const response = await getCommonApiOptions('/basic-data/planLocation/orgOptions', pageNum.value + 1, {}, false)
    organizations.value.push(...response.rows)
    pageNum.value = response.pageNum
    hasMore.value = response.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载组织选项失败'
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
      getCommonEnumOptions('PlanLocationType', runtimeEnv.prefixes.basicData, false),
      pageNum.value === 0 ? loadOrganizations() : Promise.resolve()
    ])
    types.value = options
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载地点类型失败'
  }
}, {immediate: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :title="title" :loading="loading"
                       :error-message="errorMessage || optionError" eyebrow="计划地点"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="planLocationCode">
        <span>计划地点代码</span><input v-model.trim="model.planLocationCode" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="locationName">
        <span>地点名称</span><input v-model.trim="model.locationName" maxlength="50" required/>
      </label>
      <label class="system-dialog-field" data-column-code="locationType">
        <span>地点类型</span><SystemSelectField v-model="model.locationType" :options="types" placeholder="请选择地点类型"/>
      </label>
      <label class="system-dialog-field" data-column-code="orgCode">
        <span>所属组织</span>
        <SystemPagedSelectField v-model="model.orgCode" :options="orgOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" placeholder="可留空" @load-more="loadOrganizations"/>
      </label>
      <label class="system-dialog-field" data-column-code="enabledFlag">
        <span>是否启用</span>
        <SystemBooleanSwitch v-model="model.enabledFlag" active-value="是" inactive-value="否" aria-label="是否启用"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span><BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>
