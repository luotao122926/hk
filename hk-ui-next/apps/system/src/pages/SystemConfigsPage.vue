<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {type ConfigRow, exportCsv, formatDisplayTime, showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDateRangeField from '../components/SystemDateRangeField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemConfigFormDialog from '../components/SystemConfigFormDialog.vue'
import {useSystemConfigs} from '../composables/useSystemConfigs'

const service = getService('system')
const {
  loading,
  saving,
  refreshing,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  fetchConfigs,
  openCreateForm,
  openEditForm,
  submitForm,
  removeConfig,
  refreshCache,
  closeForm,
  resetFilters
} = useSystemConfigs()

async function handleSearch() {
  query.pageNum = 1
  await fetchConfigs()
}

async function handleReset() {
  resetFilters()
  await fetchConfigs()
}

async function handleDelete(configId: string | number) {
  if (!await showNotice(`确认删除参数 ${configId} 吗？`)) {
    return
  }
  try {
    await removeConfig(configId)
  } catch (error) {
    console.error(error)
  }
}

async function handleRefreshCache() {
  try {
    await refreshCache()
  } catch (error) {
    console.error(error)
  }
}

function handleExport() {
  exportCsv<ConfigRow>('system-configs.csv', [
    {label: '参数编号', value: 'configId'},
    {label: '参数名称', value: 'configName'},
    {label: '参数键名', value: 'configKey'},
    {label: '参数键值', value: 'configValue'},
    {label: '系统内置', value: (row) => (row.configType === 'Y' ? '是' : '否')},
    {label: '备注', value: 'remark'},
    {label: '创建时间', value: (row) => formatDisplayTime(row.createTime)}
  ], rows.value)
}

onMounted(fetchConfigs)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 参数配置`"
      description="参数配置已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、新增编辑删除、缓存刷新与表格导出。"
  >
    <div class="config-page">
      <section class="hk-panel">
        <div class="config-toolbar">
          <label class="config-field">
            <span>参数名称</span>
            <input v-model="query.configName" placeholder="请输入参数名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="config-field">
            <span>参数键名</span>
            <input v-model="query.configKey" placeholder="请输入参数键名" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="config-field">
            <span>系统内置</span>
            <SystemSelectField v-model="query.configType"
                               :options="[{value:'',label:'全部'},{value:'Y',label:'是'},{value:'N',label:'否'}]"
                               placeholder="请选择"/>
          </label>
          <SystemDateRangeField v-model:end="query.endTime" v-model:start="query.beginTime"/>
          <div class="config-actions">
            <button :disabled="loading" class="config-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="config-btn config-btn--create" data-button-name="新增" @click="openCreateForm">新增</button>
            <SystemMoreActions>
              <button class="config-btn config-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!rows.length" class="config-btn config-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
              <button :disabled="refreshing" class="config-btn config-btn--soft" data-button-name="刷新缓存"
                      @click="handleRefreshCache">
                {{ refreshing ? '刷新中...' : '刷新缓存' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="config-summary">
          <div>
            <p class="hk-eyebrow">参数总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="config-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="config-table-wrap">
          <table class="config-table">
            <thead>
            <tr>
              <th>参数编号</th>
              <th>参数名称</th>
              <th>参数键名</th>
              <th>参数键值</th>
              <th>系统内置</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.configId">
              <td>{{ row.configId }}</td>
              <td>{{ row.configName }}</td>
              <td>{{ row.configKey }}</td>
              <td class="config-value">{{ row.configValue }}</td>
              <td>
                  <span :class="row.configType === 'Y' ? 'is-active' : 'is-inactive'" class="config-status">
                    {{ row.configType === 'Y' ? '是' : '否' }}
                  </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="config-row-actions">
                  <button class="config-link" data-button-name="编辑" @click="openEditForm(row.configId || '')">编辑
                  </button>
                  <button class="config-link config-link--danger" data-button-name="删除"
                          @click="handleDelete(row.configId || '')">删除
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="config-empty">暂无参数数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchConfigs"
        />
      </section>
    </div>

    <SystemConfigFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.config-page {
  display: grid;
  gap: 20px;
}

.config-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.config-field {
  display: grid;
  gap: 8px;
}

.config-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.config-field input,
.config-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.config-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.config-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
  text-decoration: none;
}

.config-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.config-btn--soft {
  background: #0f766e;
}

.config-btn--create {
  background: #2563eb;
}

.config-btn--warning {
  background: #d97706;
}

.config-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.config-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.config-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.config-table-wrap {
  overflow: visible;
}

.config-table {
  width: 100%;
  border-collapse: collapse;
}

.config-table th,
.config-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.config-table th {
  color: #475569;
  font-weight: 700;
}

.config-value {
  max-width: 300px;
  white-space: pre-wrap;
  word-break: break-word;
}

.config-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.config-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.config-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.config-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.config-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.config-link--danger {
  color: #dc2626;
}

.config-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
