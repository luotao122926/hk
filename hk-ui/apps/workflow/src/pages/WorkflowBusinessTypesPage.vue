<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, reactive, ref} from 'vue'
import {
  changeWorkflowDefinitionStatus,
  createWorkflowDefinition,
  getCommonEnumOptions,
  type LabelValue,
  listWorkflowDefinitions,
  showError,
  updateWorkflowDefinition,
  type WorkflowBusinessDefinition
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import WorkflowDefinitionIconField from '../components/WorkflowDefinitionIconField.vue'
import WorkflowDefinitionIcon from '../components/WorkflowDefinitionIcon.vue'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

const rows = ref<WorkflowBusinessDefinition[]>([])
const total = ref(0)
const loading = ref(false)
const extensionServiceOptions = ref<LabelValue<string>[]>([])
const {
  options: businessTypeOptions,
  load: loadBusinessTypeOptions,
  getLabel: getBusinessTypeLabel
} = useWorkflowBusinessTypeOptions()
const dialogOpen = ref(false)
const editing = ref(false)

interface WorkflowDefinitionQuery extends Record<string, unknown> {
  pageNum: number
  pageSize: number
}

const query = reactive<WorkflowDefinitionQuery>({pageNum: 1, pageSize: 10})
const form = reactive<Partial<WorkflowBusinessDefinition>>({})
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'businessType', label: '业务类型'},
  {code: 'definitionCode', label: '定义编码'},
  {code: 'definitionName', label: '定义名称'},
  {code: 'icon', label: '流程图标'},
  {code: 'extensionService', label: '扩展服务'},
  {code: 'status', label: '状态'}
])

function resetForm(row?: WorkflowBusinessDefinition) {
  Object.keys(form).forEach(key => delete (form as Record<string, unknown>)[key])
  Object.assign(form, row || {
    businessType: '',
    definitionCode: '',
    definitionName: '',
    icon: '',
    extensionService: '',
    titleField: ''
  })
  form.icon = row?.icon || ''
  editing.value = Boolean(row)
  dialogOpen.value = true
}

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowDefinitions(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程定义加载失败')
  } finally {
    loading.value = false
  }
}

async function loadExtensionServiceOptions() {
  try {
    extensionServiceOptions.value = await getCommonEnumOptions(
        'WorkflowExtensionService',
        runtimeEnv.prefixes.workflow
    )
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '扩展服务选项加载失败')
  }
}

function handleBusinessTypeChange(businessType: string | number | null) {
  if (editing.value || typeof businessType !== 'string') {
    return
  }
  if (!form.definitionName) {
    form.definitionName = getBusinessTypeLabel(businessType)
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

async function save() {
  try {
    if (editing.value) {
      await updateWorkflowDefinition(form)
    } else {
      await createWorkflowDefinition(form)
    }
    dialogOpen.value = false
    await load()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程定义保存失败')
  }
}

async function toggle(row: WorkflowBusinessDefinition) {
  await changeWorkflowDefinitionStatus(row, row.status === '0' ? '1' : '0')
  await load()
}

onMounted(async () => {
  await Promise.all([load(), loadExtensionServiceOptions(), loadBusinessTypeOptions()])
})
</script>

<template>
  <section class="workflow-page system-standard-page">
    <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="resetForm()">新增</SystemButton>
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
          <tr v-for="row in rows" :key="row.id">
            <template v-for="column in visibleColumns" :key="column.code">
              <td v-if="column.code === 'businessType'">{{ getBusinessTypeLabel(row.businessType) }}</td>
              <td v-else-if="column.code === 'definitionCode'">{{ row.definitionCode }}</td>
              <td v-else-if="column.code === 'definitionName'">{{ row.definitionName }}</td>
              <td v-else-if="column.code === 'icon'">
                <WorkflowDefinitionIcon :value="row.icon"/>
              </td>
              <td v-else-if="column.code === 'extensionService'">{{ row.extensionService }}</td>
              <td v-else-if="column.code === 'status'"><span :class="{'workflow-badge--active': row.status === '0'}"
                                                             class="workflow-badge">{{
                  row.status === '0' ? '启用' : '停用'
                }}</span></td>
            </template>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="workflow-table-actions">
              <SystemButton data-button-name="编辑" variant="ghost" @click="resetForm(row)">编辑</SystemButton>
              <SystemButton data-button-name="启用|停用" variant="secondary" @click="toggle(row)">
                {{ row.status === '0' ? '停用' : '启用' }}
              </SystemButton>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无流程定义</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="load"/>
    </div>

    <SystemDialog :open="dialogOpen" :title="editing ? '编辑流程定义' : '新增流程定义'" @close="dialogOpen = false"
                  @submit="save">
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>业务类型</span>
          <SystemSelectField v-model="form.businessType" :disabled="editing"
                             :options="businessTypeOptions" placeholder="请选择业务类型"
                             @change="handleBusinessTypeChange"/>
        </label>
        <label class="system-dialog-field">
          <span>定义编码</span>
          <input v-model.trim="form.definitionCode" :disabled="editing" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>定义名称</span>
          <input v-model.trim="form.definitionName" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>扩展服务</span>
          <SystemSelectField v-model="form.extensionService" :options="extensionServiceOptions"
                             placeholder="请选择扩展服务"/>
        </label>
        <label class="system-dialog-field">
          <span>标题字段</span>
          <input v-model.trim="form.titleField" class="workflow-input">
        </label>
        <div class="system-dialog-field" data-column-code="icon"><span>流程图标</span>
          <WorkflowDefinitionIconField v-model="form.icon"/>
        </div>
      </div>
      <template #footer="{close, submit}">
        <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
        <SystemButton size="dialog" variant="primary" @click="submit">保存</SystemButton>
      </template>
    </SystemDialog>
  </section>
</template>
