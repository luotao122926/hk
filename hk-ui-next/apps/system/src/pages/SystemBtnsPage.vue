<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {showNotice} from '@hk/core'
import SystemBtnFormDialog from '../components/SystemBtnFormDialog.vue'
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
    <div class="catalog-page">
      <section class="hk-panel">
        <div class="catalog-toolbar">
          <label class="catalog-field">
            <span>绑定页面</span>
            <SystemSelectField v-model="state.query.pageId" :options="state.pageOptions" option-label="pageName"
                               option-value="pageId" placeholder="请选择"/>
          </label>
          <label class="catalog-field">
            <span>按钮名称</span>
            <input v-model="state.query.btnName" placeholder="请输入按钮名称" type="text" @keyup.enter="search"/>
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
            <SystemExcelActions
                business-type="btn"
                filename="按钮数据.xlsx"
                :has-rows="state.rows.length > 0"
                :query="state.query"
                service-name="system"
                @imported="state.fetchBtns"
            >
              <button class="catalog-btn catalog-btn--plain" data-button-name="重置" @click="reset">重置</button>
            </SystemExcelActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="catalog-summary">
          <div>
            <p class="hk-eyebrow">按钮总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>

        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap">
          <table class="catalog-table">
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
                  <button class="catalog-link" data-button-name="编辑" @click="state.openEditForm(row.btnId || '')">
                    编辑
                  </button>
                  <button class="catalog-link catalog-link--danger" data-button-name="删除"
                          @click="remove(row.btnId || '', row.btnName)">删除
                  </button>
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
  gap: 20px;
}

.catalog-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.catalog-field {
  display: grid;
  gap: 8px;
}

.catalog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.catalog-field input, .catalog-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.catalog-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.catalog-btn {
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

.catalog-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.catalog-btn--create {
  background: #2563eb;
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
  color: #64748b;
  text-align: center;
}
</style>
