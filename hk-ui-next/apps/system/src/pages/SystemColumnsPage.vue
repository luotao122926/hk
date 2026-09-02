<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {computed, onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {COLUMN_DATA_TYPE_OPTIONS, showNotice} from '@hk/core'
import SystemColumnFormDialog from '../components/SystemColumnFormDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemColumns} from '../composables/useSystemColumns'

const service = getService('system')
const state = reactive(useSystemColumns())
const columnDataTypeLabels = new Map(COLUMN_DATA_TYPE_OPTIONS.map((option) => [option.value, option.label]))
const parentColumnOptions = computed(() => [
  {value: 0, label: '顶层节点'},
  ...state.columnOptions
      .filter((column) => !state.query.pageId || String(column.pageId) === String(state.query.pageId))
      .map((column) => ({value: column.columnId, label: `${column.columnName}（${column.columnCode}）`}))
])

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
    <div class="catalog-page">
      <section class="hk-panel">
        <div class="catalog-toolbar">
          <label class="catalog-field">
            <span>绑定页面</span>
            <SystemSelectField v-model="state.query.pageId" :options="state.pageOptions" option-label="pageName"
                               option-value="pageId" placeholder="请选择"/>
          </label>
          <label class="catalog-field">
            <span>列编码</span>
            <input v-model="state.query.columnCode" placeholder="请输入列编码" type="text" @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>父节点</span>
            <SystemSelectField v-model="state.query.parentId" :options="parentColumnOptions" placeholder="请选择"/>
          </label>
          <label class="catalog-field">
            <span>列名称</span>
            <input v-model="state.query.columnName" placeholder="请输入列名称" type="text" @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>数据类型</span>
            <SystemSelectField v-model="state.query.dataType" :options="COLUMN_DATA_TYPE_OPTIONS"
                               placeholder="请选择数据类型"/>
          </label>
          <label class="catalog-field">
            <span>数据来源</span>
            <SystemSelectField v-if="state.query.dataType === 'ENUM'" v-model="state.query.dataSource"
                               :options="state.enumDataSources" placeholder="请选择枚举缓存 Key"/>
            <input v-else v-model.trim="state.query.dataSource" placeholder="请输入数据来源" type="text"
                   @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>状态</span>
            <SystemSelectField v-model="state.query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                               placeholder="请选择"/>
          </label>
          <div class="catalog-actions">
            <button :disabled="state.loading" class="catalog-btn" data-button-name="查询" @click="search">
              {{ state.loading ? '查询中...' : '查询' }}
            </button>
            <button class="catalog-btn catalog-btn--create" data-button-name="新增" @click="state.openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button class="catalog-btn catalog-btn--plain" data-button-name="重置" @click="reset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="catalog-summary">
          <div>
            <p class="hk-eyebrow">列总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>

        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap">
          <table class="catalog-table">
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
                  <button class="catalog-link" data-button-name="编辑" @click="state.openEditForm(row.columnId || '')">
                    编辑
                  </button>
                  <button class="catalog-link catalog-link--danger" data-button-name="删除"
                          @click="remove(row.columnId || '', row.columnName)">删除
                  </button>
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
        :enum-data-sources="state.enumDataSources"
        :loading="state.saving"
        :model-value="state.formModel"
        :open="state.formOpen"
        :pages="state.pageOptions"
        :title="state.formTitle"
        @close="state.closeForm"
        @submit="state.submitForm"
    />
  </AppShell>
</template>

<style scoped>
.catalog-page {
  display: grid;
  gap: 20px;
}

.catalog-toolbar {
  display: flex;
  align-items: end;
  gap: 16px;
  flex-wrap: wrap;
}

.catalog-field {
  display: grid;
  gap: 8px;
  min-width: 180px;
}

.catalog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.catalog-field input, .catalog-field select {
  width: 100%;
  min-height: var(--system-control-height, 34px);
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 0 10px;
  font-size: 13px;
  background: white;
}

.catalog-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex: 1;
  flex-wrap: nowrap;
}

.catalog-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: var(--system-control-height, 34px);
  min-width: max-content;
  padding: 0 14px;
  border: none;
  border-radius: 8px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
  text-decoration: none;
  white-space: nowrap;
}

.catalog-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.catalog-btn--create {
  background: #0f766e;
}

.catalog-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.catalog-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.catalog-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.catalog-table-wrap {
  overflow: visible;
}

.catalog-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.catalog-table th, .catalog-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.catalog-table th {
  color: #475569;
  font-weight: 700;
}

.catalog-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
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
  gap: 8px;
  flex-wrap: nowrap;
}

.catalog-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.catalog-link--danger {
  color: #dc2626;
}

.catalog-empty {
  padding: 32px 0 12px;
  text-align: center;
  color: #64748b;
}

@media (max-width: 760px) {
  .catalog-toolbar {
    align-items: stretch;
  }

  .catalog-field {
    min-width: 100%;
  }

  .catalog-actions {
    justify-content: flex-end;
  }

  .catalog-table th, .catalog-table td {
    padding: 10px 8px;
    font-size: 12px;
  }
}
</style>

