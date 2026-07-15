<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { AppShell } from '@hk/ui'
import { getService, runtimeEnv } from '@hk/config'
import SystemNoticeFormDialog from '../components/SystemNoticeFormDialog.vue'
import { useSystemNotices } from '../composables/useSystemNotices'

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

async function handleSearch() {
  query.pageNum = 1
  await fetchNotices()
}

async function handleReset() {
  resetFilters()
  await fetchNotices()
}

async function handleDelete(noticeId: string | number) {
  const confirmed = window.confirm(`确认删除公告 ${noticeId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeNotice(noticeId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchNotices)
</script>

<template>
  <AppShell
    :title="`${service.title} / 通知公告`"
    description="通知公告能力已迁入新的 system 子应用，当前支持列表筛选、增改删和内容编辑。"
    :accent="service.accent"
    :env-label="runtimeEnv.appEnv"
  >
    <div class="notice-page">
      <section class="hk-panel">
        <div class="notice-toolbar">
          <label class="notice-field">
            <span>公告标题</span>
            <input v-model="query.noticeTitle" type="text" placeholder="请输入公告标题" @keyup.enter="handleSearch" />
          </label>
          <label class="notice-field">
            <span>创建人</span>
            <input v-model="query.createBy" type="text" placeholder="请输入创建人" @keyup.enter="handleSearch" />
          </label>
          <label class="notice-field">
            <span>公告类型</span>
            <select v-model="query.noticeType">
              <option value="">全部</option>
              <option value="1">通知</option>
              <option value="2">公告</option>
            </select>
          </label>
          <div class="notice-actions">
            <button class="notice-btn" :disabled="loading" @click="handleSearch">{{ loading ? '查询中...' : '查询' }}</button>
            <button class="notice-btn notice-btn--plain" @click="handleReset">重置</button>
            <button class="notice-btn notice-btn--create" @click="openCreateForm">新增公告</button>
            <RouterLink class="notice-btn notice-btn--plain" to="/workspace">返回工作台</RouterLink>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="notice-summary">
          <div>
            <p class="hk-eyebrow">Total Notices</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
          <p class="hk-card-desc">本轮先迁移公告主流程，已读用户和首页提醒这类扩展交互可以下一批继续接上。</p>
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
                <th>创建人</th>
                <th>创建时间</th>
                <th>内容摘要</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in rows" :key="row.noticeId">
                <td>{{ row.noticeId }}</td>
                <td>{{ row.noticeTitle }}</td>
                <td>{{ row.noticeType === '2' ? '公告' : '通知' }}</td>
                <td>
                  <span class="notice-status" :class="row.status === '0' ? 'is-active' : 'is-inactive'">
                    {{ row.status === '0' ? '正常' : '关闭' }}
                  </span>
                </td>
                <td>{{ row.createBy || '-' }}</td>
                <td>{{ row.createTime || '-' }}</td>
                <td class="notice-content">{{ row.noticeContent || '-' }}</td>
                <td>
                  <div class="notice-row-actions">
                    <button class="notice-link" @click="openEditForm(row.noticeId || '')">编辑</button>
                    <button class="notice-link notice-link--danger" @click="handleDelete(row.noticeId || '')">删除</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="notice-empty">暂无公告数据</div>
      </section>
    </div>

    <SystemNoticeFormDialog
      :open="formOpen"
      :loading="saving"
      :title="formTitle"
      :model-value="formModel"
      @close="closeForm"
      @submit="submitForm"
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

.notice-field input,
.notice-field select {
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

.notice-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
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
  overflow-x: auto;
}

.notice-table {
  width: 100%;
  border-collapse: collapse;
}

.notice-table th,
.notice-table td {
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
  gap: 12px;
  flex-wrap: wrap;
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
