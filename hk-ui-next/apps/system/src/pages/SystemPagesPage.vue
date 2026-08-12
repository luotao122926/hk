<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPageFormDialog from '../components/SystemPageFormDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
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

onMounted(async () => {
  await state.loadSystemOptions()
  await state.fetchPages()
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv"
            :title="`${service.title} / 页面管理`" description="维护页面路由，并通过菜单绑定页面归属。">
    <div class="catalog-page">
      <section class="hk-panel">
        <div class="catalog-toolbar">
          <label class="catalog-field">
            <span>所属系统</span>
            <SystemSelectField v-model="state.query.systemId" :options="state.systems" option-value="systemId" option-label="systemName" placeholder="请选择" @change="search" />
          </label>
          <label class="catalog-field">
            <span>页面名称</span>
            <input v-model="state.query.pageName" placeholder="请输入页面名称" type="text" @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>状态</span>
            <SystemSelectField v-model="state.query.status" :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]" placeholder="请选择" />
          </label>
          <div class="catalog-actions">
            <button :disabled="state.loading" class="catalog-btn" data-button-name="页面查询" @click="search">{{ state.loading ? '查询中...' : '查询' }}</button>
            <button class="catalog-btn catalog-btn--create" data-button-name="页面新增" @click="state.openCreateForm">新增页面</button>
            <SystemMoreActions>
              <button class="catalog-btn catalog-btn--plain" data-button-name="页面查询" @click="reset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="catalog-summary">
          <div>
            <p class="hk-eyebrow">页面总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>

        <p v-if="state.errorMessage" class="catalog-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap">
          <table class="catalog-table">
            <thead>
            <tr>
              <th>页面名称</th>
              <th>路由地址</th>
              <th>组件路径</th>
              <th>排序</th>
              <th>状态</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.pageId">
              <td>{{ row.pageName }}</td>
              <td>{{ row.path }}</td>
              <td>{{ row.component || '-' }}</td>
              <td>{{ row.orderNum ?? 0 }}</td>
              <td>
                <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="catalog-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
              </td>
              <td>
                <div class="catalog-row-actions">
                  <button class="catalog-link" data-button-name="页面修改" @click="state.openEditForm(row.pageId || '')">编辑</button>
                  <button class="catalog-link catalog-link--danger" data-button-name="页面删除" @click="remove(row.pageId || '', row.pageName)">删除</button>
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
        :model-value="state.formModel"
        :menus="state.menuOptions"
        :open="state.formOpen"
        :pages="state.pageOptions"
        :systems="state.systems"
        :title="state.formTitle"
        @close="state.closeForm"
        @menu-change="state.changeFormMenu"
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
