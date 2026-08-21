<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {exportCsv, formatDisplayTime, type NoticeRow, showNotice} from '@hk/core'
import NoticeReadUsersDialog from '../components/NoticeReadUsersDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemNoticeFormDialog from '../components/SystemNoticeFormDialog.vue'
import {useNoticeReadUsers} from '../composables/useNoticeReadUsers'
import {useSystemNotices} from '../composables/useSystemNotices'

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
  fetchNotices,
  openCreateForm,
  openEditForm,
  submitForm,
  removeNotice,
  closeForm,
  resetFilters
} = useSystemNotices()

const {
  open: readUsersOpen,
  loading: readUsersLoading,
  errorMessage: readUsersError,
  title: readUsersTitle,
  rows: readUsersRows,
  total: readUsersTotal,
  query: readUsersQuery,
  openDialog: openReadUsers,
  fetchRows: fetchReadUsers,
  closeDialog: closeReadUsers,
  resetFilters: resetReadUsersFilters
} = useNoticeReadUsers()

async function handleSearch() {
  query.pageNum = 1
  await fetchNotices()
}

function handleExport() {
  exportCsv<NoticeRow>('system-notices.csv', [
    {label: '公告编号', value: 'noticeId'},
    {label: '公告标题', value: 'noticeTitle'},
    {label: '公告类型', value: (row) => (row.noticeType === '2' ? '公告' : '通知')},
    {label: '状态', value: (row) => (row.status === '0' ? '正常' : '关闭')},
    {label: '创建人', value: 'createBy'},
    {label: '创建时间', value: (row) => formatDisplayTime(row.createTime)},
    {label: '公告内容', value: 'noticeContent'}
  ], rows.value)
}

async function handleReset() {
  resetFilters()
  await fetchNotices()
}

async function handleDelete(noticeId: string | number) {
  const confirmed = await showNotice(`确认删除公告 ${noticeId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeNotice(noticeId)
  } catch (error) {
    console.error(error)
  }
}

async function handleReadUsers(row: (typeof rows.value)[number]) {
  try {
    await openReadUsers(row)
  } catch (error) {
    console.error(error)
  }
}

async function handleReadUsersQuery() {
  readUsersQuery.pageNum = 1
  await fetchReadUsers()
}

async function handleReadUsersReset() {
  resetReadUsersFilters()
  await fetchReadUsers()
}

onMounted(fetchNotices)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 通知公告`"
      description="通知公告能力已经迁入新的 system 子应用，当前支持列表筛选、新增编辑删除、内容维护以及已读用户查看。"
  >
    <div class="notice-page">
      <section class="hk-panel">
        <div class="notice-toolbar">
          <label class="notice-field">
            <span>公告标题</span>
            <input v-model="query.noticeTitle" placeholder="请输入公告标题" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="notice-field">
            <span>创建人</span>
            <input v-model="query.createBy" placeholder="请输入创建人" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="notice-field">
            <span>公告类型</span>
            <SystemSelectField v-model="query.noticeType"
                               :options="[{value:'',label:'全部'},{value:'1',label:'通知'},{value:'2',label:'公告'}]"
                               placeholder="请选择"/>
          </label>
          <label class="notice-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'正常'},{value:'1',label:'关闭'}]"
                               placeholder="请选择"/>
          </label>
          <div class="notice-actions">
            <button :disabled="loading" class="notice-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="notice-btn notice-btn--create" data-button-name="新增" @click="openCreateForm">新增</button>
            <SystemMoreActions>
              <button class="notice-btn notice-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!rows.length" class="notice-btn notice-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="notice-summary">
          <div>
            <p class="hk-eyebrow">公告总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="notice-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="notice-table-wrap">
          <table class="notice-table">
            <thead>
            <tr>
              <th>公告编号</th>
              <th>公告标题</th>
              <th>类型</th>
              <th>状态</th>
              <th>内容摘要</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.noticeId">
              <td>{{ row.noticeId }}</td>
              <td>{{ row.noticeTitle }}</td>
              <td>{{ row.noticeType === '2' ? '公告' : '通知' }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="notice-status">
                    {{ row.status === '0' ? '正常' : '关闭' }}
                  </span>
              </td>
              <td class="notice-content">{{ row.noticeContent || '-' }}</td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="notice-row-actions">
                  <button class="notice-link" data-button-name="编辑" @click="openEditForm(row.noticeId || '')">编辑
                  </button>
                  <button class="notice-link notice-link--danger" data-button-name="删除"
                          @click="handleDelete(row.noticeId || '')">删除
                  </button>
                  <SystemMoreActions>
                    <button class="notice-link" data-button-name="已读用户" @click="handleReadUsers(row)">已读用户
                    </button>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="notice-empty">暂无公告数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchNotices"
        />
      </section>
    </div>

    <SystemNoticeFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />

    <NoticeReadUsersDialog
        :error-message="readUsersError"
        :loading="readUsersLoading"
        :open="readUsersOpen"
        :rows="readUsersRows"
        :search-value="readUsersQuery.searchValue"
        :title="readUsersTitle"
        :total="readUsersTotal"
        @close="closeReadUsers"
        @query="handleReadUsersQuery"
        @reset="handleReadUsersReset"
        @update-search-value="(value) => { readUsersQuery.searchValue = value }"
    />
  </AppShell>
</template>

<style scoped>
.notice-page {
  display: grid;
  gap: 20px;
}

.notice-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.notice-field {
  display: grid;
  gap: 8px;
}

.notice-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.notice-field input, .notice-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.notice-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.notice-btn {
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
}

.notice-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.notice-btn--create {
  background: #2563eb;
}

.notice-btn--warning {
  background: #d97706;
}

.notice-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.notice-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.notice-table-wrap {
  overflow: visible;
}

.notice-table {
  width: 100%;
  border-collapse: collapse;
}

.notice-table th, .notice-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.notice-table th {
  color: #475569;
  font-weight: 700;
}

.notice-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.notice-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.notice-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.notice-content {
  max-width: 320px;
  white-space: pre-wrap;
  word-break: break-word;
}

.notice-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.notice-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.notice-link--danger {
  color: #dc2626;
}

.notice-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
