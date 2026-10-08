<script setup lang="ts">
import {onMounted, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  listWorkflowBusinessTypes,
  showError,
  type WorkflowBusinessType
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import WorkflowBusinessTypeSelectDialog from '../components/WorkflowBusinessTypeSelectDialog.vue'
import WorkflowFormDesignerWorkspace from '../components/form/WorkflowFormDesignerWorkspace.vue'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

interface WorkflowBusinessTypeQuery extends Record<string, unknown> {
  pageNum: number
  pageSize: number
}

const rows = ref<WorkflowBusinessType[]>([])
const total = ref(0)
const loading = ref(false)
const selectedBusiness = ref<WorkflowBusinessType | null>(null)
const createDialogOpen = shallowRef(false)
const startNewDesign = shallowRef(false)
const query = reactive<WorkflowBusinessTypeQuery>({pageNum: 1, pageSize: 10})
const {
  options: businessTypeOptions,
  loading: businessTypeOptionsLoading,
  load: loadBusinessTypeOptions,
  getLabel: getBusinessTypeLabel
} = useWorkflowBusinessTypeOptions()
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'businessType', label: '业务类型'},
  {code: 'businessName', label: '业务名称'},
  {code: 'formCode', label: '表单编码'},
  {code: 'formName', label: '表单名称'},
  {code: 'currentFormVersionNo', label: '当前版本'},
  {code: 'status', label: '状态'}
])

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowBusinessTypes(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '表单定义加载失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch(values: Record<string, unknown>) {
  Object.keys(query).forEach(key => {
    if (key !== 'pageNum' && key !== 'pageSize') delete query[key]
  })
  Object.assign(query, values, {pageNum: 1})
  await load()
}

async function handleReset() {
  Object.keys(query).forEach(key => {
    if (key !== 'pageNum' && key !== 'pageSize') delete query[key]
  })
  query.pageNum = 1
  await load()
}

function openDesigner(row: WorkflowBusinessType) {
  createDialogOpen.value = false
  startNewDesign.value = false
  selectedBusiness.value = row
}

async function openNewDesigner(businessType: string) {
  try {
    const response = await listWorkflowBusinessTypes({businessType, pageNum: 1, pageSize: 1})
    const business = response.rows?.find(item => item.businessType === businessType && item.status === '0')
    if (!business) {
      await showError('请先在流程定义中新增并启用该业务类型')
      return
    }
    createDialogOpen.value = false
    startNewDesign.value = true
    selectedBusiness.value = business
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '业务类型定义加载失败')
  }
}

async function closeDesigner() {
  selectedBusiness.value = null
  await load()
}

onMounted(async () => {
  await Promise.all([load(), loadBusinessTypeOptions()])
})
</script>

<template>
  <main class="workflow-form-page-root">
    <WorkflowFormDesignerWorkspace
        v-if="selectedBusiness"
        :business-name="selectedBusiness.businessName"
        :business-type="selectedBusiness.businessType"
        :extension-service="selectedBusiness.extensionService"
        :start-new="startNewDesign"
        @back="closeDesigner"
    />

    <section v-else class="workflow-page system-standard-page">
      <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
        <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="loading" :query="query"
                               @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="createDialogOpen = true">新增</SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </div>

      <div class="workflow-panel workflow-standard-results system-standard-results-panel">
        <div class="workflow-table-wrap">
          <table v-if="pageAccess?.loaded" class="workflow-table">
            <thead>
            <tr>
              <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{ column.label }}</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.id">
              <template v-for="column in visibleColumns" :key="column.code">
                <td v-if="column.code === 'businessType'">{{ getBusinessTypeLabel(row.businessType) }}</td>
                <td v-else-if="column.code === 'businessName'">{{ row.businessName }}</td>
                <td v-else-if="column.code === 'formCode'">{{ row.formCode }}</td>
                <td v-else-if="column.code === 'formName'">{{ row.formName }}</td>
                <td v-else-if="column.code === 'currentFormVersionNo'">{{ row.currentFormVersionNo ? `v${row.currentFormVersionNo}` : '未设计' }}</td>
                <td v-else-if="column.code === 'status'"><span class="workflow-badge" :class="{'workflow-badge--active': row.status === '0'}">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
              </template>
              <td class="workflow-row-actions">
                <SystemButton data-button-name="编辑" variant="ghost" @click="openDesigner(row)">编辑</SystemButton>
              </td>
            </tr>
            </tbody>
          </table>
          <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无表单定义</div>
        </div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load"/>
      </div>

      <WorkflowBusinessTypeSelectDialog :loading="businessTypeOptionsLoading" :open="createDialogOpen"
                                        :options="businessTypeOptions" title="选择表单业务类型"
                                        @close="createDialogOpen = false" @confirm="openNewDesigner"/>
    </section>
  </main>
</template>

<style scoped>
.workflow-form-page-root {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex: 1 1 0;
  flex-direction: column;
  overflow: hidden;
}

.workflow-form-page-root > .workflow-page {
  width: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1 1 0;
}
</style>
