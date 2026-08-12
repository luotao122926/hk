<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {formatDisplayTime, showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemPostFormDialog from '../components/SystemPostFormDialog.vue'
import {useSystemPosts} from '../composables/useSystemPosts'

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
  fetchPosts,
  openCreateForm,
  openEditForm,
  submitForm,
  removePost,
  closeForm,
  resetFilters
} = useSystemPosts()

async function handleSearch() {
  query.pageNum = 1
  await fetchPosts()
}

async function handleReset() {
  resetFilters()
  await fetchPosts()
}

async function handleDelete(postId: string | number) {
  const confirmed = await showNotice(`确认删除岗位 ${postId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removePost(postId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchPosts)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 岗位管理`"
      description="岗位管理已经迁入新的 system 子应用，当前支持岗位查询、新增、编辑和删除。"
  >
    <div class="post-page">
      <section class="hk-panel">
        <div class="post-toolbar">
          <label class="post-field">
            <span>岗位编码</span>
            <input v-model="query.postCode" placeholder="请输入岗位编码" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="post-field">
            <span>岗位名称</span>
            <input v-model="query.postName" placeholder="请输入岗位名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="post-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status" :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]" placeholder="请选择" />
          </label>
          <div class="post-actions">
            <button :disabled="loading" class="post-btn" data-button-name="岗位查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="post-btn post-btn--create" data-button-name="岗位新增" @click="openCreateForm">新增岗位</button>
            <SystemMoreActions>
              <button class="post-btn post-btn--plain" data-button-name="岗位查询" @click="handleReset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="post-summary">
          <div>
            <p class="hk-eyebrow">岗位总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="post-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="post-table-wrap">
          <table class="post-table">
            <thead>
            <tr>
              <th>岗位编号</th>
              <th>岗位编码</th>
              <th>岗位名称</th>
              <th>岗位顺序</th>
              <th>状态</th>
              <th>创建时间</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.postId">
              <td>{{ row.postId }}</td>
              <td>{{ row.postCode }}</td>
              <td>{{ row.postName }}</td>
              <td>{{ row.postSort ?? 0 }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="post-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <td>{{ formatDisplayTime(row.createTime) }}</td>
              <td>
                <div class="post-row-actions">
                  <button class="post-link" data-button-name="岗位修改" @click="openEditForm(row.postId || '')">编辑</button>
                  <button class="post-link post-link--danger" data-button-name="岗位删除" @click="handleDelete(row.postId || '')">删除</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="post-empty">暂无岗位数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchPosts"
        />
      </section>
    </div>

    <SystemPostFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.post-page {
  display: grid;
  gap: 20px;
}

.post-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.post-field {
  display: grid;
  gap: 8px;
}

.post-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.post-field input, .post-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.post-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.post-btn {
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

.post-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.post-btn--create {
  background: #2563eb;
}

.post-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.post-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.post-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.post-table-wrap {
  overflow: visible;
}

.post-table {
  width: 100%;
  border-collapse: collapse;
}

.post-table th, .post-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.post-table th {
  color: #475569;
  font-weight: 700;
}

.post-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.post-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.post-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.post-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.post-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.post-link--danger {
  color: #dc2626;
}

.post-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
