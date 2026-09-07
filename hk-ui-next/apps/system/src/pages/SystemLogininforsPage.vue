<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime} from '@hk/core'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemLogininfors} from '../composables/useSystemLogininfors'

const service = getService('system')
const {
  loading,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  fetchLogininfors,
  resetFilters
} = useSystemLogininfors()

async function handleSearch() {
  query.pageNum = 1
  await fetchLogininfors()
}

async function handleReset() {
  resetFilters()
  await fetchLogininfors()
}

onMounted(fetchLogininfors)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 登录日志`"
      description="登录日志支持按权限查询、重置筛选条件和导出当前结果。"
  >
    <div class="system-standard-page login-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #moreActions>
            <SystemExcelActions
                business-type="logininfor"
                embedded
                filename="登录日志.xlsx"
                :has-rows="rows.length > 0"
                :query="query"
                service-name="system"
                @imported="fetchLogininfors"
            >
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel system-standard-results-panel">
        <div class="login-summary">
          <div>
            <p class="hk-eyebrow">登录日志总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="login-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="login-table-wrap system-table-layout-wrap">
          <table class="login-table system-table--managed">
            <thead>
            <tr>
              <th data-column-code="infoId">访问编号</th>
              <th data-column-code="userName">用户名称</th>
              <th data-column-code="ipaddr">地址</th>
              <th data-column-code="status">登录状态</th>
              <th data-column-code="msg">描述</th>
              <th data-column-code="accessTime">访问时间</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.infoId">
              <td>{{ row.infoId }}</td>
              <td>{{ row.userName || '-' }}</td>
              <td>{{ row.ipaddr || '-' }}</td>
              <td>
                  <span :class="String(row.status ?? '1') === '0' ? 'is-active' : 'is-inactive'" class="login-status">
                    {{ String(row.status ?? '1') === '0' ? '正常' : '失败' }}
                  </span>
              </td>
              <td>{{ row.msg || '-' }}</td>
              <td>{{ formatDisplayTime(row.accessTime) }}</td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="login-empty">暂无登录日志</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchLogininfors"
        />
      </section>
    </div>
  </AppShell>
</template>

<style scoped>
.login-page {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: hidden;
}

.login-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.login-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.login-table-wrap {
  min-height: 0;
}

.login-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: separate;
  border-spacing: 0;
}

.login-table th, .login-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.login-table th {
  color: #475569;
  font-weight: 700;
}

.login-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.login-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.login-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.login-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
