<script lang="ts" setup>
import {computed, inject, onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime} from '@hk/core'
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess'
import {useSystemLogininfors} from '../composables/useSystemLogininfors'

const service = getService('system')
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY)
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []))
const {
  loading,
  rows,
  total,
  query,
  hasRows,
  fetchLogininfors,
  resetFilters
} = useSystemLogininfors()

function hasColumn(code: string) {
  return Boolean(pageAccess?.value.unrestricted || permittedColumnCodes.value.has(code))
}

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
        <SystemDynamicQueryBar
            :enum-service-prefix="runtimeEnv.prefixes.system"
            :loading="loading"
            :query="query"
            @reset="handleReset"
            @search="handleSearch"
        >
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="logininfor"
                embedded
                filename="登录日志.xlsx"
                service-name="system"
                @imported="fetchLogininfors"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel system-standard-results-panel">
        <div class="login-table-wrap system-table-layout-wrap">
          <table class="login-table system-table--managed">
            <thead>
            <tr>
              <th v-if="hasColumn('infoId')" data-column-code="infoId">访问编号</th>
              <th v-if="hasColumn('userName')" data-column-code="userName">用户名称</th>
              <th v-if="hasColumn('ipaddr')" data-column-code="ipaddr">地址</th>
              <th v-if="hasColumn('status')" data-column-code="status">登录状态</th>
              <th v-if="hasColumn('msg')" data-column-code="msg">描述</th>
              <th v-if="hasColumn('accessTime')" data-column-code="accessTime">访问时间</th>
              <SystemAuditTableColumns mode="header"/>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.infoId">
              <td v-if="hasColumn('infoId')">{{ row.infoId }}</td>
              <td v-if="hasColumn('userName')">{{ row.userName || '-' }}</td>
              <td v-if="hasColumn('ipaddr')">{{ row.ipaddr || '-' }}</td>
              <td v-if="hasColumn('status')">
                  <span :class="String(row.status ?? '1') === '0' ? 'is-active' : 'is-inactive'" class="login-status">
                    {{ String(row.status ?? '1') === '0' ? '正常' : '失败' }}
                  </span>
              </td>
              <td v-if="hasColumn('msg')">{{ row.msg || '-' }}</td>
              <td v-if="hasColumn('accessTime')">{{ formatDisplayTime(row.accessTime) }}</td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-if="!loading && !hasRows" class="login-empty">暂无登录日志</div>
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

.login-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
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
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>
