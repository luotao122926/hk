<script lang="ts" setup>
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import ProductionLineFormDialog from '../components/ProductionLineFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import {useProductionLines} from '../composables/useProductionLines'

const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchProductionLines, openCreateForm, openEditForm, submitForm, removeProductionLine, closeForm, resetFilters
} = useProductionLines()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1;
  await fetchProductionLines()
}

async function handleReset() {
  resetFilters();
  await fetchProductionLines()
}

async function handleDelete(id: number, lineName: string) {
  if (await showNotice(`确认删除产线“${lineName}”吗？`)) await removeProductionLine(id)
}

onMounted(fetchProductionLines)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="item-page basic-data-page">
    <header v-if="!props.embedded" class="item-page__header">
      <div><span>BASIC DATA</span>
        <h1>产线管理</h1>
        <p>维护产线与所属组织的基础资料</p></div>
      <button class="item-command item-command--primary" type="button" @click="openCreateForm">新增产线</button>
    </header>

    <section class="item-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>产线编码</span><input v-model.trim="query.lineCode" placeholder="请输入产线编码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>产线名称</span><input v-model.trim="query.lineName" placeholder="请输入产线名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>组织名称</span><input v-model.trim="query.orgName" placeholder="请输入组织名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="item-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="item-command item-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button" @click="handleSearch">
          {{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="item-command item-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="item-results hk-panel basic-data-results">
      <div class="item-results__summary"><strong>{{ total }}</strong><span>条产线记录</span></div>
      <p v-if="listError" class="item-results__error">{{ listError }}</p>
      <div class="item-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="item-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>产线编码</th>
            <th>产线名称</th>
            <th>组织ID</th>
            <th>组织名称</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="item-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.lineCode }}</td>
            <td>{{ row.lineName }}</td>
            <td>{{ row.orgId }}</td>
            <td>{{ row.orgName }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="item-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="item-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.lineName)">删除</button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="item-empty">正在加载产线数据...</div>
        <div v-else class="item-empty">暂无产线数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize"
                           :total="total" @change="fetchProductionLines"/>
    </section>

    <ProductionLineFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                              :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.item-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.item-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.item-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.item-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.item-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.item-filter-band, .item-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.item-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.item-filter-band label {
  flex: 0 1 190px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.item-filter-band input, .item-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.item-filter-band input:focus, .item-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.item-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.item-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.item-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.item-command--ghost {
  background: #fff;
  color: #334155;
}

.item-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.item-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.item-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.item-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.item-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.item-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.item-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.item-table th, .item-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.item-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.item-table__operation {
  width: 120px;
}

.item-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.item-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.item-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.item-row-actions {
  display: flex;
  gap: 12px;
  white-space: nowrap;
}

.item-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.item-row-actions button.is-danger {
  color: #dc2626;
}

.item-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .item-page {
    padding: 18px 12px;
  }

  .item-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .item-filter-band label {
    flex: 1 1 100%;
  }

  .item-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .item-results {
    min-height: 440px;
  }

  .item-table {
    min-width: 900px;
  }
}
</style>
