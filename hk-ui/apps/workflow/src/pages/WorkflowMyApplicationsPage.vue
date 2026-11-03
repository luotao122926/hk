<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref, shallowRef} from 'vue'
import {formatDisplayTime, listMyWorkflowApplications, showError, type WorkflowApplicationListItem} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import {useWorkflowTableColumns} from '../composables/useWorkflowTableColumns'
import {useWorkflowEnumOptions} from '../composables/useWorkflowEnumOptions'
import {useWorkflowBusinessTypeOptions} from '../composables/useWorkflowBusinessTypeOptions'

const {options: statusOptions, getLabel: getStatusLabel} = useWorkflowEnumOptions('WorkflowApplicationStatusEnum')
const {getLabel: getBusinessTypeLabel} = useWorkflowBusinessTypeOptions()

const rows = ref<WorkflowApplicationListItem[]>([])
const status = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = shallowRef(false)
const {visibleColumns, pageAccess} = useWorkflowTableColumns([
  {code: 'title', label: '标题'}, {code: 'businessType', label: '业务类型'},
  {code: 'status', label: '状态'}, {code: 'submittedAt', label: '提交时间'},
  {code: 'finishedAt', label: '完成时间'}
])

async function load() {
  loading.value = true
  try {
    const response = await listMyWorkflowApplications({
      status: status.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    loading.value = false
    await showError(cause instanceof Error ? cause.message : '申请加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <section class="workflow-page system-standard-page">
    <header class="workflow-page-header">
      <div><h1>我的申请</h1>
        <p>查看由当前账号发起的流程与发布版本。</p></div>
    </header>
    <div class="workflow-toolbar workflow-standard-filter system-standard-filter-panel">
      <label class="workflow-filter-field"><span>申请状态</span>
        <SystemSelectField v-model="status" :options="statusOptions" placeholder="全部状态"
                           @change="pageNum = 1; load()"/>
      </label>
      <div class="workflow-standard-actions">
        <SystemButton variant="query" @click="pageNum = 1; load()">查询</SystemButton>
        <SystemButton variant="ghost" @click="status = ''; pageNum = 1; load()">重置</SystemButton>
      </div>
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
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.applicationId">
            <template v-for="column in visibleColumns" :key="column.code">
              <td v-if="column.code === 'title'"><strong>{{ row.title }}</strong></td>
              <td v-else-if="column.code === 'businessType'">{{ getBusinessTypeLabel(row.businessType) }}</td>
              <td v-else-if="column.code === 'status'"><span class="workflow-badge">{{
                  getStatusLabel(row.status)
                }}</span></td>
              <td v-else-if="column.code === 'submittedAt'">{{ formatDisplayTime(row.submittedAt) || '-' }}</td>
              <td v-else-if="column.code === 'finishedAt'">{{ formatDisplayTime(row.finishedAt) || '-' }}</td>
            </template>
            <td class="workflow-table-actions">
              <SystemButton variant="ghost" @click="$router.push(`/workflow/applications/${row.applicationId}`)">查看
              </SystemButton>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="rows.length === 0" class="workflow-empty">暂无申请记录</div>
      </div>
      <SystemPagination v-model:page-num="pageNum" v-model:page-size="pageSize" :total="total" @change="load"/>
    </div>
  </section>
</template>
