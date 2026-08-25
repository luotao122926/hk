<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {formatDisplayTime, listProductGroupOptions, type ProductGroupRow, showNotice} from '@hk/core'
import ProductGroupSpecificationFormDialog from '../components/ProductGroupSpecificationFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import {useProductGroupSpecifications} from '../composables/useProductGroupSpecifications'

const productGroupOptions = ref<ProductGroupRow[]>([])
const {
  loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
  fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
} = useProductGroupSpecifications()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function fetchProductGroupOptions() {
  try {
    const response = await listProductGroupOptions()
    productGroupOptions.value = response.data || []
  } catch {
    productGroupOptions.value = []
  }
}

async function handleSearch() {
  query.pageNum = 1
  await fetchRows()
}

async function handleReset() {
  resetFilters()
  await fetchRows()
}

async function handleDelete(id: number, productGroupName: string, specification: string) {
  if (await showNotice(`确认删除“${productGroupName} / ${specification}”产品组规格吗？`)) await removeRow(id)
}

onMounted(() => Promise.all([fetchRows(), fetchProductGroupOptions()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="group-specification-page basic-data-page">
    <header v-if="!props.embedded" class="group-specification-page__header">
      <div><span>BASIC DATA</span>
        <h1>产品组规格</h1>
        <p>维护产品组的规格名称与规格数据</p></div>
      <button class="group-specification-command group-specification-command--primary" type="button"
              @click="openCreateForm">新增产品组规格
      </button>
    </header>

    <section class="group-specification-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>产品组代码</span><input v-model.trim="query.productGroupCode" placeholder="请输入产品组代码"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>产品组名称</span><input v-model.trim="query.productGroupName" placeholder="请输入产品组名称"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>规格</span><input v-model.trim="query.specification" placeholder="请输入规格"
                                     @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="group-specification-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="group-specification-command group-specification-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button" @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="group-specification-command group-specification-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="group-specification-results hk-panel basic-data-results">
      <div class="group-specification-results__summary"><strong>{{ total }}</strong><span>条产品组规格</span></div>
      <p v-if="listError" class="group-specification-results__error">{{ listError }}</p>
      <div class="group-specification-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="group-specification-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>产品组代码</th>
            <th>产品组名称</th>
            <th>规格</th>
            <th>规格数据</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="group-specification-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.productGroupCode }}</td>
            <td>{{ row.productGroupName }}</td>
            <td>{{ row.specification }}</td>
            <td>{{ row.specificationData || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="group-specification-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="group-specification-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button"
                        @click="handleDelete(row.id || 0, row.productGroupName, row.specification)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="group-specification-empty">正在加载产品组规格...</div>
        <div v-else class="group-specification-empty">暂无产品组规格</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize"
                           :total="total" @change="fetchRows"/>
    </section>

    <ProductGroupSpecificationFormDialog :error-message="dialogError" :loading="saving"
                                         :model-value="formModel" :open="formOpen"
                                         :product-groups="productGroupOptions" :title="formTitle"
                                         @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.group-specification-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.group-specification-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.group-specification-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.group-specification-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.group-specification-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.group-specification-filter-band, .group-specification-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.group-specification-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.group-specification-filter-band label {
  flex: 0 1 165px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.group-specification-filter-band input, .group-specification-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.group-specification-filter-band input:focus, .group-specification-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.group-specification-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.group-specification-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.group-specification-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.group-specification-command--ghost {
  background: #fff;
  color: #334155;
}

.group-specification-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.group-specification-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.group-specification-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.group-specification-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.group-specification-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.group-specification-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.group-specification-table {
  width: 100%;
  min-width: 1050px;
  border-collapse: collapse;
  table-layout: fixed;
}

.group-specification-table th, .group-specification-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.group-specification-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.group-specification-table__operation {
  width: 110px;
}

.group-specification-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.group-specification-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.group-specification-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.group-specification-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.group-specification-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.group-specification-row-actions button.is-danger {
  color: #dc2626;
}

.group-specification-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .group-specification-page {
    padding: 18px 12px;
  }

  .group-specification-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .group-specification-filter-band label {
    flex: 1 1 100%;
  }

  .group-specification-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
