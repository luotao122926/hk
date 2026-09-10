<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemDataSourceConfigFormDialog from '../components/SystemDataSourceConfigFormDialog.vue'
import {useSystemDataSourceConfigs} from '../composables/useSystemDataSourceConfigs'

const service = getService('system')
const {
  loading,
  saving,
  listErrorMessage,
  formErrorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  fetchDataSourceConfigs,
  openCreateForm,
  openEditForm,
  submitForm,
  removeDataSourceConfig,
  closeForm,
  resetFilters
} = useSystemDataSourceConfigs()

async function handleSearch() {
  query.pageNum = 1
  await fetchDataSourceConfigs()
}

async function handleReset() {
  resetFilters()
  await fetchDataSourceConfigs()
}

async function handleDelete(id: string | number) {
  if (!await showNotice(`确认删除数据源配置 ${id} 吗？`)) {
    return
  }
  try {
    await removeDataSourceConfig(id)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchDataSourceConfigs)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 数据源配置`"
      description="维护租户业务数据库连接、连接池参数与启停状态。密码字段仅支持写入，不在列表和编辑回显中展示。"
  >
    <div class="data-source-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="dataSourceConfig"
                embedded
                filename="数据源配置.xlsx"
                service-name="system"
                @imported="fetchDataSourceConfigs"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="data-source-summary">
          <div>
            <p class="hk-eyebrow">数据源总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="listErrorMessage" class="data-source-error">{{ listErrorMessage }}</p>
        <div v-if="hasRows" class="data-source-table-wrap system-table-layout-wrap">
          <table class="data-source-table system-table--managed">
            <thead>
            <tr>
              <th>配置ID</th>
              <th>数据源键</th>
              <th>JDBC连接地址</th>
              <th>用户名</th>
              <th>驱动类名</th>
              <th>最小空闲连接</th>
              <th>最大活动连接</th>
              <th>最大等待时间</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.id }}</td>
              <td>{{ row.dataSourceKey }}</td>
              <td>{{ row.url }}</td>
              <td>{{ row.username }}</td>
              <td>{{ row.driverClassName }}</td>
              <td>{{ row.minIdle ?? '-' }}</td>
              <td>{{ row.maxActive ?? '-' }}</td>
              <td>{{ row.maxWait ?? '-' }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="data-source-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="data-source-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.id || '')">删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="data-source-empty">暂无数据源配置</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchDataSourceConfigs"/>
      </section>
    </div>
    <SystemDataSourceConfigFormDialog :error-message="formErrorMessage" :loading="saving" :model-value="formModel"
                                      :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </AppShell>
</template>

<style scoped>
.data-source-page {
  display: grid;
  gap: 12px;
}

.data-source-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.data-source-field {
  display: grid;
  gap: 6px;
}

.data-source-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.data-source-field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 10px;
  padding: 10px 12px;
  background: #ffffff;
  font-size: 13px;
}

.data-source-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.data-source-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.data-source-error {
  margin: 0 0 16px;
  border-radius: 10px;
  padding: 10px 12px;
  background: #fef2f2;
  color: #b91c1c;
}

.data-source-table-wrap {
  overflow: visible;
}

.data-source-table {
  width: 100%;
  border-collapse: collapse;
}

.data-source-table th, .data-source-table td {
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  padding: 12px 10px;
  font-size: 13px;
  text-align: left;
}

.data-source-table th {
  color: #475569;
  font-weight: 700;
}

.data-source-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700;
}

.data-source-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.data-source-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.data-source-row-actions {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
}

.data-source-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

