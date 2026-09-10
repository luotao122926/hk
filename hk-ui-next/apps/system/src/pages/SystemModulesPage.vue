<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {showNotice, type SystemModuleRow} from '@hk/core'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemModuleFormDialog from '../components/SystemModuleFormDialog.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemButton from '../components/SystemButton.vue'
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

onMounted(state.fetchSystemModules)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 系统模块管理`"
      description="维护平台系统模块、访问入口、展示顺序与资源授权范围。"
  >
    <div class="module-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="state.loading.value" :query="state.query"
                               @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="handleOpenCreate">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="state.rows.value.length > 0"
                :query="state.query"
                business-type="system"
                embedded
                filename="系统模块.xlsx"
                service-name="system"
                @imported="state.fetchSystemModules"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="module-summary">
          <div>
            <p class="hk-eyebrow">系统模块总数</p>
            <h2 class="hk-card-title">{{ state.total.value }}</h2>
          </div>
        </div>
        <p v-if="state.errorMessage.value" class="module-error">{{ state.errorMessage.value }}</p>

        <div v-if="state.hasRows.value" class="module-table-wrap system-table-layout-wrap">
          <table class="module-table system-table--managed">
            <thead>
            <tr>
              <th data-column-code="systemId">系统编号</th>
              <th data-column-code="systemCode">系统编码</th>
              <th data-column-code="systemName">系统名称</th>
              <th data-column-code="systemType">系统类型</th>
              <th data-column-code="icon">图标</th>
              <th data-column-code="path">路由路径</th>
              <th data-column-code="orderNum">显示顺序</th>
              <th data-column-code="status">状态</th>
              <SystemAuditTableColumns mode="header"/>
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
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="module-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="handleOpenEdit(row.systemId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row)">删除</SystemButton>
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
        :error-message="state.formErrorMessage.value"
        :loading="state.saving.value"
        :menu-options="state.menuOptions.value"
        :model-value="state.formModel.value"
        :open="state.formOpen.value"
        :title="state.formTitle.value"
        @close="state.closeForm"
        @submit="handleSubmit"
    />
  </AppShell>
</template>

<style scoped>
.module-page {
  display: grid;
  gap: 12px;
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
  gap: 6px;
  color: #0f172a;
}

.module-icon-cell :deep(.system-icon) {
  background: #ecfdf5;
  color: #15803d;
}

.module-row-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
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
