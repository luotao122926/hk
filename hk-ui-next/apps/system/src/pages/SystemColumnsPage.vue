<script lang="ts" setup>
import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {COLUMN_DATA_TYPE_OPTIONS, showNotice} from '@hk/core'
import SystemColumnFormDialog from '../components/SystemColumnFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemColumns} from '../composables/useSystemColumns'

const service = getService('system')
const state = reactive(useSystemColumns())
const columnDataTypeLabels = new Map(COLUMN_DATA_TYPE_OPTIONS.map((option) => [option.value, option.label]))

function formatColumnDataType(dataType: string) {
  return columnDataTypeLabels.get(dataType as typeof COLUMN_DATA_TYPE_OPTIONS[number]['value']) || dataType || '-'
}

function formatParentColumn(parentId: string | number | undefined) {
  if (!parentId || String(parentId) === '0') return '顶层节点'
  return state.columnOptions.find((column) => String(column.columnId) === String(parentId))?.columnName || parentId
}

async function search() {
  state.query.pageNum = 1
  await state.fetchColumns()
}

async function reset() {
  state.resetFilters()
  await state.fetchColumns()
}

async function remove(id: string | number, name: string) {
  if (!await showNotice(`确认删除列“${name}”吗？`)) return
  try {
    await state.removeColumn(id)
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  await Promise.all([
    state.loadOptions(),
    state.fetchColumns()
  ])
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 列管理`"
            description="维护可绑定到页面的数据列定义。">
    <div class="catalog-page hk-page-content system-standard-page">
      <section class="hk-panel catalog-filter-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="state.loading" :query="state.query" @reset="reset" @search="search">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="state.openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="state.rows.length > 0"
                :query="state.query"
                business-type="column"
                embedded
                filename="列配置.xlsx"
                service-name="system"
                @imported="state.fetchColumns"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel catalog-results-panel system-standard-results-panel">
        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap system-table-layout-wrap">
          <table class="catalog-table system-table--managed">
            <thead>
            <tr>
              <th>列编码</th>
              <th>列编号</th>
              <th>列名称</th>
              <th>父节点</th>
              <th>数据类型</th>
              <th>数据来源</th>
              <th>来源参数</th>
              <th>绑定页面</th>
              <th>排序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.columnId">
              <td>{{ row.columnCode }}</td>
              <td>{{ row.columnId ?? '-' }}</td>
              <td>{{ row.columnName }}</td>
              <td>{{ formatParentColumn(row.parentId) }}</td>
              <td>{{ formatColumnDataType(row.dataType) }}</td>
              <td>{{ row.dataSource || '-' }}</td>
              <td>{{ row.dataSourceParams || '-' }}</td>
              <td>{{
                  state.pageOptions.find((page) => String(page.pageId) === String(row.pageId))?.pageName || row.pageId || '-'
                }}
              </td>
              <td>{{ row.orderNum ?? 0 }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="catalog-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
              </td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="catalog-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="state.openEditForm(row.columnId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger"
                                @click="remove(row.columnId || '', row.columnName)">删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading" class="catalog-empty">暂无列数据</div>
        <SystemPagination v-model:page-num="state.query.pageNum" v-model:page-size="state.query.pageSize"
                          :total="state.total" @change="state.fetchColumns"/>
      </section>
    </div>
    <SystemColumnFormDialog
        :columns="state.columnOptions"
        :columns-has-more="state.columnOptionsHasMore"
        :columns-loading-more="state.columnOptionsLoadingMore"
        :enum-data-sources="state.enumDataSources"
        :loading="state.saving"
        :model-value="state.formModel"
        :open="state.formOpen"
        :pages="state.pageOptions"
        :pages-has-more="state.pageOptionsHasMore"
        :pages-loading-more="state.pageOptionsLoadingMore"
        :title="state.formTitle"
        @close="state.closeForm"
        @submit="state.submitForm"
        @load-more-pages="state.loadMorePageOptions"
        @load-more-columns="state.loadMoreColumnOptions"
    />
  </AppShell>
</template>

<style scoped>
.catalog-page {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}

.catalog-results-panel {
  min-height: 0;
  flex: 1 1 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.catalog-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.catalog-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.catalog-table-wrap {
  min-height: 0;
  flex: 1 1 auto;
  overflow: auto;
}

.catalog-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.catalog-table th, .catalog-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.catalog-table th {
  color: #475569;
  font-weight: 700;
}

.catalog-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
  font-size: 12px;
  font-weight: 700;
}

.catalog-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.catalog-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.catalog-row-actions {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
}

.catalog-empty {
  padding: 28px 0 8px;
  text-align: center;
  color: #64748b;
}

</style>
