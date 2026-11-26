<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyProcessSegment, getCommonApiOptions, type LabelValue, type ProcessSegmentRow} from 'core'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ProcessSegmentRow
}>()
const emit = defineEmits<{close: []; submit: [payload: ProcessSegmentRow]}>()
const model = reactive<ProcessSegmentRow>(createEmptyProcessSegment())
const organizations = ref<LabelValue[]>([])
const page = shallowRef(0)
const hasMore = shallowRef(true)
const loadingOptions = shallowRef(false)
const optionError = shallowRef('')
const busy = computed(() => props.loading || loadingOptions.value)
const organizationOptions = computed(() => model.orgCode && !organizations.value.some(row => row.value === model.orgCode)
    ? [{value: model.orgCode, label: model.orgName ? `${model.orgName}（${model.orgCode}）` : '当前组织'}, ...organizations.value]
    : organizations.value)

watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyProcessSegment(), value)
}, {immediate: true, deep: true})

async function loadOrganizations() {
  if (loadingOptions.value || !hasMore.value) return
  loadingOptions.value = true
  optionError.value = ''
  try {
    const result = await getCommonApiOptions('/basic-data/organization/codeLabelValueOptions', page.value + 1, {}, false)
    organizations.value.push(...result.rows)
    page.value = result.pageNum
    hasMore.value = result.hasMore
  } catch (error) {
    optionError.value = error instanceof Error ? error.message : '加载组织选项失败'
  } finally {
    loadingOptions.value = false
  }
}

watch(() => props.open, open => {
  if (open && page.value === 0) void loadOrganizations()
}, {immediate: true})

function selectOrganization(value: string | number | Array<string | number> | null) {
  model.orgId = null
  model.orgCode = value == null || Array.isArray(value) ? '' : String(value)
  const label = organizationOptions.value.find(option => option.value === model.orgCode)?.label || ''
  const suffix = `（${model.orgCode}）`
  model.orgName = label.endsWith(suffix) ? label.slice(0, -suffix.length) : label
}
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="busy" :title="title" :error-message="errorMessage || optionError" eyebrow="工艺段"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="orgCode"><span>组织编码</span>
        <SystemPagedSelectField :model-value="model.orgCode" :options="organizationOptions" :has-more="hasMore"
                                :loading-more="loadingOptions" :disabled="loading" searchable placeholder="请选择组织"
                                @update:model-value="selectOrganization" @load-more="loadOrganizations"/>
      </label>
      <label class="system-dialog-field" data-column-code="orgName"><span>组织名称</span><input :value="model.orgName" readonly/></label>
      <label class="system-dialog-field" data-column-code="processSegmentCode"><span>工艺段编码</span><input v-model="model.processSegmentCode" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="processSegmentName"><span>工艺段名称</span><input v-model="model.processSegmentName" maxlength="50" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>
