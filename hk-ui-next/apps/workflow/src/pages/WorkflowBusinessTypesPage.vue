<script setup lang="ts">
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, reactive, ref} from 'vue'
import {
  bindWorkflowBusinessTypeVersions,
  changeWorkflowBusinessTypeStatus,
  createWorkflowBusinessType,
  getCommonEnumOptions,
  listWorkflowFormVersions,
  listWorkflowBusinessTypes,
  listWorkflowProcessVersions,
  updateWorkflowBusinessType,
  showError,
  type LabelValue,
  type WorkflowBusinessType
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'

const rows = ref<WorkflowBusinessType[]>([])
const total = ref(0)
const loading = ref(false)
const extensionServiceOptions = ref<LabelValue<string>[]>([])
const {
  options: businessTypeOptions,
  load: loadBusinessTypeOptions,
  getLabel: getBusinessTypeLabel
} = useWorkflowBusinessTypeOptions()
const formVersionOptions = ref<LabelValue<number>[]>([])
const processVersionOptions = ref<LabelValue<number>[]>([])
const loadingVersions = ref(false)
const dialogOpen = ref(false)
const editing = ref(false)
interface WorkflowBusinessTypeQuery extends Record<string, unknown> {
  pageNum: number
  pageSize: number
}

const query = reactive<WorkflowBusinessTypeQuery>({pageNum: 1, pageSize: 10})
const form = reactive<Partial<WorkflowBusinessType>>({})
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'businessType', label: '业务类型'},
  {code: 'businessName', label: '名称'},
  {code: 'currentFormVersionNo', label: '表单版本'},
  {code: 'currentProcessVersionNo', label: '流程版本'},
  {code: 'extensionService', label: '扩展服务'},
  {code: 'status', label: '状态'}
])

function resetForm(row?: WorkflowBusinessType) {
  Object.keys(form).forEach(key => delete (form as Record<string, unknown>)[key])
  Object.assign(form, row || {businessType: '', businessName: '', formCode: '', formName: '', processCode: '', processName: '', extensionService: '', titleField: ''})
  editing.value = Boolean(row)
  dialogOpen.value = true
  void loadVersionOptions(row?.businessType)
}

async function load() {
  loading.value = true
  try {
    const response = await listWorkflowBusinessTypes(query)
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

async function loadVersionOptions(businessType?: string) {
  formVersionOptions.value = []
  processVersionOptions.value = []
  if (!businessType) return
  loadingVersions.value = true
  try {
    const [forms, processes] = await Promise.all([
      listWorkflowFormVersions(businessType),
      listWorkflowProcessVersions(businessType)
    ])
    formVersionOptions.value = (forms.data || [])
      .filter(version => version.versionStatus === 'PUBLISHED')
      .map(version => ({value: version.id, label: `v${version.versionNo} · 已发布`}))
    processVersionOptions.value = (processes.data || [])
      .filter(version => version.versionStatus === 'PUBLISHED')
      .map(version => ({value: version.id, label: `v${version.versionNo} · 已发布`}))
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '表单和流程版本加载失败')
  } finally {
    loadingVersions.value = false
  }
}

function handleBusinessTypeChange(businessType: string | number | null) {
  if (editing.value || typeof businessType !== 'string') return
  form.businessName = getBusinessTypeLabel(businessType)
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

async function save() {
  try {
    if (editing.value) {
      await updateWorkflowBusinessType(form)
      const refreshed = await listWorkflowBusinessTypes({businessType: form.businessType, pageNum: 1, pageSize: 1})
      const latest = refreshed.rows?.[0]
      if (latest && form.currentFormVersionId && form.currentProcessVersionId) {
        await bindWorkflowBusinessTypeVersions(latest, Number(form.currentFormVersionId), Number(form.currentProcessVersionId))
      }
    } else {
      await createWorkflowBusinessType(form)
    }
    dialogOpen.value = false
    await load()
  } catch (cause) {
    await showError(cause instanceof Error ? cause.message : '流程定义保存失败')
  }
}

async function toggle(row: WorkflowBusinessType) {
  await changeWorkflowBusinessTypeStatus(row, row.status === '0' ? '1' : '0')
  await load()
}

onMounted(async () => {
  await Promise.all([load(), loadExtensionServiceOptions(), loadBusinessTypeOptions()])
})
</script>

<template>
  <section class="workflow-page system-standard-page">
    <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.workflow" :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="resetForm()">新增</SystemButton>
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
              <td v-if="column.code === 'businessType'"><strong>{{ getBusinessTypeLabel(row.businessType) }}</strong><br><small>{{ row.businessType }} · {{ row.formCode }} / {{ row.processCode }}</small></td>
              <td v-else-if="column.code === 'businessName'">{{ row.businessName }}</td>
              <td v-else-if="column.code === 'currentFormVersionNo'">{{ row.currentFormVersionNo ? `v${row.currentFormVersionNo}` : '未发布' }}</td>
              <td v-else-if="column.code === 'currentProcessVersionNo'">{{ row.currentProcessVersionNo ? `v${row.currentProcessVersionNo}` : '未发布' }}</td>
              <td v-else-if="column.code === 'extensionService'">{{ row.extensionService }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge" :class="{'workflow-badge--active': row.status === '0'}">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            </template>
            <td class="workflow-table-actions"><SystemButton data-button-name="编辑" variant="ghost" @click="resetForm(row)">编辑</SystemButton><SystemButton data-button-name="启用|停用" variant="secondary" @click="toggle(row)">{{ row.status === '0' ? '停用' : '启用' }}</SystemButton></td>
          </tr>
          </tbody>
        </table>
        <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无流程定义</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="load" />
    </div>

    <SystemDialog :open="dialogOpen" :title="editing ? '编辑流程定义' : '新增流程定义'" @close="dialogOpen = false" @submit="save">
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>业务类型</span>
          <SystemSelectField v-model="form.businessType" :options="businessTypeOptions"
                             :disabled="editing" placeholder="请选择业务类型"
                             @change="handleBusinessTypeChange"/>
        </label>
        <label class="system-dialog-field">
          <span>业务名称</span>
          <input v-model.trim="form.businessName" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>表单编码</span>
          <input v-model.trim="form.formCode" :disabled="editing" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>表单名称</span>
          <input v-model.trim="form.formName" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>流程编码</span>
          <input v-model.trim="form.processCode" :disabled="editing" class="workflow-input">
        </label>
        <label class="system-dialog-field">
          <span>流程名称</span>
          <input v-model.trim="form.processName" class="workflow-input">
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
        <label v-if="editing" class="system-dialog-field">
          <span>当前表单版本</span>
          <SystemSelectField v-model="form.currentFormVersionId" :disabled="loadingVersions"
                             :options="formVersionOptions" placeholder="请选择已发布表单版本"/>
        </label>
        <label v-if="editing" class="system-dialog-field">
          <span>当前流程版本</span>
          <SystemSelectField v-model="form.currentProcessVersionId" :disabled="loadingVersions"
                             :options="processVersionOptions" placeholder="请选择已发布流程版本"/>
        </label>
      </div>
      <template #footer="{close, submit}"><SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton><SystemButton size="dialog" variant="primary" @click="submit">保存</SystemButton></template>
    </SystemDialog>
  </section>
</template>
