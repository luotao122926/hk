<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, showNotice} from '@hk/core'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemLogininfors} from '../composables/useSystemLogininfors'

const service = getService('system')
const {
  loading,
  cleaning,
  unlocking,
  errorMessage,
  rows,
  total,
  query,
  selectedIds,
  selectedUserNames,
  hasRows,
  fetchLogininfors,
  cleanAllLogininfors,
  unlockUser,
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

async function handleClean() {
  if (!await showNotice('确认清空全部登录日志吗？')) {
    return
  }
  try {
    await cleanAllLogininfors()
  } catch (error) {
    console.error(error)
  }
}

async function handleUnlock() {
  const userName = selectedUserNames.value[0]
  if (!userName) {
    return
  }
  if (!await showNotice(`确认解锁用户 ${userName} 吗？`)) {
    return
  }
  try {
    await unlockUser(userName)
  } catch (error) {
    console.error(error)
  }
}

function handleSelectionChange(event: Event, infoId: string | number, userName: string) {
  const checked = (event.target as HTMLInputElement).checked
  const nextIds = new Set(selectedIds.value)
  const nextNames = new Set(selectedUserNames.value)
  if (checked) {
    nextIds.add(infoId)
    nextNames.add(userName)
  } else {
    nextIds.delete(infoId)
    nextNames.delete(userName)
  }
  selectedIds.value = Array.from(nextIds)
  selectedUserNames.value = Array.from(nextNames)
}

onMounted(fetchLogininfors)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 登录日志`"
      description="登录日志支持查询、清空、用户解锁与当前结果导出。"
  >
    <div class="login-page">
      <section class="hk-panel">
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
              <button :disabled="cleaning" class="login-btn login-btn--danger" data-button-name="清空日志"
                      @click="handleClean">
                {{ cleaning ? '清空中...' : '清空日志' }}
              </button>
              <button :disabled="unlocking || selectedUserNames.length !== 1" class="login-btn login-btn--soft"
                      data-button-name="解锁用户"
                      @click="handleUnlock">
                {{ unlocking ? '解锁中...' : '解锁用户' }}
              </button>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel">
        <div class="login-summary">
          <div>
            <p class="hk-eyebrow">登录日志总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="login-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="login-table-wrap">
          <table class="login-table">
            <thead>
            <tr>
              <th></th>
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
              <td><input :checked="selectedIds.includes(row.infoId || '')" type="checkbox"
                         @change="handleSelectionChange($event, row.infoId || '', row.userName || '')"/></td>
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
  display: grid;
  gap: 20px;
}

.login-btn {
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

.login-btn--danger {
  background: #dc2626;
}

.login-btn--soft {
  background: #0f766e;
}

.login-btn--warning {
  background: #d97706;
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
  overflow: visible;
}

.login-table {
  width: 100%;
  border-collapse: collapse;
}

.login-table th, .login-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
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
