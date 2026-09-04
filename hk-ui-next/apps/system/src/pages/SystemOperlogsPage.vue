<script lang="ts" setup>
import {computed, inject, onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, showNotice} from '@hk/core'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemOperlogDetailDialog from '../components/SystemOperlogDetailDialog.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess'
import {useSystemOperlogs} from '../composables/useSystemOperlogs'

const service = getService('system')
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY)
const permittedColumnCodes = computed(() => pageAccess?.value.columnCodes || [])
const {
  loading,
  cleaning,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  detailOpen,
  detailModel,
  fetchOperlogs,
  openDetail,
  cleanAllOperlogs,
  closeDetail,
  resetFilters
} = useSystemOperlogs()

function businessTypeLabel(value?: string | number) {
  const map: Record<string, string> = {
    '0': '其它',
    '1': '新增',
    '2': '修改',
    '3': '删除',
    '4': '授权',
    '5': '导出',
    '6': '导入',
    '7': '强退',
    '8': '生成代码',
    '9': '清空数据'
  }
  return map[String(value ?? '')] || String(value ?? '-')
}

async function handleSearch() {
  query.pageNum = 1
  await fetchOperlogs()
}

async function handleReset() {
  resetFilters()
  await fetchOperlogs()
}

async function handleClean() {
  if (!await showNotice('确认清空全部操作日志吗？')) {
    return
  }
  try {
    await cleanAllOperlogs()
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchOperlogs)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 操作日志`"
      description="操作日志支持查询、详情查看、清空与表格导出。"
  >
    <div class="log-page">
      <section class="hk-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #moreActions>
            <SystemExcelActions
                business-type="operLog"
                embedded
                filename="操作日志.xlsx"
                :has-rows="rows.length > 0"
                :query="query"
                service-name="system"
                @imported="fetchOperlogs"
            >
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel">
        <div class="log-summary">
          <div>
            <p class="hk-eyebrow">日志总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="log-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="log-table-wrap system-table-layout-wrap">
          <table class="log-table system-table--managed">
            <thead>
            <tr>
              <th data-column-code="operId">日志编号</th>
              <th data-column-code="title">系统模块</th>
              <th data-column-code="businessType">业务类型</th>
              <th data-column-code="method">方法名称</th>
              <th data-column-code="operatorType">操作类别</th>
              <th data-column-code="requestMethod">请求方式</th>
              <th data-column-code="operName">操作人员</th>
              <th data-column-code="deptName">部门名称</th>
              <th data-column-code="operUrl">请求地址</th>
              <th data-column-code="operIp">地址</th>
              <th data-column-code="status">状态</th>
              <th data-column-code="errorMsg">错误消息</th>
              <th data-column-code="operTime">操作时间</th>
              <th data-column-code="costTime">耗时</th>
              <th data-column-code="createBy">创建人</th>
              <th data-column-code="createTime">创建时间</th>
              <th data-column-code="updateBy">更新人</th>
              <th data-column-code="updateTime">更新时间</th>
              <th data-column-code="remark">备注</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.operId">
              <td>{{ row.operId }}</td>
              <td>{{ row.title || '-' }}</td>
              <td>{{ businessTypeLabel(row.businessType) }}</td>
              <td>{{ row.method || '-' }}</td>
              <td>{{ row.operatorType ?? '-' }}</td>
              <td>{{ row.requestMethod || '-' }}</td>
              <td>{{ row.operName || '-' }}</td>
              <td>{{ row.deptName || '-' }}</td>
              <td>{{ row.operUrl || '-' }}</td>
              <td>{{ row.operIp || '-' }}</td>
              <td>
                  <span :class="String(row.status ?? '1') === '0' ? 'is-active' : 'is-inactive'" class="log-status">
                    {{ String(row.status ?? '1') === '0' ? '正常' : '异常' }}
                  </span>
              </td>
              <td>{{ row.errorMsg || '-' }}</td>
              <td>{{ formatDisplayTime(row.operTime) }}</td>
              <td>{{ row.costTime ?? 0 }} ms</td>
              <td>{{ row.createBy || '-' }}</td>
              <td>{{ formatDisplayTime(row.createTime) }}</td>
              <td>{{ row.updateBy || '-' }}</td>
              <td>{{ formatDisplayTime(row.updateTime) }}</td>
              <td>{{ row.remark || '-' }}</td>
              <td>
                <div class="log-row-actions">
                  <button class="log-link" data-button-name="详情" @click="openDetail(row)">详情</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="log-empty">暂无操作日志</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchOperlogs"
        />
      </section>
    </div>
    <SystemOperlogDetailDialog
        :column-codes="permittedColumnCodes"
        :model-value="detailModel"
        :open="detailOpen"
        :unrestricted="pageAccess?.unrestricted || false"
        @close="closeDetail"
    />
  </AppShell>
</template>

<style scoped>
.log-page {
  display: grid;
  gap: 20px;
}

.log-btn {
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

.log-btn--danger {
  background: #dc2626;
}

.log-btn--warning {
  background: #d97706;
}

.log-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.log-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.log-table-wrap {
  min-height: 0;
}

.log-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: separate;
  border-spacing: 0;
}

.log-table th, .log-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-table th {
  color: #475569;
  font-weight: 700;
}

.log-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.log-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.log-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.log-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.log-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.log-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
