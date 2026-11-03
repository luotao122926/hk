<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import EquipmentFormDialog from '../components/EquipmentFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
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
  if (await showNotice(`确认删除设备“${equipmentName}”吗？`)) {
    await removeEquipment(id)
  }
}

onMounted(fetchEquipments)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="equipment-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="equipment-page__header">
      <div><span>BASIC DATA</span>
        <h1>设备管理</h1>
        <p>维护设备代码、名称及到货时间</p></div>
      <SystemButton variant="primary" @click="openCreateForm">新增</SystemButton>
    </header>

    <section class="equipment-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="equipment" embedded
                              filename="设备.xlsx" service-name="basic-data" update-support
                              @imported="fetchEquipments"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="equipment-results hk-panel basic-data-results system-standard-results-panel">
      <div class="equipment-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="equipment-table">
          <thead>
          <tr>
            <th data-column-code="equipmentCode">设备代码</th>
            <th data-column-code="equipmentName">设备名称</th>
            <th data-column-code="arrivalTime">到货时间</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="equipment-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.equipmentCode }}</td>
            <td>{{ row.equipmentName }}</td>
            <td>{{ formatDisplayTime(row.arrivalTime) || '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="equipment-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.equipmentName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="equipment-empty">正在加载设备数据...</div>
        <div v-else-if="!hasRows" class="equipment-empty">暂无设备数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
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


.equipment-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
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
