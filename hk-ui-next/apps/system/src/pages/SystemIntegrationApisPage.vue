<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemIntegrationApiFormDialog from '../components/SystemIntegrationApiFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemIntegrationApis} from '../composables/useSystemIntegrationApis'

const service = getService('system')
const {
  loading,
  saving,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  fetchApis,
  openCreateForm,
  openEditForm,
  submitForm,
  removeApi,
  closeForm,
  resetFilters
} = useSystemIntegrationApis()

async function handleSearch() {
  query.pageNum = 1
  await fetchApis()
}

async function handleReset() {
  resetFilters()
  await fetchApis()
}

async function handleDelete(id: string | number, name: string) {
  if (!await showNotice(`确认删除系统接口“${name}”吗？`)) return
  try {
    await removeApi(id)
  } catch (error) {
    console.error(error)
  }
}

function directionLabel(direction: string) {
  return direction === 'INBOUND' ? '第三方访问当前服务' : '当前服务访问第三方'
}

function operationLabel(operationType: string) {
  return operationType === 'PUSH' ? '推送' : '拉取'
}

onMounted(fetchApis)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 系统接口`"
            description="">
    <div class="integration-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="integrationApi"
                embedded
                filename="系统接口.xlsx"
                service-name="system"
                @imported="fetchApis"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel integration-results system-standard-results-panel">
        <div class="integration-summary">
          <span>接口总数</span>
          <strong>{{ total }}</strong>
        </div>
        <p v-if="errorMessage" class="integration-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="integration-table-wrap system-table-layout-wrap">
          <table class="integration-table system-table--managed">
            <thead>
            <tr>
              <th>配置编号</th>
              <th>系统编码</th>
              <th>系统名称</th>
              <th>接口编码</th>
              <th>接口名称</th>
              <th>方向</th>
              <th>类型</th>
              <th>方式</th>
              <th>基础地址</th>
              <th>请求路径</th>
              <th>分批</th>
              <th>批次参数位置</th>
              <th>批次序号参数</th>
              <th>批次数量参数</th>
              <th>起始批次</th>
              <th>单批数量</th>
              <th>最大批次数</th>
              <th>连接超时</th>
              <th>读取超时</th>
              <th>执行顺序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.id ?? '-' }}</td>
              <td>{{ row.channelCode || '-' }}</td>
              <td>{{ row.channelName || '-' }}</td>
              <td>{{ row.apiCode || '-' }}</td>
              <td>{{ row.apiName || '-' }}</td>
              <td>{{ directionLabel(row.direction) }}</td>
              <td>{{ operationLabel(row.operationType) }}</td>
              <td>{{ row.requestMethod || '-' }}</td>
              <td>{{ row.baseUrl || '-' }}</td>
              <td>{{ row.requestPath || '-' }}</td>
              <td>{{ row.batchEnabled ? '是' : '否' }}</td>
              <td>{{ row.batchParamPosition || '-' }}</td>
              <td>{{ row.batchNoParam || '-' }}</td>
              <td>{{ row.batchSizeParam || '-' }}</td>
              <td>{{ row.batchStartNo ?? '-' }}</td>
              <td>{{ row.batchSize ?? '-' }}</td>
              <td>{{ row.maxBatchCount ?? '-' }}</td>
              <td>{{ row.connectTimeout ?? '-' }}</td>
              <td>{{ row.readTimeout ?? '-' }}</td>
              <td>{{ row.sortOrder ?? '-' }}</td>
              <td>
                <span :class="row.enabled ? 'is-active' : 'is-inactive'" class="integration-status">
                  {{ row.enabled ? '启用' : '停用' }}
                </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="integration-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                  </SystemButton>
                  <SystemButton
                      data-button-name="删除"
                      variant="danger"
                      @click="handleDelete(row.id || '', row.apiName || row.apiCode)"
                  >删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="integration-empty">暂无系统接口数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchApis"
        />
      </section>
    </div>

    <SystemIntegrationApiFormDialog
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
.integration-page {
  height: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.integration-results {
  flex: 1 1 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.integration-summary {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.integration-summary strong {
  color: #0f172a;
  font-size: 22px;
}

.integration-error {
  margin: 0 0 14px;
  padding: 11px 13px;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
}

.integration-table-wrap {
  width: 100%;
  min-height: 0;
}

.integration-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.integration-table th, .integration-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.integration-table th {
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.integration-status {
  display: inline-flex;
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
}

.integration-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.integration-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.integration-row-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
}

.integration-empty {
  padding: 48px 0;
  color: #64748b;
  text-align: center;
}
</style>

