<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {exportCsv, formatDisplayTime, type LogininforRow, showNotice} from '@hk/core'
import SystemDateRangeField from '../components/SystemDateRangeField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemLogininfors} from '../composables/useSystemLogininfors'

const service = getService('system')
const {
  loading,
  cleaning,
  deleting,
  unlocking,
  errorMessage,
  rows,
  total,
  query,
  selectedIds,
  selectedUserNames,
  hasRows,
  fetchLogininfors,
  removeLogininfor,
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

async function handleDelete(infoId?: string | number) {
  const targetId = infoId ?? selectedIds.value[0]
  if (targetId === undefined) {
    return
  }
  if (!await showNotice(`确认删除登录日志 ${targetId} 吗？`)) {
    return
  }
  try {
    await removeLogininfor(targetId)
  } catch (error) {
    console.error(error)
  }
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

function handleExport() {
  exportCsv<LogininforRow>('system-login-logs.csv', [
    {label: '访问编号', value: 'infoId'},
    {label: '用户名', value: 'userName'},
    {label: '登录地址', value: 'ipaddr'},
    {label: '登录状态', value: (row) => (String(row.status ?? '1') === '0' ? '正常' : '失败')},
    {label: '描述', value: 'msg'},
    {label: '访问时间', value: (row) => formatDisplayTime(row.accessTime)}
  ], rows.value)
}

onMounted(fetchLogininfors)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 登录日志`"
      description="登录日志已经迁移到新的 system 子应用，支持查询、时间筛选、删除、清空、用户解锁与当前结果导出。"
  >
    <div class="login-page">
      <section class="hk-panel">
        <div class="login-toolbar">
          <label class="login-field">
            <span>登录地址</span>
            <input v-model="query.ipaddr" placeholder="请输入登录地址" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="login-field">
            <span>用户名称</span>
            <input v-model="query.userName" placeholder="请输入用户名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="login-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'正常'},{value:'1',label:'失败'}]"
                               placeholder="请选择"/>
          </label>
          <SystemDateRangeField
              v-model:end="query.endTime"
              v-model:start="query.beginTime"
              type="datetime-local"
          />
          <div class="login-actions">
            <button :disabled="loading" class="login-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button :disabled="deleting || !selectedIds.length" class="login-btn login-btn--danger"
                    data-button-name="删除选中"
                    @click="handleDelete()">
              {{ deleting ? '删除中...' : '删除选中' }}
            </button>
            <SystemMoreActions>
              <button class="login-btn login-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!rows.length" class="login-btn login-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
              <button :disabled="cleaning" class="login-btn login-btn--danger" data-button-name="清空日志"
                      @click="handleClean">
                {{ cleaning ? '清空中...' : '清空日志' }}
              </button>
              <button :disabled="unlocking || selectedUserNames.length !== 1" class="login-btn login-btn--soft"
                      data-button-name="解锁用户"
                      @click="handleUnlock">
                {{ unlocking ? '解锁中...' : '解锁用户' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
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
              <th>访问编号</th>
              <th>用户名称</th>
              <th>地址</th>
              <th>登录状态</th>
              <th>描述</th>
              <th>访问时间</th>
              <th class="system-table-operation-column">操作</th>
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
              <td>
                <button class="login-link login-link--danger" data-button-name="删除"
                        @click="handleDelete(row.infoId || '')">删除
                </button>
              </td>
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

.login-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.login-field {
  display: grid;
  gap: 8px;
}

.login-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.login-field input, .login-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.login-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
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

.login-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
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

.login-link {
  border: none;
  background: transparent;
  color: #dc2626;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.login-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
