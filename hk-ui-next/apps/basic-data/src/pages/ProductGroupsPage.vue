<script lang="ts" setup>
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import ProductGroupFormDialog from '../components/ProductGroupFormDialog.vue'
import BasicDataBooleanSelect from '../components/BasicDataBooleanSelect.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import {useProductGroups} from '../composables/useProductGroups'

const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchProductGroups, openCreateForm, openEditForm, submitForm, removeProductGroup, closeForm, resetFilters
} = useProductGroups()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1;
  await fetchProductGroups()
}

async function handleReset() {
  resetFilters();
  await fetchProductGroups()
}

async function handleDelete(id: number, productGroupName: string) {
  if (await showNotice(`确认删除产品组“${productGroupName}”吗？`)) await removeProductGroup(id)
}

onMounted(fetchProductGroups)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="product-group-page basic-data-page">
    <header v-if="!props.embedded" class="product-group-page__header">
      <div><span>BASIC DATA</span>
        <h1>产品组管理</h1>
        <p>维护产品组资料与自定义规格策略</p></div>
      <button class="product-group-command product-group-command--primary" type="button" @click="openCreateForm">
        新增产品组
      </button>
    </header>

    <section class="product-group-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>产品组代码</span><input v-model.trim="query.productGroupCode" placeholder="请输入产品组代码"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>产品组名称</span><input v-model.trim="query.productGroupName" placeholder="请输入产品组名称"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>自定义规格</span><BasicDataBooleanSelect v-model="query.customSpecEnabled"
                                                                                     false-label="未启用"
                                                                                     true-label="已启用"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="product-group-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="product-group-command product-group-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="product-group-command product-group-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="product-group-results hk-panel basic-data-results">
      <div class="product-group-results__summary"><strong>{{ total }}</strong><span>条产品组记录</span></div>
      <p v-if="listError" class="product-group-results__error">{{ listError }}</p>
      <div class="product-group-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="product-group-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>产品组代码</th>
            <th>产品组名称</th>
            <th>自定义规格</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="product-group-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.productGroupCode }}</td>
            <td>{{ row.productGroupName }}</td>
            <td><span :class="row.customSpecEnabled === '1' ? 'is-enabled' : 'is-disabled'"
                      class="product-group-status">{{ row.customSpecEnabled === '1' ? '已启用' : '未启用' }}</span></td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="product-group-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="product-group-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.productGroupName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="product-group-empty">正在加载产品组数据...</div>
        <div v-else class="product-group-empty">暂无产品组数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                           @change="fetchProductGroups"/>
    </section>

    <ProductGroupFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                            :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.product-group-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.product-group-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.product-group-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.product-group-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.product-group-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.product-group-filter-band, .product-group-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.product-group-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.product-group-filter-band label {
  flex: 0 1 180px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.product-group-filter-band input, .product-group-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.product-group-filter-band input:focus, .product-group-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.product-group-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.product-group-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.product-group-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.product-group-command--ghost {
  background: #fff;
  color: #334155;
}

.product-group-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.product-group-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.product-group-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.product-group-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.product-group-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.product-group-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.product-group-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.product-group-table th, .product-group-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.product-group-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.product-group-table__operation {
  width: 110px;
}

.product-group-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.product-group-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.product-group-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.product-group-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.product-group-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.product-group-row-actions button.is-danger {
  color: #dc2626;
}

.product-group-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .product-group-page {
    padding: 18px 12px;
  }

  .product-group-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .product-group-filter-band label {
    flex: 1 1 100%;
  }

  .product-group-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .product-group-results {
    min-height: 440px;
  }

  .product-group-table {
    min-width: 860px;
  }
}
</style>
