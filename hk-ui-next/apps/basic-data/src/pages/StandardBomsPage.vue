<script lang="ts" setup>
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import BomFormDialog from '../components/BomFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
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
  if (await showNotice(`确认删除“${parentName} / ${materialName}”BOM数据吗？`)) await removeRow(id)
}

onMounted(fetchRows)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="bom-page basic-data-page">
    <header v-if="!props.embedded" class="bom-page__header">
      <div><span>BASIC DATA</span>
        <h1>标准BOM数据</h1>
        <p>维护父件与物料之间的标准用量关系</p></div>
      <button class="bom-command bom-command--primary" type="button" @click="openCreateForm">新增BOM</button>
    </header>

    <section class="bom-filter-band hk-panel basic-data-toolbar">
      <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
        <template #actions>
          <button class="bom-command bom-command--primary basic-data-command basic-data-command--primary"
                  data-button-name="新增" type="button" @click="openCreateForm">新增
          </button>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="bom-results hk-panel basic-data-results">
      <div class="bom-results__summary"><strong>{{ total }}</strong><span>条标准BOM数据</span></div>
      <p v-if="listError" class="bom-results__error">{{ listError }}</p>
      <div class="bom-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="bom-table">
          <thead>
          <tr>
            <th data-column-code="id">ID</th>
            <th data-column-code="parentMaterialCode">父件编码</th>
            <th data-column-code="parentMaterialName">父件名称</th>
            <th data-column-code="materialCode">物料编码</th>
            <th data-column-code="materialName">物料名称</th>
            <th data-column-code="quantity">数量</th>
            <th data-column-code="virtualPart">虚拟件</th>
            <th data-column-code="version">版本号</th>
            <th data-column-code="status">状态</th>
            <th data-column-code="createTime">创建时间</th>
            <th class="bom-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.parentMaterialCode }}</td>
            <td>{{ row.parentMaterialName }}</td>
            <td>{{ row.materialCode }}</td>
            <td>{{ row.materialName }}</td>
            <td>{{ row.quantity }}</td>
            <td>{{ row.virtualPart === '1' ? '是' : '否' }}</td>
            <td>{{ row.version }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'" class="bom-status">
              {{ row.status === '0' ? '启用' : '停用' }}
            </span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="bom-row-actions basic-data-row-actions">
                <button data-button-name="编辑" type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" data-button-name="删除" type="button"
                        @click="handleDelete(row.id || 0, row.parentMaterialName, row.materialName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="bom-empty">正在加载标准BOM数据...</div>
        <div v-else class="bom-empty">暂无标准BOM数据</div>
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

.bom-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  color: #64748b;
  font-size: 13px;
}

.bom-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.bom-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
}

.bom-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.bom-table {
  width: 100%;
  min-width: 1420px;
  border-collapse: collapse;
  table-layout: fixed;
}

.bom-table th, .bom-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.bom-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.bom-table__operation {
  width: 110px;
}

.bom-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.bom-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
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

.bom-row-actions {
  display: flex;
  gap: 12px;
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
