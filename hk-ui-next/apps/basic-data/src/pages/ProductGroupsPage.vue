<script lang="ts" setup>
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import ProductGroupFormDialog from '../components/ProductGroupFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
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
  if (await showNotice(`确认删除产品组“${productGroupName}”吗？`)) {
    await removeProductGroup(id)
  }
}

onMounted(fetchProductGroups)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="product-group-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="product-group-page__header">
      <div><span>BASIC DATA</span>
        <h1>产品组管理</h1>
        <p>维护产品组资料与自定义规格策略</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="product-group-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="productGroup"
                              embedded
                              filename="产品组.xlsx" service-name="basic-data" update-support @imported="fetchProductGroups"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="product-group-results hk-panel basic-data-results system-standard-results-panel">
      <div class="product-group-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="product-group-table">
          <thead>
          <tr>
            <th data-column-code="id">ID</th>
            <th data-column-code="productGroupCode">产品组代码</th>
            <th data-column-code="productGroupName">产品组名称</th>
            <th data-column-code="customSpecEnabled">自定义规格</th>
            <th data-column-code="status">状态</th>
            <th data-column-code="createTime">创建时间</th>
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
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑</SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                        @click="handleDelete(row.id || 0, row.productGroupName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="product-group-empty">正在加载产品组数据...</div>
        <div v-else-if="!hasRows" class="product-group-empty">暂无产品组数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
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





.product-group-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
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

}
</style>
