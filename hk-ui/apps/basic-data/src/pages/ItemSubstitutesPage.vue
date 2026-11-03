<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, ref} from 'vue'
import {formatDisplayTime, type ItemRow, listItemOptions, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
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
  if (await showNotice(`确认删除“${itemName} → ${substituteItemName}”替代关系吗？`)) {
    await removeRow(id)
  }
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

    <section class="substitute-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="itemSubstitute"
                              embedded
                              filename="物料替代料.xlsx" service-name="basic-data" update-support
                              @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="substitute-results hk-panel basic-data-results system-standard-results-panel">
      <div class="substitute-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="substitute-table">
          <thead>
          <tr>
            <th data-column-code="primaryItemCode">物料代码</th>
            <th data-column-code="primaryItemName">物料名称</th>
            <th data-column-code="substituteItemCode">替代料代码</th>
            <th data-column-code="substituteItemName">替代料名称</th>
            <th data-column-code="effectiveFrom">生效时间</th>
            <th data-column-code="effectiveTo">失效日期</th>
            <th data-column-code="altPriority">优先序</th>
            <th data-column-code="drawQty">用量比例</th>
            <th data-column-code="dmdUsageRule">需求用法</th>
            <th data-column-code="subExtraCost">替代附加成本</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="substitute-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.primaryItemCode }}</td>
            <td>{{ row.primaryItemName || row.primaryItemCode }}</td>
            <td>{{ row.substituteItemCode }}</td>
            <td>{{ row.substituteItemName }}</td>
            <td>{{ formatDisplayTime(row.effectiveFrom) || '-' }}</td>
            <td>{{ formatDisplayTime(row.effectiveTo) || '-' }}</td>
            <td>{{ row.altPriority }}</td>
            <td>{{ row.drawQty }}</td>
            <td>{{ row.dmdUsageRule || '-' }}</td>
            <td>{{ row.subExtraCost ?? '-' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="substitute-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.primaryItemName || row.primaryItemCode, row.substituteItemName || row.substituteItemCode)">
                  删除
                </SystemButton>
              </SystemRowActions>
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
