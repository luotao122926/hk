<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {computed, onMounted, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
  listWorkflowDefinitions,
  listWorkflowProcesses,
  showError,
  type WorkflowBusinessDefinition,
  type WorkflowProcessVersion
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import WorkflowDefinitionSelectDialog from '../components/WorkflowDefinitionSelectDialog.vue'
import WorkflowProcessDesignerWorkspace from '../components/process/WorkflowProcessDesignerWorkspace.vue'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../composables/useWorkflowEnumOptions'

const {getLabel: getVersionStatusLabel} = useWorkflowEnumOptions('WorkflowVersionStatus')

interface WorkflowDefinitionQuery extends Record<string, unknown> {
  pageNum: number
  pageSize: number
}

const rows = ref<WorkflowProcessVersion[]>([])
const total = shallowRef(0)
const loading = shallowRef(false)
const selectedBusiness = shallowRef<WorkflowBusinessDefinition | null>(null)
const definitionCatalog = ref<WorkflowBusinessDefinition[]>([])
const createDialogOpen = shallowRef(false)
const startNewDesign = shallowRef(false)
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
  {code: 'versionNo', label: '流程版本'},
  {code: 'versionStatus', label: '版本状态'}
])
const definitionOptions = computed(() => definitionCatalog.value.map(item => ({
  value: item.definitionCode,
  label: `${item.definitionName}（${item.definitionCode}）`
})))

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowProcesses(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程设计加载失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch(values: Record<string, unknown>) {
  Object.keys(query).forEach(key => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  Object.assign(query, values, {pageNum: 1})
  await load()
}

async function handleReset() {
  Object.keys(query).forEach(key => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  query.pageNum = 1
  await load()
}

function openDesigner(row: WorkflowProcessVersion) {
  createDialogOpen.value = false
  startNewDesign.value = false
  selectedVersionNo.value = row.versionNo
  selectedBusiness.value = {
    id: row.definitionId,
    businessType: row.businessType || '',
    definitionCode: row.definitionCode || '',
    definitionName: row.definitionName || '',
    extensionService: row.extensionService || '',
    status: '0',
    version: 0
  }
}

async function openNewDesigner(definitionCode: string | number) {
  const definition = definitionCatalog.value.find(item => item.definitionCode === String(definitionCode))
  if (definition) {
    createDialogOpen.value = false
    startNewDesign.value = true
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
  selectedVersionNo.value = undefined
  await load()
}

onMounted(async () => {
  await Promise.all([load(), loadBusinessTypeOptions()])
})
</script>

<template>
  <main class="workflow-process-page-root">
    <WorkflowProcessDesignerWorkspace v-if="selectedBusiness" :business="selectedBusiness"
                                      :initial-version-no="selectedVersionNo"
                                      :start-new="startNewDesign" @back="closeDesigner"/>

    <section v-else class="workflow-page system-standard-page">
      <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
        <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="loading" :query="query"
                               @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateDialog">新增</SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </div>

      <div v-system-list-loading="loading" class="workflow-panel workflow-standard-results system-standard-results-panel">
        <div class="workflow-table-wrap">
          <table v-if="pageAccess?.loaded" class="workflow-table">
            <thead>
            <tr>
              <th v-for="column in visibleColumns" :key="column.code" :data-column-code="column.code">{{
                  column.label
                }}
              </th>
              <SystemAuditTableColumns mode="header"/>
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
                <td v-else-if="column.code === 'versionStatus'"><span
                    :class="{'workflow-badge--active': row.versionStatus === 'PUBLISHED'}"
                    class="workflow-badge">{{
                    getVersionStatusLabel(row.versionStatus)
                  }}</span></td>
              </template>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td class="workflow-row-actions system-table-operation-cell">
                <SystemButton data-button-name="编辑" variant="ghost" @click="openDesigner(row)">编辑</SystemButton>
              </td>
            </tr>
            </tbody>
          </table>
          <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无流程设计</div>
        </div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="load"/>
      </div>

      <WorkflowDefinitionSelectDialog :open="createDialogOpen" :options="definitionOptions"
                                      title="选择流程定义" @close="createDialogOpen = false"
                                      @confirm="openNewDesigner"/>
    </section>
  </main>
</template>

<style scoped>
.workflow-process-page-root {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex: 1 1 0;
  flex-direction: column;
  overflow: hidden;
}

.workflow-process-page-root > .workflow-page {
  width: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1 1 0;
}
</style>
