<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {formatDisplayTime, type ItemRow, listItemOptions, showNotice} from '@hk/core'
import {SystemButton} from '@hk/ui'
import ItemSubstituteFormDialog from '../components/ItemSubstituteFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useItemSubstitutes} from '../composables/useItemSubstitutes'

const itemOptions = ref<ItemRow[]>([])
const {
  loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
  fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
} = useItemSubstitutes()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function fetchItemOptions() {
  try {
    const response = await listItemOptions()
    itemOptions.value = response.data || []
  } catch {
    itemOptions.value = []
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

async function handleDelete(id: number, itemName: string, substituteItemName: string) {
  if (await showNotice(`确认删除“${itemName} → ${substituteItemName}”替代关系吗？`)) await removeRow(id)
}

onMounted(() => Promise.all([fetchRows(), fetchItemOptions()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="substitute-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="substitute-page__header">
      <div><span>BASIC DATA</span>
        <h1>物料替代料</h1>
        <p>维护物料与替代料的生效关系</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="substitute-filter-band hk-panel basic-data-toolbar">
      <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="itemSubstitute"
                              embedded
                              filename="物料替代料.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="substitute-results hk-panel basic-data-results">
      <p v-if="listError" class="substitute-results__error">{{ listError }}</p>
      <div class="substitute-table-wrap basic-data-table-wrap">
        <table class="substitute-table">
          <thead>
          <tr>
            <th data-column-code="id">ID</th>
            <th data-column-code="itemCode">物料代码</th>
            <th data-column-code="itemName">物料名称</th>
            <th data-column-code="substituteItemCode">替代料代码</th>
            <th data-column-code="substituteItemName">替代料名称</th>
            <th data-column-code="effectiveTime">生效时间</th>
            <th data-column-code="status">状态</th>
            <th data-column-code="createTime">创建时间</th>
            <th class="substitute-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.itemCode }}</td>
            <td>{{ row.itemName }}</td>
            <td>{{ row.substituteItemCode }}</td>
            <td>{{ row.substituteItemName }}</td>
            <td>{{ formatDisplayTime(row.effectiveTime) || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="substitute-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="substitute-row-actions basic-data-row-actions">
                <button data-button-name="编辑" type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" data-button-name="删除" type="button"
                        @click="handleDelete(row.id || 0, row.itemName, row.substituteItemName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="substitute-empty">正在加载物料替代料...</div>
        <div v-else-if="!hasRows" class="substitute-empty">暂无物料替代料</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>

    <ItemSubstituteFormDialog :error-message="dialogError" :items="itemOptions" :loading="saving"
                              :model-value="formModel" :open="formOpen" :title="formTitle"
                              @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.substitute-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.substitute-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.substitute-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.substitute-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.substitute-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.substitute-filter-band, .substitute-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.substitute-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.substitute-filter-band label {
  flex: 0 1 165px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.substitute-filter-band input, .substitute-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.substitute-filter-band input:focus, .substitute-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.substitute-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.substitute-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.substitute-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.substitute-command--ghost {
  background: #fff;
  color: #334155;
}

.substitute-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.substitute-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.substitute-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.substitute-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.substitute-table {
  width: 100%;
  min-width: 1180px;
  border-collapse: collapse;
  table-layout: fixed;
}

.substitute-table th, .substitute-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.substitute-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.substitute-table__operation {
  width: 110px;
}

.substitute-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.substitute-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.substitute-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.substitute-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.substitute-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.substitute-row-actions button.is-danger {
  color: #dc2626;
}

.substitute-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .substitute-page {
    padding: 18px 12px;
  }

  .substitute-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .substitute-filter-band label {
    flex: 1 1 100%;
  }

  .substitute-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
