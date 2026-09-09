<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime} from '@hk/core'
import SystemButton from '../components/SystemButton.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemSelectField from '../components/SystemSelectField.vue'
import SystemDatePicker from '../components/SystemDatePicker.vue'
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
        <div class="login-toolbar">
          <label class="login-field">
            <span>用户名称</span>
            <input v-model="query.userName" placeholder="请输入用户名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="login-field">
            <span>IP地址</span>
            <input v-model="query.ipaddr" placeholder="请输入IP地址" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="login-field">
            <span>登录状态</span>
            <SystemSelectField
                v-model="query.status"
                :clearable="true"
                :options="[
                  {value: '0', label: '正常'},
                  {value: '1', label: '失败'}
                ]"
                placeholder="请选择登录状态"
            />
          </label>
          <label class="login-field login-field--range">
            <span>访问时间</span>
            <div class="login-date-range">
              <SystemDatePicker v-model="query.beginTime" placeholder="开始日期" type="date"/>
              <span class="login-date-separator">至</span>
              <SystemDatePicker v-model="query.endTime" placeholder="结束日期" type="date"/>
            </div>
          </label>

          <div class="login-actions">
            <SystemButton :disabled="loading" data-button-name="查询" variant="query" @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </SystemButton>
            <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            <SystemExcelActions
                business-type="logininfor"
                embedded
                filename="登录日志.xlsx"
                :has-rows="rows.length > 0"
                :query="query"
                service-name="system"
                @imported="fetchLogininfors"
            />
          </div>
        </div>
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

.login-toolbar {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  align-items: end;
  gap: 12px 16px;
}

.login-field {
  min-width: 0;
  display: grid;
  gap: 6px;
}

.login-field > span {
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.login-field > input {
  width: 100%;
  min-width: 0;
  min-height: 42px;
  height: 42px;
  box-sizing: border-box;
  padding: 9px 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: #16324a;
  font: inherit;
  font-size: 13px;
  font-weight: 600;
  outline: none;
}

.login-field > input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.login-field--range {
  grid-column: span 2;
}

.login-date-range {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.login-date-range :deep(.system-date-picker) {
  flex: 1 1 0;
  min-width: 0;
}

.login-date-separator {
  flex: 0 0 auto;
  color: #7b95a9;
  font-size: 13px;
  font-weight: 600;
}

.login-actions {
  min-width: max-content;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  grid-column: 1 / -1;
}

.login-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.login-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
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
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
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

@media (max-width: 1180px) {
  .login-toolbar {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  .login-field--range {
    grid-column: span 2;
  }

  .login-actions {
    grid-column: 1 / -1;
  }
}

@media (max-width: 940px) {
  .login-toolbar {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .login-field--range {
    grid-column: span 2;
  }

  .login-actions {
    grid-column: 1 / -1;
  }
}

@media (max-width: 720px) {
  .login-toolbar {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .login-field--range,
  .login-actions {
    grid-column: span 2;
  }

  .login-actions {
    justify-content: flex-end;
  }
}

@media (max-width: 460px) {
  .login-toolbar {
    grid-template-columns: minmax(0, 1fr);
  }

  .login-field--range,
  .login-actions {
    grid-column: span 1;
  }
}
</style>
