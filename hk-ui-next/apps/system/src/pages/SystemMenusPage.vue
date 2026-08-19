<script lang="ts" setup>
import {computed, onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemMenuFormDialog from '../components/SystemMenuFormDialog.vue'
import SystemMenuCopyDialog from '../components/SystemMenuCopyDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemIcon from '../components/SystemIcon.vue'
import {useSystemMenus} from '../composables/useSystemMenus'
import type {SystemQueryFieldDefinition} from '../types/systemDynamicQuery'

const service = getService('system')
const {
  loading,
  saving,
  sortSaving,
  copySaving,
  errorMessage,
  query,
  total,
  viewRows,
  hasRows,
  formOpen,
  copyOpen,
  copyErrorMessage,
  copySource,
  copySourceSystemId,
  formTitle,
  formModel,
  parentOptions,
  systems,
  loadOptions,
  fetchMenus,
  openCreateForm,
  openEditForm,
  submitForm,
  submitSort,
  removeMenu,
  openCopyForm,
  submitCopy,
  closeCopyForm,
  closeForm,
  resetFilters
} = useSystemMenus()

const queryFields = computed<SystemQueryFieldDefinition[]>(() => [
  {
    code: 'systemId', label: '所属系统', type: 'select',
    options: systems.value.map(item => ({value: item.systemId || '', label: item.systemName}))
  },
  {code: 'menuName', label: '菜单名称'},
  {
    code: 'status', label: '状态', type: 'select',
    options: [{value: '', label: '全部'}, {value: '0', label: '启用'}, {value: '1', label: '停用'}]
  }
])

async function handleSearch() {
  query.pageNum = 1
  await fetchMenus()
}

async function handleReset() {
  resetFilters()
  await fetchMenus()
}

async function handleDelete(menuId: string | number, menuName: string) {
  const confirmed = await showNotice(`确认删除菜单“${menuName}”吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeMenu(menuId)
  } catch (error) {
    console.error(error)
  }
}

async function handleSaveSort() {
  try {
    await submitSort()
  } catch (error) {
    console.error(error)
  }
}

async function handleCopy(targetSystemId: string | number) {
  try {
    await submitCopy(targetSystemId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  await loadOptions()
  await fetchMenus()
})
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 菜单管理`"
      description="维护系统菜单与子菜单，页面、按钮和列分别在独立功能中管理。"
  >
    <div class="menu-page">
      <section class="hk-panel">
        <SystemDynamicQueryBar :fields="queryFields" :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <button class="menu-btn menu-btn--soft" data-button-name="新增" @click="openCreateForm()">新增</button>
          </template>
          <template #moreActions>
            <button :disabled="sortSaving" class="menu-btn menu-btn--create" data-button-name="保存排序" @click="handleSaveSort">
              {{ sortSaving ? '保存中...' : '保存排序' }}
            </button>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel">
        <div class="menu-summary">
          <div>
            <p class="hk-eyebrow">菜单树</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="menu-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="menu-table-wrap">
          <table class="menu-table">
            <thead>
            <tr>
              <th>菜单名称</th>
              <th>菜单编号</th>
              <th>上级菜单</th>
              <th>菜单类型</th>
              <th>图标</th>
              <th>排序</th>
              <th>路由地址</th>
              <th>组件路径</th>
              <th>路由参数</th>
              <th>路由名称</th>
              <th>外链</th>
              <th>缓存</th>
              <th>显示</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header" />
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="item in viewRows" :key="item.row.menuId">
              <td>
                <div :style="{ paddingLeft: `${item.depth * 18}px` }" class="menu-name">
                  <span>{{ item.row.menuName }}</span>
                </div>
              </td>
              <td>{{ item.row.menuId ?? '-' }}</td>
              <td>{{ item.row.parentId ?? '-' }}</td>
              <td>{{ item.row.menuType || '-' }}</td>
              <td><SystemIcon :value="item.row.icon || 'menu'" /></td>
              <td>
                <input v-model.number="item.row.orderNum" class="menu-order" min="0" type="number"/>
              </td>
              <td>{{ item.row.path || '-' }}</td>
              <td>{{ item.row.component || '-' }}</td>
              <td>{{ item.row.query || '-' }}</td>
              <td>{{ item.row.routeName || '-' }}</td>
              <td>{{ item.row.isFrame === '0' ? '是' : '否' }}</td>
              <td>{{ item.row.isCache === '0' ? '是' : '否' }}</td>
              <td>{{ item.row.visible === '0' ? '显示' : '隐藏' }}</td>
              <td>
                  <span :class="item.row.status === '0' ? 'is-active' : 'is-inactive'" class="menu-status">
                    {{ item.row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :row="item.row" mode="cells" />
              <td>
                <div class="menu-row-actions">
                  <button class="menu-link" data-button-name="新增下级" @click="openCreateForm(item.row)">新增下级</button>
                  <button class="menu-link" data-button-name="复制" @click="openCopyForm(item.row)">复制</button>
                  <button class="menu-link" data-button-name="编辑" @click="openEditForm(item.row.menuId || '')">编辑</button>
                  <button class="menu-link menu-link--danger" data-button-name="删除"
                          @click="handleDelete(item.row.menuId || '', item.row.menuName)">删除
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="menu-empty">暂无菜单数据</div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"/>
      </section>
    </div>

    <SystemMenuFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :parent-options="parentOptions"
        :systems="systems"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />
    <SystemMenuCopyDialog
        :error-message="copyErrorMessage"
        :loading="copySaving"
        :menu-name="copySource?.menuName || ''"
        :open="copyOpen"
        :source-system-id="copySourceSystemId"
        :systems="systems"
        @close="closeCopyForm"
        @submit="handleCopy"
    />
  </AppShell>
</template>

<style scoped>
.menu-page {
  display: grid;
  gap: 20px;
}

.menu-toolbar {
  display: flex;
  align-items: end;
  gap: 16px;
  flex-wrap: wrap;
}

.menu-field {
  display: grid;
  gap: 8px;
  min-width: 180px;
}

.menu-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.menu-field input, .menu-field select {
  width: 100%;
  min-height: var(--system-control-height, 34px);
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 0 10px;
  font-size: 13px;
  background: white;
}

.menu-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex: 1;
  flex-wrap: nowrap;
}

.menu-btn {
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

.menu-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.menu-btn--soft {
  background: #0f766e;
}

.menu-btn--create {
  background: #2563eb;
}

.menu-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.menu-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.menu-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.menu-table-wrap {
  overflow: visible;
}

.menu-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
}

.menu-table th, .menu-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
  vertical-align: middle;
}

.menu-table th {
  color: #475569;
  font-weight: 700;
}

.menu-table th:last-child, .menu-table td:last-child {
  width: 210px;
}

.menu-name {
  display: flex;
  align-items: center;
  min-height: 32px;
}

.menu-order {
  width: 92px;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 14px;
}

.menu-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.menu-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.menu-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.menu-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.menu-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
  white-space: nowrap;
}

.menu-link--danger {
  color: #dc2626;
}

.menu-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}

@media (max-width: 760px) {
  .menu-toolbar {
    align-items: stretch;
  }

  .menu-field {
    min-width: 100%;
  }

  .menu-actions {
    justify-content: flex-end;
  }

  .menu-table th, .menu-table td {
    padding: 10px 8px;
    font-size: 12px;
  }
}
</style>
