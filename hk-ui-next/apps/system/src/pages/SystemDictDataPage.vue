<script lang="ts" setup>
import {computed, onMounted} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {getPermissionContext, showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemDictDataFormDialog from '../components/SystemDictDataFormDialog.vue'
import {useSystemDictData} from '../composables/useSystemDictData'
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation'

const route = useRoute()
const router = useRouter()
const service = getService('system')
const dictId = String(route.params.dictId || '')
const {resource: permissionResource, load: loadPermissionNavigation} = usePermissionNavigation()
const {
  loading,
  saving,
  errorMessage,
  rows,
  total,
  typeOptions,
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
const currentSystemId = computed(() => String(getPermissionContext().systemId || ''))

function flattenPages<T extends { children?: T[] }>(pages: T[]): T[] {
  return pages.flatMap(page => [page, ...flattenPages(page.children || [])])
}

const dictTypesLocation = computed(() => {
  const systems = permissionResource.value?.systems || []
  const prioritizedSystems = currentSystemId.value
      ? [
        ...systems.filter((system) => String(system.systemId) === currentSystemId.value),
        ...systems.filter((system) => String(system.systemId) !== currentSystemId.value)
      ]
      : systems
  for (const system of prioritizedSystems) {
    for (const menu of system.menus || []) {
      const page = flattenPages(menu.pages || []).find((item) => {
        const routeName = String((item as { routeName?: string }).routeName || '').toLowerCase()
        const pageName = String((item as { name?: string }).name || '')
        const pagePath = String((item as { path?: string }).path || '').replace(/^\/+/, '')
        return routeName === 'dicts' || pageName === '字典管理' || pagePath === 'dicts'
      })
      if (page) return permissionPageLocation({system, menu, page})
    }
  }
  return '/dicts'
})

function listClassLabel(value?: string) {
  return value || 'default'
}

function goBackToDictTypes() {
  void router.push(dictTypesLocation.value)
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

onMounted(async () => {
  await loadPermissionNavigation()
  await initialize()
})
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 字典数据`"
      description="字典数据维护已经迁移到新的 system 子应用，可直接维护某个字典类型下的全部数据项，并支持导出当前列表。"
  >
    <div class="system-standard-page dict-data-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemButton data-button-name="返回字典类型" variant="ghost" @click="goBackToDictTypes">返回字典类型
            </SystemButton>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="dictData"
                embedded
                filename="字典数据.xlsx"
                service-name="system"
                @imported="fetchDictData"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="dict-data-header">
          <div>
            <p class="hk-eyebrow">数据总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="dict-data-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="dict-data-table-wrap system-table-layout-wrap">
          <table class="dict-data-table system-table--managed">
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.dictCode || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="handleDelete(row.dictCode || '')">
                    删除
                  </SystemButton>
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
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: hidden;
}

.dict-data-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.dict-data-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.dict-data-table-wrap {
  overflow: visible;
}

.dict-data-table {
  width: 100%;
  border-collapse: collapse;
}

.dict-data-table th, .dict-data-table td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.dict-data-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>

