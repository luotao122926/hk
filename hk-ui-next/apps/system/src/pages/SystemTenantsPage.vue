<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {formatDisplayTime, showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemSelectField from '../components/SystemSelectField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemTenantFormDialog from '../components/SystemTenantFormDialog.vue'
import {useSystemTenants} from '../composables/useSystemTenants'

const service = getService('system')
const {loading, saving, optionsLoading, errorMessage, formErrorMessage, rows, dataSourceOptions, total, query, hasRows, formOpen, formTitle, formModel, fetchTenants, openCreateForm, openEditForm, submitForm, removeTenant, closeForm, resetFilters} = useSystemTenants()

const statusOptions = [
  {value: '', label: '全部'},
  {value: '0', label: '启用'},
  {value: '1', label: '停用'}
]

async function handleSearch() {
  query.pageNum = 1
  await fetchTenants()
}

async function handleReset() {
  resetFilters()
  await fetchTenants()
}

async function handleDelete(tenantId: string | number) {
  if (!await showNotice(`确认删除租户 ${tenantId} 吗？`)) {
    return
  }
  try {
    await removeTenant(tenantId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchTenants)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 租户管理`" description="维护租户编码、名称、业务数据源键与启停状态。">
    <div class="tenant-page">
      <section class="hk-panel">
        <div class="tenant-toolbar">
          <label class="tenant-field">
            <span>租户编码</span>
            <input v-model="query.tenantCode" placeholder="请输入租户编码" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="tenant-field">
            <span>租户名称</span>
            <input v-model="query.tenantName" placeholder="请输入租户名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="tenant-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status" :options="statusOptions" placeholder="请选择状态"/>
          </label>
          <div class="tenant-actions">
            <button :disabled="loading" class="tenant-btn" data-button-name="查询" type="button" @click="handleSearch">{{ loading ? '查询中...' : '查询' }}</button>
            <button class="tenant-btn tenant-btn--create" data-button-name="新增租户" type="button" @click="openCreateForm">新增租户</button>
            <SystemMoreActions>
              <button class="tenant-btn tenant-btn--plain" data-button-name="重置" type="button" @click="handleReset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="tenant-summary">
          <div>
            <p class="hk-eyebrow">租户总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="tenant-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="tenant-table-wrap">
          <table class="tenant-table">
            <thead>
            <tr>
              <th>租户ID</th>
              <th>租户编码</th>
              <th>租户名称</th>
              <th>数据源键</th>
              <th>显示顺序</th>
              <th>状态</th>
              <th>创建时间</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.tenantId">
              <td>{{ row.tenantId }}</td>
              <td>{{ row.tenantCode }}</td>
              <td>{{ row.tenantName }}</td>
              <td>{{ row.dataSourceKey }}</td>
              <td>{{ row.orderNum ?? '-' }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="tenant-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
              </td>
              <td>{{ formatDisplayTime(row.createTime) }}</td>
              <td>
                <div class="tenant-row-actions">
                  <button class="tenant-link" data-button-name="编辑" type="button" @click="openEditForm(row.tenantId || '')">编辑</button>
                  <button class="tenant-link tenant-link--danger" data-button-name="删除" type="button" @click="handleDelete(row.tenantId || '')">删除</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="tenant-empty">暂无租户数据</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchTenants"/>
      </section>
    </div>
    <SystemTenantFormDialog :data-source-options="dataSourceOptions" :error-message="formErrorMessage" :loading="saving" :model-value="formModel" :open="formOpen" :options-loading="optionsLoading" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </AppShell>
</template>

<style scoped>
.tenant-page { display: grid; gap: 20px; }
.tenant-toolbar { display: flex; flex-wrap: wrap; align-items: flex-end; gap: 12px; }
.tenant-field { display: grid; gap: 8px; }
.tenant-field span { color: #334155; font-size: 13px; font-weight: 700; }
.tenant-field input { width: 100%; border: 1px solid rgba(148, 163, 184, 0.35); border-radius: 14px; padding: 12px 14px; background: #ffffff; font-size: 14px; }
.tenant-actions { display: flex; align-items: end; gap: 12px; flex-wrap: wrap; }
.tenant-btn { display: inline-flex; align-items: center; justify-content: center; min-height: 44px; border: none; border-radius: 14px; padding: 0 16px; background: #16a34a; color: #ffffff; cursor: pointer; font-weight: 700; }
.tenant-btn--create { background: #2563eb; }
.tenant-btn--plain { background: #e2e8f0; color: #0f172a; }
.tenant-btn:disabled { cursor: not-allowed; opacity: 0.65; }
.tenant-summary { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; margin-bottom: 16px; }
.tenant-error { margin: 0 0 16px; border-radius: 14px; padding: 12px 14px; background: #fef2f2; color: #b91c1c; }
.tenant-table-wrap { overflow: visible; }
.tenant-table { width: 100%; border-collapse: collapse; }
.tenant-table th, .tenant-table td { border-bottom: 1px solid rgba(148, 163, 184, 0.2); padding: 14px 12px; font-size: 14px; text-align: left; }
.tenant-table th { color: #475569; font-weight: 700; }
.tenant-status { display: inline-flex; align-items: center; border-radius: 999px; padding: 6px 10px; font-size: 12px; font-weight: 700; }
.tenant-status.is-active { background: #dcfce7; color: #166534; }
.tenant-status.is-inactive { background: #fee2e2; color: #991b1b; }
.tenant-row-actions { display: flex; gap: 8px; flex-wrap: nowrap; }
.tenant-link { border: none; padding: 0; background: transparent; color: #0f766e; cursor: pointer; font-weight: 700; }
.tenant-link--danger { color: #dc2626; }
.tenant-empty { padding: 32px 0 12px; color: #64748b; text-align: center; }
</style>
