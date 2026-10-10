<script setup lang="ts">
import {computed, onMounted, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  formatDisplayTime,
  listWorkflowDefinitions,
  listWorkflowForms,
  showError,
  type WorkflowBusinessDefinition,
  type WorkflowFormVersion
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import WorkflowDefinitionSelectDialog from '../components/WorkflowDefinitionSelectDialog.vue'
import WorkflowFormDesignerWorkspace from '../components/form/WorkflowFormDesignerWorkspace.vue'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../composables/useWorkflowEnumOptions'

const {getLabel: getVersionStatusLabel} = useWorkflowEnumOptions('WorkflowVersionStatus')

interface WorkflowDefinitionQuery extends Record<string, unknown> {
  pageNum: number
  pageSize: number
}

const rows = ref<WorkflowFormVersion[]>([])
const total = ref(0)
const loading = ref(false)
const selectedBusiness = ref<WorkflowBusinessDefinition | null>(null)
const definitionCatalog = ref<WorkflowBusinessDefinition[]>([])
const createDialogOpen = shallowRef(false)
const startNewDesign = shallowRef(false)
const selectedVersionId = shallowRef<WorkflowFormVersion['id']>()
const selectedVersionNo = shallowRef<number>()
const query = reactive<WorkflowDefinitionQuery>({pageNum: 1, pageSize: 10})
const {
  load: loadBusinessTypeOptions,
  getLabel: getBusinessTypeLabel
} = useWorkflowBusinessTypeOptions()
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'businessType', label: '业务类型'},
  {code: 'definitionCode', label: '定义编码'},
  {code: 'definitionName', label: '定义名称'},
  {code: 'versionNo', label: '表单版本'},
  {code: 'versionStatus', label: '版本状态'},
  {code: 'createTime', label: '创建时间'}
])
const definitionOptions = computed(() => definitionCatalog.value.map(item => ({
  value: item.definitionCode,
  label: `${item.definitionName}（${item.definitionCode}）`
})))

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowForms(query)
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

function openDesigner(row: WorkflowFormVersion) {
  createDialogOpen.value = false
  startNewDesign.value = false
  selectedVersionId.value = row.id
  selectedVersionNo.value = row.versionNo
  selectedBusiness.value = {
    id: row.definitionId,
    businessType: row.businessType || '',
    definitionCode: row.definitionCode || '',
    definitionName: row.definitionName || '',
    extensionService: row.extensionService || '',
    titleField: '',
    status: '0',
    version: 0
  }
}

async function openNewDesigner(selectedDefinitionCode: string | number) {
  const definitionCode = String(selectedDefinitionCode)
  const definition = definitionCatalog.value.find(item => item.definitionCode === definitionCode)
  if (definition) {
    createDialogOpen.value = false
    startNewDesign.value = true
    selectedVersionId.value = undefined
    selectedVersionNo.value = undefined
    selectedBusiness.value = definition
  }
}

async function openCreateDialog() {
  try {
    const response = await listWorkflowDefinitions({status: '0', pageNum: 1, pageSize: 200})
    definitionCatalog.value = response.rows || []
    createDialogOpen.value = true
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程定义加载失败')
  }
}

async function closeDesigner() {
  selectedBusiness.value = null
  selectedVersionId.value = undefined
  selectedVersionNo.value = undefined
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
        :definition-id="selectedBusiness.id"
        :definition-code="selectedBusiness.definitionCode"
        :definition-name="selectedBusiness.definitionName"
        :business-type="selectedBusiness.businessType"
        :extension-service="selectedBusiness.extensionService"
        :start-new="startNewDesign"
        :initial-version-id="selectedVersionId"
        :initial-version-no="selectedVersionNo"
        @back="closeDesigner"
    />

    <section v-else class="workflow-page system-standard-page">
      <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
        <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="loading" :query="query"
                               @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateDialog">新增</SystemButton>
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
            <tr v-for="row in rows" :key="`${row.definitionCode || row.definitionId}-${row.versionNo}`">
              <template v-for="column in visibleColumns" :key="column.code">
                <td v-if="column.code === 'businessType'">{{ getBusinessTypeLabel(row.businessType) }}</td>
                <td v-else-if="column.code === 'definitionCode'">{{ row.definitionCode }}</td>
                <td v-else-if="column.code === 'definitionName'">{{ row.definitionName }}</td>
                <td v-else-if="column.code === 'versionNo'">v{{ row.versionNo }}</td>
                <td v-else-if="column.code === 'versionStatus'"><span class="workflow-badge" :class="{'workflow-badge--active': row.versionStatus === 'PUBLISHED'}">{{ getVersionStatusLabel(row.versionStatus) }}</span></td>
                <td v-else-if="column.code === 'createTime'">{{ formatDisplayTime(row.createTime) }}</td>
              </template>
              <td class="workflow-row-actions">
                <SystemButton data-button-name="编辑" variant="ghost" @click="openDesigner(row)">编辑</SystemButton>
              </td>
            </tr>
            </tbody>
          </table>
          <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无表单设计</div>
        </div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load"/>
      </div>

      <WorkflowDefinitionSelectDialog :open="createDialogOpen" :options="definitionOptions"
                                      title="选择流程定义" @close="createDialogOpen = false"
                                      @confirm="openNewDesigner"/>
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
