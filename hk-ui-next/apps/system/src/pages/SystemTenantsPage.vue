<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemTenantFormDialog from '../components/SystemTenantFormDialog.vue'
import {useSystemTenants} from '../composables/useSystemTenants'

const service = getService('system')
const {
  loading,
  saving,
  optionsLoading,
  errorMessage,
  formErrorMessage,
  rows,
  dataSourceOptions,
  total,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  fetchTenants,
  openCreateForm,
  openEditForm,
  submitForm,
  removeTenant,
  closeForm,
  resetFilters
} = useSystemTenants()

async function handleSearch() {
  query.pageNum = 1
  await fetchTenants()
}

async function handleReset() {
  resetFilters()
  await fetchTenants()
}

async function handleDelete(tenantId: string | number) {
  if (!await showNotice(`确认删除租户 ${tenantId} 吗？`)) {
    return
  }
  try {
    await removeTenant(tenantId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchTenants)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 租户管理`"
            description="维护租户编码、名称、业务数据源键与启停状态。">
    <div class="tenant-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="tenant"
                embedded
                filename="租户数据.xlsx"
                service-name="system"
                @imported="fetchTenants"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="tenant-summary">
          <div>
            <p class="hk-eyebrow">租户总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="tenant-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="tenant-table-wrap system-table-layout-wrap">
          <table class="tenant-table system-table--managed">
            <thead>
            <tr>
              <th>租户ID</th>
              <th>租户编码</th>
              <th>租户名称</th>
              <th>数据源键</th>
              <th>显示顺序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.tenantId">
              <td>{{ row.tenantId }}</td>
              <td>{{ row.tenantCode }}</td>
              <td>{{ row.tenantName }}</td>
              <td>{{ row.dataSourceKey }}</td>
              <td>{{ row.orderNum ?? '-' }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="tenant-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="tenant-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.tenantId || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.tenantId || '')">
                    删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="tenant-empty">暂无租户数据</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchTenants"/>
      </section>
    </div>
    <SystemTenantFormDialog :data-source-options="dataSourceOptions" :error-message="formErrorMessage" :loading="saving"
                            :model-value="formModel" :open="formOpen" :options-loading="optionsLoading"
                            :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </AppShell>
</template>

<style scoped>
.tenant-page {
  display: grid;
  gap: 12px;
}

.tenant-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.tenant-error {
  margin: 0 0 16px;
  border-radius: 10px;
  padding: 10px 12px;
  background: #fef2f2;
  color: #b91c1c;
}

.tenant-table-wrap {
  overflow: visible;
}

.tenant-table {
  width: 100%;
  border-collapse: collapse;
}

.tenant-table th, .tenant-table td {
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  padding: 12px 10px;
  font-size: 13px;
  text-align: left;
}

.tenant-table th {
  color: #475569;
  font-weight: 700;
}

.tenant-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700;
}

.tenant-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.tenant-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.tenant-row-actions {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
}

.tenant-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>
