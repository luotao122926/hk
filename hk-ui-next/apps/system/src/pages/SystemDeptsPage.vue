<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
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
    <div class="dept-page">
      <section class="hk-panel">
        <div class="dept-toolbar">
          <label class="dept-field">
            <span>部门名称</span>
            <input v-model="query.deptName" placeholder="请输入部门名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="dept-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                               placeholder="请选择"/>
          </label>
          <div class="dept-actions">
            <button :disabled="loading" class="dept-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="dept-btn dept-btn--soft" data-button-name="新增" @click="openCreateForm()">新增</button>
            <SystemMoreActions>
              <button class="dept-btn dept-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="sortSaving" class="dept-btn dept-btn--create" data-button-name="保存排序"
                      @click="handleSaveSort">
                {{ sortSaving ? '保存中...' : '保存排序' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="dept-summary">
          <div>
            <p class="hk-eyebrow">部门树</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dept-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dept-table-wrap">
          <table class="dept-table">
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
                  <button class="dept-link" data-button-name="编辑" @click="openEditForm(item.row.deptId || '')">编辑
                  </button>
                  <button v-if="item.row.parentId !== 0" class="dept-link dept-link--danger" data-button-name="删除"
                          @click="handleDelete(item.row.deptId || '')">删除
                  </button>
                  <SystemMoreActions>
                    <button class="dept-link" data-button-name="新增子部门" @click="openCreateForm(item.row)">新增子部门</button>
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
  gap: 20px;
}

.dept-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.dept-field {
  display: grid;
  gap: 8px;
}

.dept-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dept-field input, .dept-field select, .dept-order {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dept-order {
  min-width: 88px;
  padding: 10px 12px;
}

.dept-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.dept-btn {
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

.dept-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.dept-btn--soft {
  background: #0f766e;
}

.dept-btn--create {
  background: #2563eb;
}

.dept-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.dept-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.dept-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.dept-table-wrap {
  overflow: visible;
}

.dept-table {
  width: 100%;
  border-collapse: collapse;
}

.dept-table th, .dept-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.dept-table th {
  color: #475569;
  font-weight: 700;
}

.dept-name {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.dept-indent {
  color: #94a3b8;
}

.dept-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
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
  gap: 8px;
  flex-wrap: nowrap;
}

.dept-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.dept-link--danger {
  color: #dc2626;
}

.dept-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
