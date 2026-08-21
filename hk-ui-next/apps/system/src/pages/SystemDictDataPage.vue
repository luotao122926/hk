<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted} from 'vue'
import {RouterLink, useRoute} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {type DictDataRow, exportCsv, formatDisplayTime, showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemDictDataFormDialog from '../components/SystemDictDataFormDialog.vue'
import {useSystemDictData} from '../composables/useSystemDictData'

const route = useRoute()
const service = getService('system')
const dictId = String(route.params.dictId || '')
const {
  loading,
  saving,
  errorMessage,
  rows,
  total,
  typeOptions,
  currentType,
  query,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  initialize,
  fetchDictData,
  openCreateForm,
  openEditForm,
  submitForm,
  removeDictData,
  closeForm,
  resetFilters
} = useSystemDictData(dictId)

function listClassLabel(value?: string) {
  return value || 'default'
}

async function handleSearch() {
  query.pageNum = 1
  await fetchDictData()
}

async function handleReset() {
  resetFilters()
  await fetchDictData()
}

async function handleDelete(dictCode: string | number) {
  if (!await showNotice(`确认删除字典数据 ${dictCode} 吗？`)) {
    return
  }
  try {
    await removeDictData(dictCode)
  } catch (error) {
    console.error(error)
  }
}

function handleExport() {
  exportCsv<DictDataRow>('system-dict-data.csv', [
    {label: '字典编码', value: 'dictCode'},
    {label: '字典类型', value: 'dictType'},
    {label: '数据标签', value: 'dictLabel'},
    {label: '数据键值', value: 'dictValue'},
    {label: '数据排序', value: 'dictSort'},
    {label: '回显样式', value: 'listClass'},
    {label: '样式类', value: 'cssClass'},
    {label: '默认值', value: (row) => (row.isDefault === 'Y' ? '是' : '否')},
    {label: '状态', value: (row) => (row.status === '0' ? '启用' : '停用')},
    {label: '备注', value: 'remark'},
    {label: '创建时间', value: (row) => formatDisplayTime(row.createTime)}
  ], rows.value)
}

onMounted(initialize)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 字典数据`"
      description="字典数据维护已经迁移到新的 system 子应用，可直接维护某个字典类型下的全部数据项，并支持导出当前列表。"
  >
    <div class="dict-data-page">
      <section class="hk-panel dict-data-summary">
        <div>
          <p class="hk-eyebrow">当前类型</p>
          <h2 class="hk-card-title">{{ currentType?.dictName || (dictId ? `字典 ${dictId}` : '全部字典数据') }}</h2>
          <p class="hk-card-desc">字典类型：{{ currentType?.dictType || '未限定' }}</p>
        </div>
        <div class="dict-data-links">
          <SystemMoreActions>
            <RouterLink class="dict-data-btn dict-data-btn--plain" data-button-access-ignore="true" to="/dicts">
              返回字典类型
            </RouterLink>
          </SystemMoreActions>
        </div>
      </section>

      <section class="hk-panel">
        <div class="dict-data-toolbar">
          <label class="dict-data-field">
            <span>字典类型</span>
            <SystemSelectField v-model="query.dictType" :options="typeOptions" option-label="dictName"
                               option-value="dictType" placeholder="请选择"/>
          </label>
          <label class="dict-data-field">
            <span>数据标签</span>
            <input v-model="query.dictLabel" placeholder="请输入数据标签" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="dict-data-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                               placeholder="请选择"/>
          </label>
          <div class="dict-data-actions">
            <button :disabled="loading" class="dict-data-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="dict-data-btn dict-data-btn--create" data-button-name="新增" @click="openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button class="dict-data-btn dict-data-btn--plain" data-button-name="重置" @click="handleReset">重置
              </button>
              <button :disabled="!rows.length" class="dict-data-btn dict-data-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="dict-data-header">
          <div>
            <p class="hk-eyebrow">数据总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dict-data-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dict-data-table-wrap">
          <table class="dict-data-table">
            <thead>
            <tr>
              <th>字典编码</th>
              <th>数据标签</th>
              <th>数据键值</th>
              <th>字典类型</th>
              <th>样式属性</th>
              <th>排序</th>
              <th>回显样式</th>
              <th>默认值</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.dictCode">
              <td>{{ row.dictCode }}</td>
              <td>{{ row.dictLabel }}</td>
              <td>{{ row.dictValue }}</td>
              <td>{{ row.dictType || '-' }}</td>
              <td>{{ row.cssClass || '-' }}</td>
              <td>{{ row.dictSort ?? 0 }}</td>
              <td>{{ listClassLabel(row.listClass) }}</td>
              <td>{{ row.isDefault === 'Y' ? '是' : '否' }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="dict-data-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :fields="['createBy', 'createTime', 'remark']" :row="row" mode="cells"/>
              <td>
                <div class="dict-data-row-actions">
                  <button class="dict-data-link" data-button-name="编辑" @click="openEditForm(row.dictCode || '')">
                    编辑
                  </button>
                  <button class="dict-data-link dict-data-link--danger" data-button-name="删除"
                          @click="handleDelete(row.dictCode || '')">删除
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="dict-data-empty">暂无字典数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchDictData"
        />
      </section>
    </div>

    <SystemDictDataFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :title="formTitle"
        :type-options="typeOptions"
        @close="closeForm"
        @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.dict-data-page {
  display: grid;
  gap: 20px;
}

.dict-data-summary, .dict-data-links, .dict-data-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.dict-data-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.dict-data-field {
  display: grid;
  gap: 8px;
}

.dict-data-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dict-data-field input, .dict-data-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dict-data-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.dict-data-btn {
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

.dict-data-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.dict-data-btn--soft {
  background: #0f766e;
}

.dict-data-btn--create {
  background: #2563eb;
}

.dict-data-btn--warning {
  background: #d97706;
}

.dict-data-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.dict-data-table-wrap {
  overflow: visible;
}

.dict-data-table {
  width: 100%;
  border-collapse: collapse;
}

.dict-data-table th, .dict-data-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.dict-data-table th {
  color: #475569;
  font-weight: 700;
}

.dict-data-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.dict-data-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.dict-data-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.dict-data-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.dict-data-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.dict-data-link--danger {
  color: #dc2626;
}

.dict-data-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
