<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted} from 'vue'
import {showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import BomFormDialog from '../components/BomFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useBoms} from '../composables/useBoms'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
  fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
} = useBoms()

async function handleSearch() {
  query.pageNum = 1
  await fetchRows()
}

async function handleReset() {
  resetFilters()
  await fetchRows()
}

async function handleDelete(id: number, parentName: string, materialName: string) {
  if (await showNotice(`确认删除“${parentName} / ${materialName}”BOM数据吗？`)) {
    await removeRow(id)
  }
}

onMounted(fetchRows)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="bom-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="bom-page__header">
      <div><span>BASIC DATA</span>
        <h1>标准BOM数据</h1>
        <p>维护父件与物料之间的标准用量关系</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="bom-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="bom" embedded
                              filename="标准BOM数据.xlsx" service-name="basic-data" update-support
                              @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="bom-results hk-panel basic-data-results system-standard-results-panel">
      <div class="bom-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="bom-table">
          <thead>
          <tr>
            <th data-column-code="parentMaterialCode">父件编码</th>
            <th data-column-code="parentMaterialName">父件名称</th>
            <th data-column-code="materialCode">物料编码</th>
            <th data-column-code="materialName">物料名称</th>
            <th data-column-code="quantity">数量</th>
            <th data-column-code="version">版本号</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="bom-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.parentMaterialCode }}</td>
            <td>{{ row.parentMaterialName }}</td>
            <td>{{ row.materialCode }}</td>
            <td>{{ row.materialName }}</td>
            <td>{{ row.quantity }}</td>
            <td>{{ row.version }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'" class="bom-status">
              {{ row.status === '0' ? '启用' : '停用' }}
            </span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.parentMaterialName, row.materialName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="bom-empty">正在加载标准BOM数据...</div>
        <div v-else-if="!hasRows" class="bom-empty">暂无标准BOM数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>

    <BomFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel" :open="formOpen"
                   :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.bom-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.bom-page__header, .bom-filter-band, .bom-results {
  max-width: 1440px;
  margin-inline: auto;
}

.bom-page__header {
  margin-bottom: 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.bom-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.bom-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.bom-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.bom-filter-band, .bom-results {
  border: 1px solid #dbe4ee;
  background: #fff;
}

.bom-filter-band {
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.bom-results {
  min-height: 520px;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.bom-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
}


.bom-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.bom-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.bom-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.bom-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
}

@media (max-width: 720px) {
  .bom-page {
    padding: 18px 12px;
  }

  .bom-page__header {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
