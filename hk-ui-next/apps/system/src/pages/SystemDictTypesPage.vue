<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {RouterLink} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {type DictTypeRow, exportCsv, formatDisplayTime, showNotice} from '@hk/core'
import SystemDateRangeField from '../components/SystemDateRangeField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemDictTypeFormDialog from '../components/SystemDictTypeFormDialog.vue'
import {useSystemDictTypes} from '../composables/useSystemDictTypes'

const service = getService('system')
const {
  loading,
  saving,
  refreshing,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  fetchDictTypes,
  openCreateForm,
  openEditForm,
  submitForm,
  removeDictType,
  refreshCache,
  closeForm,
  resetFilters
} = useSystemDictTypes()

async function handleSearch() {
  query.pageNum = 1
  await fetchDictTypes()
}

async function handleReset() {
  resetFilters()
  await fetchDictTypes()
}

async function handleDelete(dictId: string | number) {
  if (!await showNotice(`确认删除字典类型 ${dictId} 吗？`)) {
    return
  }
  try {
    await removeDictType(dictId)
  } catch (error) {
    console.error(error)
  }
}

async function handleRefreshCache() {
  try {
    await refreshCache()
  } catch (error) {
    console.error(error)
  }
}

function handleExport() {
  exportCsv<DictTypeRow>('system-dict-types.csv', [
    {label: '字典编号', value: 'dictId'},
    {label: '字典名称', value: 'dictName'},
    {label: '字典类型', value: 'dictType'},
    {label: '状态', value: (row) => (row.status === '0' ? '启用' : '停用')},
    {label: '备注', value: 'remark'},
    {label: '创建时间', value: (row) => formatDisplayTime(row.createTime)}
  ], rows.value)
}

onMounted(fetchDictTypes)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 字典类型`"
      description="字典类型管理已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、增删改、缓存刷新、导出以及进入数据项维护。"
  >
    <div class="dict-page">
      <section class="hk-panel">
        <div class="dict-toolbar">
          <label class="dict-field">
            <span>字典名称</span>
            <input v-model="query.dictName" placeholder="请输入字典名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="dict-field">
            <span>字典类型</span>
            <input v-model="query.dictType" placeholder="请输入字典类型" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="dict-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                               placeholder="请选择"/>
          </label>
          <SystemDateRangeField v-model:end="query.endTime" v-model:start="query.beginTime"/>
          <div class="dict-actions">
            <button :disabled="loading" class="dict-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="dict-btn dict-btn--create" data-button-name="新增" @click="openCreateForm">新增</button>
            <SystemMoreActions>
              <button class="dict-btn dict-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!rows.length" class="dict-btn dict-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
              <button :disabled="refreshing" class="dict-btn dict-btn--soft" data-button-name="刷新缓存"
                      @click="handleRefreshCache">
                {{ refreshing ? '刷新中...' : '刷新缓存' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="dict-summary">
          <div>
            <p class="hk-eyebrow">类型总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dict-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dict-table-wrap">
          <table class="dict-table">
            <thead>
            <tr>
              <th>字典编号</th>
              <th>字典名称</th>
              <th>字典类型</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.dictId">
              <td>{{ row.dictId }}</td>
              <td>{{ row.dictName }}</td>
              <td>{{ row.dictType }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="dict-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" :row="row" mode="cells"/>
              <td>
                <div class="dict-row-actions">
                  <button class="dict-link" data-button-name="编辑" @click="openEditForm(row.dictId || '')">编辑
                  </button>
                  <button class="dict-link dict-link--danger" data-button-name="删除"
                          @click="handleDelete(row.dictId || '')">删除
                  </button>
                  <SystemMoreActions>
                    <RouterLink :to="`/dicts/${row.dictId}/data`" class="dict-link" data-button-name="数据项">数据项
                    </RouterLink>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="dict-empty">暂无字典类型数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchDictTypes"
        />
      </section>
    </div>

    <SystemDictTypeFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.dict-page {
  display: grid;
  gap: 20px;
}

.dict-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.dict-field {
  display: grid;
  gap: 8px;
}

.dict-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dict-field input, .dict-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dict-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.dict-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
  text-decoration: none;
}

.dict-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.dict-btn--soft {
  background: #0f766e;
}

.dict-btn--create {
  background: #2563eb;
}

.dict-btn--warning {
  background: #d97706;
}

.dict-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.dict-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.dict-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.dict-table-wrap {
  overflow: visible;
}

.dict-table {
  width: 100%;
  border-collapse: collapse;
}

.dict-table th, .dict-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.dict-table th {
  color: #475569;
  font-weight: 700;
}

.dict-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.dict-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.dict-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.dict-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.dict-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
  text-decoration: none;
}

.dict-link--danger {
  color: #dc2626;
}

.dict-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
