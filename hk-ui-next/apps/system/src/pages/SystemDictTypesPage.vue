<script lang="ts" setup>
import {onMounted} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {showNotice} from '@hk/core'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemDictTypeFormDialog from '../components/SystemDictTypeFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import {useSystemDictTypes} from '../composables/useSystemDictTypes'

const service = getService('system')
const route = useRoute()
const router = useRouter()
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

function dictDataLocation(dictId: string | number) {
  return `/dicts/${dictId}/data?systemId=${route.query.systemId || ''}&menuId=${route.query.menuId || ''}&pageId=${route.query.pageId || ''}`
}

function openDictData(dictId: string | number) {
  void router.push(dictDataLocation(dictId))
}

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

onMounted(fetchDictTypes)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 字典类型`"
      description="字典类型管理已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、增删改、缓存刷新、导出以及进入数据项维护。"
  >
    <div class="dict-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                business-type="dictType"
                embedded
                filename="字典类型.xlsx"
                :has-rows="rows.length > 0"
                :query="query"
                service-name="system"
                @imported="fetchDictTypes"
            >
              <SystemButton data-button-name="重置" variant="secondary" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
            <SystemButton :disabled="refreshing" data-button-name="刷新缓存" variant="query" @click="handleRefreshCache">
              {{ refreshing ? '刷新中...' : '刷新缓存' }}
            </SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="dict-summary">
          <div>
            <p class="hk-eyebrow">类型总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dict-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dict-table-wrap system-table-layout-wrap">
          <table class="dict-table system-table--managed">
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.dictId || '')">编辑</SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.dictId || '')">删除</SystemButton>
                  <SystemMoreActions>
                    <SystemButton data-button-name="数据项" variant="ghost" @click="openDictData(row.dictId || '')">数据项</SystemButton>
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
  gap: 12px;
}

.dict-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.dict-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.dict-table-wrap {
  overflow: visible;
}

.dict-table {
  width: 100%;
  border-collapse: collapse;
}

.dict-table th, .dict-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
}

.dict-table th {
  color: #475569;
  font-weight: 700;
}

.dict-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.dict-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}
</style>

