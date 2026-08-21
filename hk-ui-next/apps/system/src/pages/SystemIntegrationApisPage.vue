<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemIntegrationApiFormDialog from '../components/SystemIntegrationApiFormDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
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
    <div class="integration-page">
      <section class="hk-panel">
        <div class="integration-toolbar">
          <label class="integration-field">
            <span>系统编码</span>
            <input v-model="query.channelCode" placeholder="请输入系统编码" type="text" @keyup.enter="handleSearch">
          </label>
          <label class="integration-field">
            <span>接口编码</span>
            <input v-model="query.apiCode" placeholder="请输入接口编码" type="text" @keyup.enter="handleSearch">
          </label>
          <label class="integration-field">
            <span>接口方向</span>
            <SystemSelectField v-model="query.direction"
                               :options="[{value:'',label:'全部'},{value:'INBOUND',label:'第三方访问当前服务'},{value:'OUTBOUND',label:'当前服务访问第三方'}]"
                               placeholder="请选择"/>
          </label>
          <label class="integration-field">
            <span>操作类型</span>
            <SystemSelectField v-model="query.operationType"
                               :options="[{value:'',label:'全部'},{value:'PULL',label:'拉取'},{value:'PUSH',label:'推送'}]"
                               placeholder="请选择"/>
          </label>
          <div class="integration-actions">
            <button :disabled="loading" class="integration-btn" data-button-name="查询" type="button"
                    @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </button>
            <button class="integration-btn integration-btn--create" data-button-name="新增" type="button"
                    @click="openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button class="integration-btn integration-btn--plain" data-button-name="重置" type="button"
                      @click="handleReset">重置
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel integration-results">
        <div class="integration-summary">
          <span>接口总数</span>
          <strong>{{ total }}</strong>
        </div>
        <p v-if="errorMessage" class="integration-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="integration-table-wrap">
          <table class="integration-table">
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
                  <button class="integration-link" data-button-name="编辑" type="button"
                          @click="openEditForm(row.id || '')">编辑
                  </button>
                  <button
                      class="integration-link integration-link--danger"
                      data-button-name="删除"
                      type="button"
                      @click="handleDelete(row.id || '', row.apiName || row.apiCode)"
                  >删除
                  </button>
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
  gap: 20px;
}

.integration-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.integration-field {
  display: grid;
  gap: 7px;
}

.integration-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.integration-field input, .integration-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  background: #fff;
  color: #0f172a;
}

.integration-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto;
}

.integration-btn {
  border: 0;
  background: #0f766e;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.integration-btn--create {
  background: #2563eb;
}

.integration-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.integration-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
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
  gap: 8px;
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
  gap: 8px;
  flex-wrap: nowrap;
}

.integration-link {
  border: 0;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
}

.integration-link--danger {
  color: #dc2626;
}

.integration-empty {
  padding: 48px 0;
  color: #64748b;
  text-align: center;
}
</style>
