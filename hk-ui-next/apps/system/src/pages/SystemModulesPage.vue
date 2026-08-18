<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {exportCsv, formatDisplayTime, showNotice, type SystemModuleRow} from '@hk/core'
import SystemModuleFormDialog from '../components/SystemModuleFormDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemIcon from '../components/SystemIcon.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemModules} from '../composables/useSystemModules'

const service = getService('system')
const state = useSystemModules()

async function handleSearch() {
  state.query.pageNum = 1
  await state.fetchSystemModules()
}

async function handleReset() {
  state.resetFilters()
  await state.fetchSystemModules()
}

async function handleOpenCreate() {
  try {
    await state.openCreateForm()
  } catch (error) {
    console.error(error)
  }
}

async function handleOpenEdit(systemId: string | number) {
  try {
    await state.openEditForm(systemId)
  } catch (error) {
    console.error(error)
  }
}

async function handleSubmit(payload: SystemModuleRow) {
  try {
    await state.submitForm(payload)
  } catch (error) {
    console.error(error)
  }
}

async function handleDelete(row: SystemModuleRow) {
  if (!await showNotice(`确认删除系统模块“${row.systemName}”吗？`)) return
  try {
    await state.removeSystemModule(row.systemId || '')
  } catch (error) {
    console.error(error)
  }
}

function handleExport() {
  exportCsv<SystemModuleRow>('system-modules.csv', [
    {label: '系统编号', value: 'systemId'},
    {label: '系统编码', value: 'systemCode'},
    {label: '系统名称', value: 'systemName'},
    {label: '系统类型', value: (row) => (row.systemType === '0' ? '系统管理' : '业务平台')},
    {label: '系统图标', value: 'icon'},
    {label: '路由路径', value: 'path'},
    {label: '显示顺序', value: 'orderNum'},
    {label: '状态', value: (row) => (row.status === '0' ? '正常' : '停用')},
    {label: '备注', value: 'remark'},
    {label: '创建时间', value: (row) => formatDisplayTime(row.createTime)}
  ], state.rows.value)
}

onMounted(state.fetchSystemModules)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 系统模块管理`"
      description="维护平台系统模块、访问入口、展示顺序与资源授权范围。"
  >
    <div class="module-page">
      <section class="hk-panel">
        <div class="module-toolbar">
          <label class="module-field">
            <span>系统编码</span>
            <input v-model="state.query.systemCode" placeholder="请输入系统编码" type="text"
                   @keyup.enter="handleSearch"/>
          </label>
          <label class="module-field">
            <span>系统名称</span>
            <input v-model="state.query.systemName" placeholder="请输入系统名称" type="text"
                   @keyup.enter="handleSearch"/>
          </label>
          <label class="module-field">
            <span>状态</span>
            <SystemSelectField v-model="state.query.status" :options="[{value:'',label:'全部'},{value:'0',label:'正常'},{value:'1',label:'停用'}]" placeholder="请选择" />
          </label>
          <label class="module-field">
            <span>系统类型</span>
            <SystemSelectField v-model="state.query.systemType" :options="[{value:'',label:'全部'},{value:'0',label:'系统管理'},{value:'1',label:'业务平台'}]" placeholder="请选择" />
          </label>
          <div class="module-actions">
            <button :disabled="state.loading.value" class="module-btn" data-button-name="查询" @click="handleSearch">
              {{ state.loading.value ? '查询中...' : '查询' }}
            </button>
            <button class="module-btn module-btn--create" data-button-name="新增" @click="handleOpenCreate">新增</button>
            <SystemMoreActions>
              <button class="module-btn module-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!state.rows.value.length" class="module-btn module-btn--warning" data-button-name="导出" @click="handleExport">
                导出
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="module-summary">
          <div>
            <p class="hk-eyebrow">系统模块总数</p>
            <h2 class="hk-card-title">{{ state.total.value }}</h2>
          </div>
          <p class="hk-card-desc">系统模块决定不同业务入口的名称、路由、排序及可使用资源范围。</p>
        </div>
        <p v-if="state.errorMessage.value" class="module-error">{{ state.errorMessage.value }}</p>

        <div v-if="state.hasRows.value" class="module-table-wrap">
          <table class="module-table">
            <thead>
            <tr>
              <th>系统编号</th>
              <th>系统编码</th>
              <th>系统名称</th>
              <th>系统类型</th>
              <th>图标</th>
              <th>路由路径</th>
              <th>显示顺序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header" />
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows.value" :key="row.systemId">
              <td>{{ row.systemId }}</td>
              <td>{{ row.systemCode }}</td>
              <td>{{ row.systemName }}</td>
              <td>{{ row.systemType === '0' ? '系统管理' : '业务平台' }}</td>
              <td>
                <span class="module-icon-cell">
                  <SystemIcon :value="row.icon || row.systemCode"/>
                </span>
              </td>
              <td>{{ row.path || '-' }}</td>
              <td>{{ row.orderNum }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="module-status">
                    {{ row.status === '0' ? '正常' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells" />
              <td>
                <div class="module-row-actions">
                  <button class="module-link" data-button-name="编辑" @click="handleOpenEdit(row.systemId || '')">编辑</button>
                  <button class="module-link module-link--danger" data-button-name="删除" @click="handleDelete(row)">删除</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading.value" class="module-empty">暂无系统模块数据</div>
        <SystemPagination
            v-model:page-num="state.query.pageNum"
            v-model:page-size="state.query.pageSize"
            :total="state.total.value"
            @change="state.fetchSystemModules"
        />
      </section>
    </div>

    <SystemModuleFormDialog
        :checked-keys="state.resourceCheckedKeys.value"
        :loading="state.saving.value"
        :menu-options="state.menuOptions.value"
        :model-value="state.formModel.value"
        :open="state.formOpen.value"
        :readonly-tree="Boolean(state.formModel.value.systemId)"
        :title="state.formTitle.value"
        @close="state.closeForm"
        @submit="handleSubmit"
    />
  </AppShell>
</template>

<style scoped>
.module-page {
  display: grid;
  gap: 20px;
}

.module-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.module-field {
  display: grid;
  gap: 8px;
}

.module-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.module-field input, .module-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 8px 10px;
  background: #fff;
}

.module-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.module-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 0;
  background: #16a34a;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.module-btn--create {
  background: #2563eb;
}

.module-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.module-btn--warning {
  background: #d97706;
}

.module-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.module-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.module-error {
  margin: 0 0 16px;
  padding: 12px 14px;
  border-radius: 8px;
  background: #fef2f2;
  color: #b91c1c;
}

.module-table-wrap {
  overflow: visible;
}

.module-table {
  width: 100%;
  border-collapse: collapse;
}

.module-table th, .module-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.module-table th {
  color: #475569;
  font-weight: 700;
}

.module-status {
  display: inline-flex;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.module-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.module-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.module-icon-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #0f172a;
}

.module-icon-cell :deep(.system-icon) {
  background: #ecfdf5;
  color: #15803d;
}

.module-row-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
}

.module-link {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
}

.module-link--danger {
  color: #dc2626;
}

.module-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}

@media (max-width: 760px) {
  .module-summary {
    flex-direction: column;
  }
}
</style>
