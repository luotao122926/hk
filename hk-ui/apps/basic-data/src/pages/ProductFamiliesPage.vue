<script lang="ts" setup>
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import ProductFamilyFormDialog from '../components/ProductFamilyFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useProductFamilies} from '../composables/useProductFamilies'

const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchProductFamilies, openCreateForm, openEditForm, submitForm, removeProductFamily, closeForm, resetFilters
} = useProductFamilies()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1;
  await fetchProductFamilies()
}

async function handleReset() {
  resetFilters();
  await fetchProductFamilies()
}

async function handleDelete(id: number, productFamilyName: string) {
  if (await showNotice(`确认删除产品组“${productFamilyName}”吗？`)) {
    await removeProductFamily(id)
  }
}

onMounted(fetchProductFamilies)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="product-family-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="product-family-page__header">
      <div><span>BASIC DATA</span>
        <h1>产品组管理</h1>
        <p>维护产品组资料、聚合层级和启用状态</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="product-family-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="productFamily"
                              embedded
                              filename="产品组.xlsx" service-name="basic-data" update-support
                              @imported="fetchProductFamilies"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="product-family-results hk-panel basic-data-results system-standard-results-panel">
      <div class="product-family-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="product-family-table">
          <thead>
          <tr>
            <th data-column-code="productFamilyCode">产品组编码</th>
            <th data-column-code="productFamilyName">产品组名称</th>
            <th data-column-code="aggLevel">聚合层级</th>
            <th data-column-code="enabledFlag">是否启用</th>
            <th data-column-code="status">状态</th>
            <th data-column-code="createTime">创建时间</th>
            <th class="product-family-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.productFamilyCode }}</td>
            <td>{{ row.productFamilyName }}</td>
            <td>{{ row.aggLevel }}</td>
            <td><span :class="row.enabledFlag === '是' ? 'is-enabled' : 'is-disabled'"
                      class="product-family-status">{{ row.enabledFlag === '是' ? '已启用' : '未启用' }}</span></td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="product-family-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.productFamilyName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="product-family-empty">正在加载产品组数据...</div>
        <div v-else-if="!hasRows" class="product-family-empty">暂无产品组数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchProductFamilies"/>
    </section>

    <ProductFamilyFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                             :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.product-family-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.product-family-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.product-family-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.product-family-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.product-family-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.product-family-filter-band, .product-family-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.product-family-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.product-family-filter-band label {
  flex: 0 1 180px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.product-family-filter-band input, .product-family-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.product-family-filter-band input:focus, .product-family-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.product-family-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}


.product-family-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.product-family-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}


.product-family-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.product-family-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.product-family-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.product-family-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .product-family-page {
    padding: 18px 12px;
  }

  .product-family-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .product-family-filter-band label {
    flex: 1 1 100%;
  }

  .product-family-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .product-family-results {
    min-height: 440px;
  }

}
</style>
