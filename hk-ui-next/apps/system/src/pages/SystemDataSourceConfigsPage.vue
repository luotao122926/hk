<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemSelectField from '../components/SystemSelectField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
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

const statusOptions = [
  {value: '', label: '全部'},
  {value: '0', label: '启用'},
  {value: '1', label: '停用'}
]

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
    <div class="data-source-page">
      <section class="hk-panel">
        <div class="data-source-toolbar">
          <label class="data-source-field">
            <span>数据源键</span>
            <input v-model="query.dataSourceKey" placeholder="请输入数据源键" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="data-source-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status" :options="statusOptions" placeholder="请选择状态"/>
          </label>
          <div class="data-source-actions">
            <button :disabled="loading" class="data-source-btn" data-button-name="查询" type="button"
                    @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </button>
            <button class="data-source-btn data-source-btn--create" data-button-name="新增" type="button"
                    @click="openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button class="data-source-btn data-source-btn--plain" data-button-name="重置" type="button"
                      @click="handleReset">重置
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="data-source-summary">
          <div>
            <p class="hk-eyebrow">数据源总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="listErrorMessage" class="data-source-error">{{ listErrorMessage }}</p>
        <div v-if="hasRows" class="data-source-table-wrap">
          <table class="data-source-table">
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
                  <button class="data-source-link" data-button-name="编辑" type="button"
                          @click="openEditForm(row.id || '')">编辑
                  </button>
                  <button class="data-source-link data-source-link--danger" data-button-name="删除" type="button"
                          @click="handleDelete(row.id || '')">删除
                  </button>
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
  gap: 20px;
}

.data-source-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.data-source-field {
  display: grid;
  gap: 8px;
}

.data-source-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.data-source-field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  background: #ffffff;
  font-size: 14px;
}

.data-source-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.data-source-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  border: none;
  border-radius: 14px;
  padding: 0 16px;
  background: #16a34a;
  color: #ffffff;
  cursor: pointer;
  font-weight: 700;
}

.data-source-btn--create {
  background: #2563eb;
}

.data-source-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.data-source-btn:disabled {
  cursor: not-allowed;
  opacity: 0.65;
}

.data-source-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.data-source-error {
  margin: 0 0 16px;
  border-radius: 14px;
  padding: 12px 14px;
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
  padding: 14px 12px;
  font-size: 14px;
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
  padding: 6px 10px;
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
  gap: 8px;
  flex-wrap: nowrap;
}

.data-source-link {
  border: none;
  padding: 0;
  background: transparent;
  color: #0f766e;
  cursor: pointer;
  font-weight: 700;
}

.data-source-link--danger {
  color: #dc2626;
}

.data-source-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
