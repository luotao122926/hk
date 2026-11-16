<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from 'ui'
import {runtimeEnv} from 'config/runtime'
import {onMounted} from 'vue'
import {showNotice} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
import ItemFamilyFormDialog from '../components/ItemFamilyFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useItemFamilies} from '../composables/useItemFamilies'

const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchItemFamilies, openCreateForm, openEditForm, submitForm, removeItemFamily, closeForm, resetFilters
} = useItemFamilies()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1;
  await fetchItemFamilies()
}

async function handleReset() {
  resetFilters();
  await fetchItemFamilies()
}

async function handleDelete(id: number, itemFamilyName: string) {
  if (await showNotice(`确认删除物料组“${itemFamilyName}”吗？`)) {
    await removeItemFamily(id)
  }
}

onMounted(fetchItemFamilies)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="item-family-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="item-family-page__header">
      <div><span>BASIC DATA</span>
        <h1>物料组管理</h1>
        <p>维护物料组资料、聚合层级和启用状态</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="item-family-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="itemFamily"
                              embedded
                              filename="物料组.xlsx" service-name="basic-data" update-support
                              @imported="fetchItemFamilies"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="item-family-results hk-panel basic-data-results system-standard-results-panel">
      <div class="item-family-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="item-family-table">
          <thead>
          <tr>
            <th data-column-code="itemFamilyCode">物料组编码</th>
            <th data-column-code="itemFamilyName">物料组名称</th>
            <th data-column-code="aggLevel">聚合层级</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="item-family-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.itemFamilyCode }}</td>
            <td>{{ row.itemFamilyName }}</td>
            <td>{{ row.aggLevel }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="item-family-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.itemFamilyName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="item-family-empty">正在加载物料组数据...</div>
        <div v-else-if="!hasRows" class="item-family-empty">暂无物料组数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchItemFamilies"/>
    </section>

    <ItemFamilyFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                             :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.item-family-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.item-family-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.item-family-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.item-family-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.item-family-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.item-family-filter-band, .item-family-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.item-family-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.item-family-filter-band label {
  flex: 0 1 180px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.item-family-filter-band input, .item-family-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.item-family-filter-band input:focus, .item-family-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.item-family-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}


.item-family-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.item-family-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}


.item-family-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.item-family-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.item-family-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.item-family-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .item-family-page {
    padding: 18px 12px;
  }

  .item-family-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .item-family-filter-band label {
    flex: 1 1 100%;
  }

  .item-family-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .item-family-results {
    min-height: 440px;
  }

}
</style>
