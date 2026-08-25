<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {formatDisplayTime, listOrganizationOptions, type OrganizationRow, showNotice} from '@hk/core'
import WarehouseFormDialog from '../components/WarehouseFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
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
  if (await showNotice(`确认删除仓库“${warehouseName}”吗？`)) await removeWarehouse(id)
}

onMounted(() => Promise.all([fetchWarehouses(), fetchOrganizations()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="warehouse-page basic-data-page">
    <header v-if="!props.embedded" class="warehouse-page__header">
      <div><span>BASIC DATA</span>
        <h1>仓库管理</h1>
        <p>维护仓库、所属组织与地址资料</p></div>
      <button class="warehouse-command warehouse-command--primary" type="button" @click="openCreateForm">新增仓库
      </button>
    </header>

    <section class="warehouse-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>仓库代码</span><input v-model.trim="query.warehouseCode" placeholder="请输入仓库代码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>仓库名称</span><input v-model.trim="query.warehouseName" placeholder="请输入仓库名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>组织名称</span><input v-model.trim="query.orgName" placeholder="请输入组织名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="warehouse-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="warehouse-command warehouse-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="warehouse-command warehouse-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="warehouse-results hk-panel basic-data-results">
      <div class="warehouse-results__summary"><strong>{{ total }}</strong><span>条仓库记录</span></div>
      <p v-if="listError" class="warehouse-results__error">{{ listError }}</p>
      <div class="warehouse-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="warehouse-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>仓库代码</th>
            <th>仓库名称</th>
            <th>组织代码</th>
            <th>组织名称</th>
            <th>仓库地址</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="warehouse-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.warehouseCode }}</td>
            <td>{{ row.warehouseName }}</td>
            <td>{{ row.orgCode }}</td>
            <td>{{ row.orgName }}</td>
            <td>{{ row.warehouseAddress || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="warehouse-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="warehouse-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.warehouseName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="warehouse-empty">正在加载仓库数据...</div>
        <div v-else class="warehouse-empty">暂无仓库数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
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

.warehouse-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.warehouse-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.warehouse-command--ghost {
  background: #fff;
  color: #334155;
}

.warehouse-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.warehouse-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.warehouse-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.warehouse-results__summary strong {
  color: #0f172a;
  font-size: 20px;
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

.warehouse-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.warehouse-table {
  width: 100%;
  min-width: 1180px;
  border-collapse: collapse;
  table-layout: fixed;
}

.warehouse-table th, .warehouse-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.warehouse-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.warehouse-table__operation {
  width: 110px;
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

.warehouse-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.warehouse-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.warehouse-row-actions button.is-danger {
  color: #dc2626;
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
