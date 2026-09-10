<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {showNotice} from '@hk/core'
import NoticeReadUsersDialog from '../components/NoticeReadUsersDialog.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemNoticeFormDialog from '../components/SystemNoticeFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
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
    <div class="notice-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="notice"
                embedded
                filename="通知公告.xlsx"
                service-name="system"
                @imported="fetchNotices"
            >
              <SystemButton data-button-name="重置" variant="secondary" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="notice-summary">
          <div>
            <p class="hk-eyebrow">公告总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="notice-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="notice-table-wrap system-table-layout-wrap">
          <table class="notice-table system-table--managed">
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.noticeId || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.noticeId || '')">
                    删除
                  </SystemButton>
                  <SystemMoreActions>
                    <SystemButton data-button-name="已读用户" variant="ghost" @click="handleReadUsers(row)">已读用户
                    </SystemButton>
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
  gap: 12px;
}

.notice-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.notice-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.notice-table-wrap {
  overflow: visible;
}

.notice-table {
  width: 100%;
  border-collapse: collapse;
}

.notice-table th, .notice-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.notice-table th {
  color: #475569;
  font-weight: 700;
}

.notice-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.notice-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

