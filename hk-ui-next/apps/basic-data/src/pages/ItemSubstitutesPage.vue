<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {formatDisplayTime, type ItemRow, listItemOptions, showNotice} from '@hk/core'
import ItemSubstituteFormDialog from '../components/ItemSubstituteFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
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
  <main :class="{'is-embedded': props.embedded}" class="substitute-page basic-data-page">
    <header v-if="!props.embedded" class="substitute-page__header">
      <div><span>BASIC DATA</span>
        <h1>物料替代料</h1>
        <p>维护物料与替代料的生效关系</p></div>
      <button class="substitute-command substitute-command--primary" type="button" @click="openCreateForm">
        新增替代关系
      </button>
    </header>

    <section class="substitute-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>物料代码</span><input v-model.trim="query.itemCode" placeholder="请输入物料代码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>物料名称</span><input v-model.trim="query.itemName" placeholder="请输入物料名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>替代料代码</span><input v-model.trim="query.substituteItemCode" placeholder="请输入替代料代码"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>替代料名称</span><input v-model.trim="query.substituteItemName" placeholder="请输入替代料名称"
                                           @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="substitute-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="substitute-command substitute-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="substitute-command substitute-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="substitute-results hk-panel basic-data-results">
      <div class="substitute-results__summary"><strong>{{ total }}</strong><span>条替代关系</span></div>
      <p v-if="listError" class="substitute-results__error">{{ listError }}</p>
      <div class="substitute-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="substitute-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>物料代码</th>
            <th>物料名称</th>
            <th>替代料代码</th>
            <th>替代料名称</th>
            <th>生效时间</th>
            <th>状态</th>
            <th>创建时间</th>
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
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button"
                        @click="handleDelete(row.id || 0, row.itemName, row.substituteItemName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="substitute-empty">正在加载物料替代料...</div>
        <div v-else class="substitute-empty">暂无物料替代料</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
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

.substitute-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.substitute-results__summary strong {
  color: #0f172a;
  font-size: 20px;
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
