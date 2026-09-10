<script lang="ts" setup>
import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {showNotice} from '@hk/core'
import SystemBtnFormDialog from '../components/SystemBtnFormDialog.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemBtns} from '../composables/useSystemBtns'

const service = getService('system')
const state = reactive(useSystemBtns())

async function search() {
  state.query.pageNum = 1
  await state.fetchBtns()
}

async function reset() {
  state.resetFilters()
  await state.fetchBtns()
}

async function remove(id: string | number, name: string) {
  if (!await showNotice(`确认删除按钮“${name}”吗？`)) return
  try {
    await state.removeBtn(id)
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  await Promise.all([
    state.loadOptions(),
    state.fetchBtns()
  ])
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 按钮管理`"
            description="维护可绑定到页面的按钮定义。">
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
                business-type="btn"
                embedded
                filename="按钮数据.xlsx"
                service-name="system"
                @imported="state.fetchBtns"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="reset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="catalog-summary">
          <div>
            <p class="hk-eyebrow">按钮总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>

        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap system-table-layout-wrap">
          <table class="catalog-table system-table--managed">
            <thead>
            <tr>
              <th>按钮名称</th>
              <th>按钮编号</th>
              <th>绑定页面</th>
              <th>排序</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.btnId">
              <td>{{ row.btnName }}</td>
              <td>{{ row.btnId ?? '-' }}</td>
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
                  <SystemButton data-button-name="编辑" variant="ghost" @click="state.openEditForm(row.btnId || '')">
                    编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger" @click="remove(row.btnId || '', row.btnName)">
                    删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading" class="catalog-empty">暂无按钮数据</div>
        <SystemPagination v-model:page-num="state.query.pageNum" v-model:page-size="state.query.pageSize"
                          :total="state.total" @change="state.fetchBtns"/>
      </section>
    </div>
    <SystemBtnFormDialog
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
  color: #64748b;
  text-align: center;
}
</style>

