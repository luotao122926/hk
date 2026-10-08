<script setup lang="ts">
import {computed, onMounted, ref, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {
  listWorkflowBusinessTypes,
  listWorkflowFormVersions,
  showError,
  showNotice,
  type WorkflowBusinessType,
  type WorkflowFormLayoutSection,
  type WorkflowFormSchema
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import WorkflowDynamicForm from '../components/form/WorkflowDynamicForm.vue'
import {parseWorkflowFormLayout} from '../utils/workflow-form-layout'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

const route = useRoute()
const router = useRouter()
const rows = ref<WorkflowBusinessType[]>([])
const formSchema = ref<WorkflowFormSchema>()
const fillLayout = ref<WorkflowFormLayoutSection>({columns: 2, items: []})
const formData = ref<Record<string, unknown>>({})
const displayData = ref<Record<string, unknown>>({})
const loading = ref(false)
const loadingForm = ref(false)
const selectedType = computed(() => String(route.query.businessType || ''))
const selectedBusiness = computed(() => rows.value.find(item => item.businessType === selectedType.value))
const selectedVersion = ref<number>()
const availableRows = computed(() => rows.value.filter(item => item.status === '0' && item.currentFormVersionId && item.currentProcessVersionId))
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'businessType', label: '业务类型'},
  {code: 'businessName', label: '流程名称'},
  {code: 'currentFormVersionNo', label: '表单版本'},
  {code: 'currentProcessVersionNo', label: '流程版本'},
  {code: 'extensionService', label: '扩展服务'},
  {code: 'status', label: '状态'}
])

async function loadRows() {
  loading.value = true
  try {
    const response = await listWorkflowBusinessTypes({status: '0', pageNum: 1, pageSize: 200})
    rows.value = response.rows || []
    await loadForm()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程加载失败')
  } finally {
    loading.value = false
  }
}

async function loadForm() {
  formSchema.value = undefined
  fillLayout.value = {columns: 2, items: []}
  formData.value = {}
  displayData.value = {}
  if (!selectedType.value) return
  loadingForm.value = true
  try {
    const response = await listWorkflowFormVersions(selectedType.value)
    const version = response.data?.find(item => item.id === selectedBusiness.value?.currentFormVersionId)
      || response.data?.find(item => item.versionStatus === 'PUBLISHED')
    if (!version) {
      await showError('当前流程没有可用的已发布表单')
      return
    }
    selectedVersion.value = version.id
    formSchema.value = JSON.parse(version.formSchemaJson) as WorkflowFormSchema
    fillLayout.value = parseWorkflowFormLayout(version.layoutJson, formSchema.value.fields).fill
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程表单加载失败')
  } finally {
    loadingForm.value = false
  }
}

function open(row: WorkflowBusinessType) {
  void router.push({path: route.path, query: {businessType: row.businessType}})
}

function closeForm() {
  void router.push({path: route.path})
}

async function submit() {
  if (!formSchema.value || !selectedBusiness.value) return
  const required = formSchema.value.fields.filter(field => field.required && !formData.value[field.key])
  if (required.length) {
    await showError(`请填写：${required.map(field => field.label).join('、')}`)
    return
  }
  await showNotice('表单已完成填写，请由业务服务提交工作流申请', {title: '填写完成'})
}

onMounted(loadRows)
watch(selectedType, loadForm)
</script>

<template>
  <section class="workflow-page workflow-special-page workflow-start-page">
    <header class="workflow-page-header workflow-page-header--flat">
      <div><h1>{{ selectedBusiness ? selectedBusiness.businessName : '发起流程' }}</h1><p>{{ selectedBusiness ? '填写流程申请信息' : '选择一个已发布流程开始申请' }}</p></div>
      <SystemButton v-if="selectedBusiness" variant="ghost" @click="closeForm">返回流程列表</SystemButton>
    </header>
    <div v-if="!selectedBusiness" class="workflow-panel workflow-start-catalog system-standard-results-panel">
      <div class="workflow-table-wrap">
        <table v-if="pageAccess?.loaded" class="workflow-table"><thead><tr>
          <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{ column.label }}</th>
          <th class="system-table-operation-column">操作</th>
        </tr></thead>
          <tbody><tr v-for="row in availableRows" :key="row.id">
            <template v-for="column in visibleColumns" :key="column.code">
              <td v-if="column.code === 'businessType'"><strong>{{ row.businessType }}</strong></td>
              <td v-else-if="column.code === 'businessName'">{{ row.businessName }}</td>
              <td v-else-if="column.code === 'currentFormVersionNo'">v{{ row.currentFormVersionNo }}</td>
              <td v-else-if="column.code === 'currentProcessVersionNo'">v{{ row.currentProcessVersionNo }}</td>
              <td v-else-if="column.code === 'extensionService'">{{ row.extensionService || '-' }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge workflow-badge--active">启用</span></td>
            </template>
            <td class="workflow-table-actions"><SystemButton variant="primary" @click="open(row)">发起</SystemButton></td>
          </tr></tbody>
        </table>
        <div v-if="!loading && availableRows.length === 0" class="workflow-empty">暂无可发起流程</div>
      </div>
    </div>
    <div v-else class="workflow-panel workflow-start-form system-standard-results-panel">
      <div v-if="loadingForm" class="workflow-empty">加载表单中...</div>
      <template v-else-if="formSchema">
        <div class="workflow-panel__header"><h2>填写申请</h2><SystemSelectField :model-value="selectedVersion || null" :options="[{value: selectedVersion || '', label: `表单 v${selectedBusiness.currentFormVersionNo || ''}`} ]" :clearable="false" disabled/></div>
        <WorkflowDynamicForm v-model="formData" v-model:display-data="displayData" :schema="formSchema"
                             :columns="fillLayout.columns" :layout-items="fillLayout.items"
                             :enum-service-prefix="`/${selectedBusiness.extensionService || 'system'}`"/>
        <div class="workflow-standard-actions workflow-start-actions"><SystemButton variant="ghost" @click="closeForm">取消</SystemButton><SystemButton variant="primary" @click="submit">完成填写</SystemButton></div>
      </template>
    </div>
  </section>
</template>

<style scoped>
.workflow-start-catalog,
.workflow-start-form { min-height: 0; }
.workflow-start-form { padding: 14px; overflow: auto; }
.workflow-start-form > .workflow-panel__header { margin: -14px -14px 14px; }
.workflow-start-form :deep(.workflow-dynamic-form) { padding: 2px; }
.workflow-start-actions { justify-content: flex-end; margin-top: 16px; padding-top: 14px; border-top: 1px solid rgba(148,163,184,.18); }
</style>
