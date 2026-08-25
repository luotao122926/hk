<script lang="ts" setup>
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import EquipmentFormDialog from '../components/EquipmentFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import {useEquipments} from '../composables/useEquipments'

const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchEquipments, openCreateForm, openEditForm, submitForm, removeEquipment, closeForm, resetFilters
} = useEquipments()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1
  await fetchEquipments()
}

async function handleReset() {
  resetFilters()
  await fetchEquipments()
}

async function handleDelete(id: number, equipmentName: string) {
  if (await showNotice(`确认删除设备“${equipmentName}”吗？`)) await removeEquipment(id)
}

onMounted(fetchEquipments)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="equipment-page basic-data-page">
    <header v-if="!props.embedded" class="equipment-page__header">
      <div><span>BASIC DATA</span>
        <h1>设备管理</h1>
        <p>维护设备代码、名称及到货时间</p></div>
      <button class="equipment-command equipment-command--primary" type="button" @click="openCreateForm">新增设备
      </button>
    </header>

    <section class="equipment-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>设备代码</span><input v-model.trim="query.equipmentCode" placeholder="请输入设备代码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>设备名称</span><input v-model.trim="query.equipmentName" placeholder="请输入设备名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="equipment-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="equipment-command equipment-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="equipment-command equipment-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="equipment-results hk-panel basic-data-results">
      <div class="equipment-results__summary"><strong>{{ total }}</strong><span>条设备记录</span></div>
      <p v-if="listError" class="equipment-results__error">{{ listError }}</p>
      <div class="equipment-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="equipment-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>设备代码</th>
            <th>设备名称</th>
            <th>到货时间</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="equipment-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.equipmentCode }}</td>
            <td>{{ row.equipmentName }}</td>
            <td>{{ formatDisplayTime(row.arrivalTime) || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="equipment-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="equipment-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.equipmentName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="equipment-empty">正在加载设备数据...</div>
        <div v-else class="equipment-empty">暂无设备数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                           @change="fetchEquipments"/>
    </section>

    <EquipmentFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                         :open="formOpen" :title="formTitle" @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.equipment-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.equipment-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.equipment-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.equipment-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.equipment-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.equipment-filter-band, .equipment-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.equipment-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.equipment-filter-band label {
  flex: 0 1 190px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.equipment-filter-band input, .equipment-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.equipment-filter-band input:focus, .equipment-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.equipment-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.equipment-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.equipment-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.equipment-command--ghost {
  background: #fff;
  color: #334155;
}

.equipment-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.equipment-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.equipment-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.equipment-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.equipment-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.equipment-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.equipment-table {
  width: 100%;
  min-width: 1000px;
  border-collapse: collapse;
  table-layout: fixed;
}

.equipment-table th, .equipment-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.equipment-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.equipment-table__operation {
  width: 120px;
}

.equipment-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.equipment-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.equipment-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.equipment-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.equipment-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.equipment-row-actions button.is-danger {
  color: #dc2626;
}

.equipment-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .equipment-page {
    padding: 18px 12px;
  }

  .equipment-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .equipment-filter-band label {
    flex: 1 1 100%;
  }

  .equipment-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
