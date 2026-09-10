<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemConfigFormDialog from '../components/SystemConfigFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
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

onMounted(fetchConfigs)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 参数配置`"
      description="参数配置已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、新增编辑删除、缓存刷新与表格导出。"
  >
    <div class="config-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="config"
                embedded
                filename="参数配置.xlsx"
                service-name="system"
                @imported="fetchConfigs"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
            <SystemButton :disabled="refreshing" data-button-name="刷新缓存" variant="query"
                          @click="handleRefreshCache">
              {{ refreshing ? '刷新中...' : '刷新缓存' }}
            </SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="config-summary">
          <div>
            <p class="hk-eyebrow">参数总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="config-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="config-table-wrap system-table-layout-wrap">
          <table class="config-table system-table--managed">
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.configId || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.configId || '')">
                    删除
                  </SystemButton>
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
  gap: 12px;
}

.config-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.config-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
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
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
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
  padding: 5px 9px;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.config-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

