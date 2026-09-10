<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemDeptFormDialog from '../components/SystemDeptFormDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemDepts} from '../composables/useSystemDepts'

const service = getService('system')
const {
  loading,
  saving,
  sortSaving,
  errorMessage,
  query,
  total,
  viewRows,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  parentOptions,
  fetchDepts,
  openCreateForm,
  openEditForm,
  submitForm,
  submitSort,
  removeDept,
  closeForm,
  resetFilters
} = useSystemDepts()

async function handleSearch() {
  if (query.pageNum === 1) {
    await fetchDepts()
    return
  }
  query.pageNum = 1
}

async function handleReset() {
  const wasFirstPage = query.pageNum === 1
  resetFilters()
  if (wasFirstPage) {
    await fetchDepts()
  }
}

async function handleDelete(deptId: string | number) {
  const confirmed = await showNotice(`确认删除部门 ${deptId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeDept(deptId)
  } catch (error) {
    console.error(error)
  }
}

async function handleSaveSort() {
  try {
    await submitSort()
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchDepts)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 部门管理`"
      description="部门管理已经迁入新的 system 子应用，当前支持部门树查询、新增、编辑、删除和排序保存。"
  >
    <div class="dept-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm()">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="viewRows.length > 0"
                :query="query"
                business-type="dept"
                embedded
                filename="部门数据.xlsx"
                service-name="system"
                @imported="fetchDepts"
            >
              <SystemButton data-button-name="重置" variant="secondary" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
            <SystemButton :disabled="sortSaving" data-button-name="保存排序" variant="query" @click="handleSaveSort">
              {{ sortSaving ? '保存中...' : '保存排序' }}
            </SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="dept-summary">
          <div>
            <p class="hk-eyebrow">部门树</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dept-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dept-table-wrap system-table-layout-wrap">
          <table class="dept-table system-table--managed">
            <thead>
            <tr>
              <th>部门名称</th>
              <th>部门编号</th>
              <th>上级部门</th>
              <th>祖级列表</th>
              <th>排序</th>
              <th>负责人</th>
              <th>电话</th>
              <th>邮箱</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createBy', 'createTime']" mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="item in viewRows" :key="item.row.deptId">
              <td>
                  <span :style="{ paddingLeft: `${item.depth * 20}px` }" class="dept-name">
                    <span v-if="item.depth > 0" class="dept-indent">-</span>
                    {{ item.row.deptName }}
                  </span>
              </td>
              <td>{{ item.row.deptId ?? '-' }}</td>
              <td>{{ item.row.parentId ?? '-' }}</td>
              <td>{{ item.row.ancestors || '-' }}</td>
              <td>
                <input v-model.number="item.row.orderNum" class="dept-order" min="0" type="number"/>
              </td>
              <td>{{ item.row.leader || '-' }}</td>
              <td>{{ item.row.phone || '-' }}</td>
              <td>{{ item.row.email || '-' }}</td>
              <td>
                  <span :class="item.row.status === '0' ? 'is-active' : 'is-inactive'" class="dept-status">
                    {{ item.row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :fields="['createBy', 'createTime']" :row="item.row" mode="cells"/>
              <td>
                <div class="dept-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(item.row.deptId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton v-if="item.row.parentId !== 0" data-button-name="删除" variant="danger"
                                @click="handleDelete(item.row.deptId || '')">删除
                  </SystemButton>
                  <SystemMoreActions>
                    <SystemButton data-button-name="新增子部门" variant="ghost" @click="openCreateForm(item.row)">
                      新增子部门
                    </SystemButton>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="dept-empty">暂无部门数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
        />
      </section>
    </div>

    <SystemDeptFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :parent-options="parentOptions"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.dept-page {
  display: grid;
  gap: 12px;
}

.dept-order {
  min-width: 88px;
  padding: 10px 12px;
}

.dept-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.dept-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.dept-table-wrap {
  overflow: visible;
}

.dept-table {
  width: 100%;
  border-collapse: collapse;
}

.dept-table th, .dept-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.dept-table th {
  color: #475569;
  font-weight: 700;
}

.dept-name {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dept-indent {
  color: #94a3b8;
}

.dept-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700;
}

.dept-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.dept-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.dept-row-actions {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
}

.dept-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

