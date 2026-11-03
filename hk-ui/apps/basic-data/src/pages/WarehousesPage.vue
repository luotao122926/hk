<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, ref} from 'vue'
import {listOrganizationOptions, type OrganizationRow, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import WarehouseFormDialog from '../components/WarehouseFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useWarehouses} from '../composables/useWarehouses'

const organizations = ref<OrganizationRow[]>([])
const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchWarehouses, openCreateForm, openEditForm, submitForm, removeWarehouse, closeForm, resetFilters
} = useWarehouses()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function fetchOrganizations() {
  try {
    const response = await listOrganizationOptions()
    organizations.value = response.data || []
  } catch {
    organizations.value = []
  }
}

async function handleSearch() {
  query.pageNum = 1;
  await fetchWarehouses()
}

async function handleReset() {
  resetFilters();
  await fetchWarehouses()
}

async function handleDelete(id: number, warehouseName: string) {
  if (await showNotice(`确认删除仓库“${warehouseName}”吗？`)) {
    await removeWarehouse(id)
  }
}

onMounted(() => Promise.all([fetchWarehouses(), fetchOrganizations()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="warehouse-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="warehouse-page__header">
      <div><span>BASIC DATA</span>
        <h1>仓库管理</h1>
        <p>维护仓库、所属组织与地址资料</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="warehouse-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="warehouse" embedded
                              filename="仓库.xlsx" service-name="basic-data" update-support
                              @imported="fetchWarehouses"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="warehouse-results hk-panel basic-data-results system-standard-results-panel">
      <div class="warehouse-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="warehouse-table">
          <thead>
          <tr>
            <th data-column-code="warehouseCode">仓库代码</th>
            <th data-column-code="warehouseName">仓库名称</th>
            <th data-column-code="orgCode">组织代码</th>
            <th data-column-code="orgName">组织名称</th>
            <th data-column-code="warehouseAddress">仓库地址</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="warehouse-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.warehouseCode }}</td>
            <td>{{ row.warehouseName }}</td>
            <td>{{ row.orgCode }}</td>
            <td>{{ row.orgName }}</td>
            <td>{{ row.warehouseAddress || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="warehouse-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.warehouseName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="warehouse-empty">正在加载仓库数据...</div>
        <div v-else-if="!hasRows" class="warehouse-empty">暂无仓库数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchWarehouses"/>
    </section>

    <WarehouseFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                         :open="formOpen" :organizations="organizations" :title="formTitle"
                         @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.warehouse-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.warehouse-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.warehouse-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.warehouse-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.warehouse-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.warehouse-filter-band, .warehouse-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.warehouse-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.warehouse-filter-band label {
  flex: 0 1 180px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.warehouse-filter-band input, .warehouse-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.warehouse-filter-band input:focus, .warehouse-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.warehouse-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}


.warehouse-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.warehouse-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}


.warehouse-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.warehouse-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.warehouse-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.warehouse-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .warehouse-page {
    padding: 18px 12px;
  }

  .warehouse-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .warehouse-filter-band label {
    flex: 1 1 100%;
  }

  .warehouse-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .warehouse-results {
    min-height: 440px;
  }
}
</style>
