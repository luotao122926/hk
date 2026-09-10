<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemMenuFormDialog from '../components/SystemMenuFormDialog.vue'
import SystemMenuCopyDialog from '../components/SystemMenuCopyDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemIcon from '../components/SystemIcon.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import {useSystemMenus} from '../composables/useSystemMenus'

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
  pageOptions,
  pageCheckedKeys,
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

async function handleSearch() {
  if (query.pageNum === 1) {
    await fetchMenus()
    return
  }
  query.pageNum = 1
}

async function handleReset() {
  const wasFirstPage = query.pageNum === 1
  resetFilters()
  if (wasFirstPage) {
    await fetchMenus()
  }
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
    <div class="menu-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm()">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="viewRows.length > 0"
                :query="query"
                business-type="menu"
                embedded
                filename="菜单数据.xlsx"
                service-name="system"
                @imported="fetchMenus"
            />
            <SystemButton :disabled="sortSaving" data-button-name="保存排序" variant="query" @click="handleSaveSort">
              {{ sortSaving ? '保存中...' : '保存排序' }}
            </SystemButton>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="menu-summary">
          <div>
            <p class="hk-eyebrow">菜单树</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="menu-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="menu-table-wrap system-table-layout-wrap">
          <table class="menu-table system-table--managed">
            <thead>
            <tr>
              <th>菜单名称</th>
              <th>菜单编号</th>
              <th data-column-code="parentId">上级菜单</th>
              <th>图标</th>
              <th>排序</th>
              <th>路由地址</th>
              <th>外链</th>
              <th>缓存</th>
              <th>显示</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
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
              <td>
                <SystemIcon :value="item.row.icon || 'menu'"/>
              </td>
              <td>
                <input v-model.number="item.row.orderNum" class="menu-order" min="0" type="number"/>
              </td>
              <td>{{ item.row.path || '-' }}</td>
              <td>{{ item.row.isFrame === '0' ? '是' : '否' }}</td>
              <td>{{ item.row.isCache === '0' ? '是' : '否' }}</td>
              <td>{{ item.row.visible === '0' ? '显示' : '隐藏' }}</td>
              <td>
                  <span :class="item.row.status === '0' ? 'is-active' : 'is-inactive'" class="menu-status">
                    {{ item.row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :row="item.row" mode="cells"/>
              <td>
                <div class="menu-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(item.row.menuId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger"
                                @click="handleDelete(item.row.menuId || '', item.row.menuName)">删除
                  </SystemButton>
                  <SystemMoreActions>
                    <SystemButton data-button-name="新增下级" variant="ghost" @click="openCreateForm(item.row)">
                      新增下级
                    </SystemButton>
                    <SystemButton data-button-name="复制" variant="ghost" @click="openCopyForm(item.row)">复制
                    </SystemButton>
                  </SystemMoreActions>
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
        :page-checked-keys="pageCheckedKeys"
        :page-options="pageOptions"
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
  gap: 12px;
}

.menu-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.menu-error {
  margin: 0 0 16px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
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
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 13px;
  vertical-align: middle;
}

.menu-table th {
  color: #475569;
  font-weight: 700;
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
  font-size: 13px;
}

.menu-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 5px 9px;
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
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.menu-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center;
}

@media (max-width: 760px) {
  .menu-table th, .menu-table td {
    padding: 10px 8px;
    font-size: 12px;
  }
}
</style>
