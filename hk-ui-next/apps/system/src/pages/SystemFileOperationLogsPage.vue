<script lang="ts" setup>
import {computed, inject, onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess'
import {useSystemFileOperationLogs} from '../composables/useSystemFileOperationLogs'

const service = getService('system')
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY)
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []))
const {loading, errorMessage, rows, total, query, fetchLogs, resetFilters} = useSystemFileOperationLogs()

function hasColumn(code: string) {
  return pageAccess?.value.unrestricted || permittedColumnCodes.value.has(code)
}

function statusLabel(value?: string) {
  return String(value || '').toUpperCase() === 'SUCCESS' ? '成功' : String(value || '').toUpperCase() === 'FAILED' ? '失败' : value || '-'
}

function operationLabel(value?: string) {
  const labels: Record<string, string> = {UPLOAD: '上传', DOWNLOAD: '下载', DELETE: '删除'}
  return labels[String(value || '').toUpperCase()] || value || '-'
}

function fileSize(value?: number) {
  if (!value) return '-'
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

async function search() {
  query.pageNum = 1;
  await fetchLogs()
}

async function reset() {
  resetFilters();
  await fetchLogs()
}

onMounted(fetchLogs)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 上传文件日志`"
            description="查询文件上传、下载及存储操作记录。">
    <div class="system-standard-page log-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="reset" @search="search">
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="fileLog"
                embedded
                filename="上传文件日志.xlsx"
                service-name="system"
                @imported="fetchLogs"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel log-results system-standard-results-panel">
        <div class="log-summary">
          <div><p class="hk-eyebrow">日志总数</p>
            <h2 class="hk-card-title">{{ total }}</h2></div>
        </div>
        <p v-if="errorMessage" class="log-error">{{ errorMessage }}</p>
        <div v-if="rows.length" class="log-table-wrap system-table-layout-wrap">
          <table class="log-table system-table--managed">
            <thead>
            <tr>
              <th v-if="hasColumn('fileLogId')" data-column-code="fileLogId">日志编号</th>
              <th v-if="hasColumn('businessType')" data-column-code="businessType">业务类型</th>
              <th v-if="hasColumn('operationType')" data-column-code="operationType">操作类型</th>
              <th v-if="hasColumn('status')" data-column-code="status">状态</th>
              <th v-if="hasColumn('storageType')" data-column-code="storageType">存储方式</th>
              <th v-if="hasColumn('fileName')" data-column-code="fileName">文件名称</th>
              <th v-if="hasColumn('fileKey')" data-column-code="fileKey">文件标识</th>
              <th v-if="hasColumn('fileSize')" data-column-code="fileSize">文件大小</th>
              <th v-if="hasColumn('totalCount')" data-column-code="totalCount">总数量</th>
              <th v-if="hasColumn('successCount')" data-column-code="successCount">成功数量</th>
              <th v-if="hasColumn('errorCount')" data-column-code="errorCount">失败数量</th>
              <th v-if="hasColumn('operName')" data-column-code="operName">操作人</th>
              <th v-if="hasColumn('costTime')" data-column-code="costTime">耗时</th>
              <SystemAuditTableColumns mode="header"/>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.fileLogId">
              <td v-if="hasColumn('fileLogId')">{{ row.fileLogId }}</td>
              <td v-if="hasColumn('businessType')">{{ row.businessType || '-' }}</td>
              <td v-if="hasColumn('operationType')">{{ operationLabel(row.operationType) }}</td>
              <td v-if="hasColumn('status')">{{ statusLabel(row.status) }}</td>
              <td v-if="hasColumn('storageType')">{{ row.storageType || '-' }}</td>
              <td v-if="hasColumn('fileName')">{{ row.fileName || '-' }}</td>
              <td v-if="hasColumn('fileKey')">{{ row.fileKey || '-' }}</td>
              <td v-if="hasColumn('fileSize')">{{ fileSize(row.fileSize) }}</td>
              <td v-if="hasColumn('totalCount')">{{ row.totalCount ?? '-' }}</td>
              <td v-if="hasColumn('successCount')">{{ row.successCount ?? '-' }}</td>
              <td v-if="hasColumn('errorCount')">{{ row.errorCount ?? '-' }}</td>
              <td v-if="hasColumn('operName')">{{ row.operName || '-' }}</td>
              <td v-if="hasColumn('costTime')">{{ row.costTime ?? 0 }} ms</td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="log-empty">暂无上传文件日志</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchLogs"/>
      </section>
    </div>
  </AppShell>
</template>

<style scoped>
.log-page {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

.log-results {
  min-height: 0;
}

.log-summary {
  margin-bottom: 12px;
}

.log-error {
  padding: 10px 12px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
}

.log-table-wrap {
  min-height: 0;
  flex: 1;
}

.log-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.log-table th,
.log-table td {
  min-width: 0;
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, .2);
  text-align: left;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-table th {
  color: #475569;
  font-weight: 700;
}

.log-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>
