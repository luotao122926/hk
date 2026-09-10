<script lang="ts" setup>
import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPageFormDialog from '../components/SystemPageFormDialog.vue'
import SystemPageCopyDialog from '../components/SystemPageCopyDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemIcon from '../components/SystemIcon.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemButton from '../components/SystemButton.vue'
import {useSystemPages} from '../composables/useSystemPages'

const service = getService('system')
const state = reactive(useSystemPages())

async function search() {
  state.query.pageNum = 1
  await state.fetchPages()
}

async function reset() {
  state.resetFilters()
  await state.fetchPages()
}

async function remove(id: string | number, name: string) {
  if (!await showNotice(`确认删除页面“${name}”吗？`)) return
  try {
    await state.removePage(id)
  } catch (error) {
    console.error(error)
  }
}

async function copy(payload: { targetSystemId: string | number; targetMenuId: string | number }) {
  try {
    await state.submitCopy(payload)
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  await state.loadSystemOptions()
  await state.fetchPages()
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv"
            :title="`${service.title} / 页面管理`" description="维护页面路由，并通过菜单绑定页面归属。">
    <div class="catalog-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="state.loading" :query="state.query" @reset="reset" @search="search">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="state.openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="state.rows.length > 0"
                :query="state.query"
                business-type="page"
                embedded
                filename="页面数据.xlsx"
                service-name="system"
                @imported="state.fetchPages"
            />
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="catalog-summary">
          <div>
            <p class="hk-eyebrow">页面总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>

        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap system-table-layout-wrap">
          <table class="catalog-table system-table--managed">
            <thead>
            <tr>
              <th>页面名称</th>
              <th>页面编号</th>
              <th data-column-code="systemId">系统编号</th>
              <th data-column-code="menuId">菜单编号</th>
              <th data-column-code="parentId">父页面</th>
              <th>路由地址</th>
              <th>组件路径</th>
              <th>路由参数</th>
              <th>路由名称</th>
              <th>外链</th>
              <th>缓存</th>
              <th>显示</th>
              <th>图标</th>
              <th>排序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.pageId">
              <td>{{ row.pageName }}</td>
              <td>{{ row.pageId ?? '-' }}</td>
              <td>{{ row.systemId ?? '-' }}</td>
              <td>{{ row.menuId ?? '-' }}</td>
              <td>{{ row.parentId ?? '-' }}</td>
              <td>{{ row.path }}</td>
              <td>{{ row.component || '-' }}</td>
              <td>{{ row.query || '-' }}</td>
              <td>{{ row.routeName || '-' }}</td>
              <td>{{ String(row.isFrame) === '0' ? '是' : '否' }}</td>
              <td>{{ String(row.isCache) === '0' ? '是' : '否' }}</td>
              <td>{{ row.visible === '0' ? '显示' : '隐藏' }}</td>
              <td>
                <SystemIcon :value="row.icon || 'page'"/>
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="state.openEditForm(row.pageId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger"
                                @click="remove(row.pageId || '', row.pageName)">删除
                  </SystemButton>
                  <SystemMoreActions>
                    <SystemButton data-button-name="复制" variant="ghost" @click="state.openCopyForm(row)">复制
                    </SystemButton>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading" class="catalog-empty">暂无页面数据</div>
        <SystemPagination v-model:page-num="state.query.pageNum" v-model:page-size="state.query.pageSize"
                          :total="state.total" @change="state.fetchPages"/>
      </section>
    </div>
    <SystemPageFormDialog
        :loading="state.saving"
        :menus="state.menuOptions"
        :model-value="state.formModel"
        :open="state.formOpen"
        :pages="state.pageOptions"
        :systems="state.systems"
        :title="state.formTitle"
        @close="state.closeForm"
        @submit="state.submitForm"
        @menu-change="state.changeFormMenu"
    />
    <SystemPageCopyDialog
        :error-message="state.copyErrorMessage"
        :loading="state.copySaving"
        :menus="state.copyMenuOptions"
        :open="state.copyOpen"
        :page-name="state.copySource?.pageName || ''"
        :source-system-id="state.copySourceSystemId"
        :systems="state.systems"
        @close="state.closeCopyForm"
        @submit="copy"
        @system-change="state.changeCopySystem"
    />
  </AppShell>
</template>

<style scoped>
.catalog-page {
  display: grid;
  gap: 12px;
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
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 10px 12px;
}

.catalog-table-wrap {
  overflow: visible;
}

.catalog-table {
  width: 100%;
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
  gap: 6px;
  flex-wrap: nowrap;
}

.catalog-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
