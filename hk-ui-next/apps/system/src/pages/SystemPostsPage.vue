<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemPostFormDialog from '../components/SystemPostFormDialog.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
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
    <div class="post-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="post"
                embedded
                filename="岗位数据.xlsx"
                service-name="system"
                @imported="fetchPosts"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="post-summary">
          <div>
            <p class="hk-eyebrow">岗位总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="post-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="post-table-wrap system-table-layout-wrap">
          <table class="post-table system-table--managed">
            <thead>
            <tr>
              <th>岗位编号</th>
              <th>岗位编码</th>
              <th>岗位名称</th>
              <th>岗位顺序</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" mode="header"/>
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
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" :row="row" mode="cells"/>
              <td>
                <div class="post-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.postId || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.postId || '')">删除
                  </SystemButton>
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
  gap: 12px;
}

.post-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.post-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.post-table-wrap {
  overflow: visible;
}

.post-table {
  width: 100%;
  border-collapse: collapse;
}

.post-table th, .post-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.post-table th {
  color: #475569;
  font-weight: 700;
}

.post-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.post-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

