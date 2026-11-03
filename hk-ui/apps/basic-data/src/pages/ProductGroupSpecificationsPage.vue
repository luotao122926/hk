<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, ref} from 'vue'
import {listProductFamilyOptions, type ProductFamilyRow, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import ProductGroupSpecificationFormDialog from '../components/ProductGroupSpecificationFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useProductGroupSpecifications} from '../composables/useProductGroupSpecifications'

const productFamilyOptions = ref<ProductFamilyRow[]>([])
const {
  loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
  fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
} = useProductGroupSpecifications()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function fetchProductFamilyOptions() {
  try {
    const response = await listProductFamilyOptions()
    productFamilyOptions.value = response.data || []
  } catch {
    productFamilyOptions.value = []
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
  if (await showNotice(`确认删除“${productGroupName} / ${specification}”产品组规格吗？`)) {
    await removeRow(id)
  }
}

onMounted(() => Promise.all([fetchRows(), fetchProductFamilyOptions()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="group-specification-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="group-specification-page__header">
      <div><span>BASIC DATA</span>
        <h1>产品组规格</h1>
        <p>维护产品组的规格名称与规格数据</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="group-specification-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="productGroupSpecification"
                              embedded
                              filename="产品组规格.xlsx" service-name="basic-data" update-support
                              @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="group-specification-results hk-panel basic-data-results system-standard-results-panel">
      <div class="group-specification-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="group-specification-table">
          <thead>
          <tr>
            <th data-column-code="productGroupCode">产品组代码</th>
            <th data-column-code="productGroupName">产品组名称</th>
            <th data-column-code="specification">规格</th>
            <th data-column-code="specificationData">规格数据</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="group-specification-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.productGroupCode }}</td>
            <td>{{ row.productGroupName }}</td>
            <td>{{ row.specification }}</td>
            <td>{{ row.specificationData || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="group-specification-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.productGroupName, row.specification)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="group-specification-empty">正在加载产品组规格...</div>
        <div v-else-if="!hasRows" class="group-specification-empty">暂无产品组规格</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize"
                        :total="total" @change="fetchRows"/>
    </section>

    <ProductGroupSpecificationFormDialog :error-message="dialogError" :loading="saving"
                                         :model-value="formModel" :open="formOpen"
                                         :product-families="productFamilyOptions" :title="formTitle"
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


.group-specification-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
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
