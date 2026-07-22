<script lang="ts" setup>
import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPageFormDialog from '../components/SystemPageFormDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemPages} from '../composables/useSystemPages'

const service = getService('system')
const state = reactive(useSystemPages())

async function search() {
  state.query.pageNum = 1
  await state.loadOptions()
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
  await state.loadOptions()
  await state.fetchPages()
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv"
            :title="`${service.title} / 页面管理`" description="维护页面路由，并通过菜单绑定页面归属。">
    <div class="resource-page">
      <section class="hk-panel">
        <div class="resource-toolbar">
          <label class="resource-field">
            <span>所属系统</span>
            <select v-model="state.query.systemId" @change="search">
              <option v-for="item in state.systems" :key="item.systemId" :value="item.systemId">{{
                  item.systemName
                }}
              </option>
            </select>
          </label>
          <label class="resource-field">
            <span>页面名称</span>
            <input v-model="state.query.pageName" @keyup.enter="search"/>
          </label>
          <label class="resource-field">
            <span>状态</span>
            <select v-model="state.query.status">
              <option value="">全部</option>
              <option value="0">启用</option>
              <option value="1">停用</option>
            </select>
          </label>
          <div class="resource-actions">
            <button :disabled="state.loading" @click="search">{{ state.loading ? '查询中...' : '查询' }}</button>
            <button class="create" @click="state.openCreateForm">新增页面</button>
            <SystemMoreActions>
              <button class="plain" @click="reset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="resource-summary">
          <div>
            <p class="hk-eyebrow">页面总数</p>
            <h2 class="hk-card-title">{{ state.total }}</h2>
          </div>
        </div>
        <p v-if="state.errorMessage" class="resource-error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="resource-table-wrap">
          <table>
            <thead>
            <tr>
              <th>页面名称</th>
              <th>绑定菜单</th>
              <th>路由地址</th>
              <th>组件路径</th>
              <th>排序</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.pageId">
              <td>{{ row.pageName }}</td>
              <td>{{
                  state.menuOptions.find((item) => String(item.value) === String(row.menuId))?.label || row.menuId || '-'
                }}
              </td>
              <td>{{ row.path }}</td>
              <td>{{ row.component || '-' }}</td>
              <td>{{ row.orderNum ?? 0 }}</td>
              <td><span :class="row.status === '0' ? 'active' : 'inactive'" class="status">{{
                  row.status === '0' ? '启用' : '停用'
                }}</span></td>
              <td>
                <div class="resource-row-actions">
                  <button @click="state.openEditForm(row.pageId || '')">编辑</button>
                  <button class="danger" @click="remove(row.pageId || '', row.pageName)">删除</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading" class="resource-empty">暂无页面数据</div>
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
    />
  </AppShell>
</template>

<style scoped>
.resource-page {
  display: grid;
  gap: 20px
}

.resource-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px
}

.resource-field {
  display: grid;
  gap: 7px;
  flex: 0 1 180px
}

.resource-field span {
  font-size: 12px;
  font-weight: 700;
  color: #334155
}

.resource-field input, .resource-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, .35);
  background: #fff
}

.resource-actions {
  display: flex;
  flex: 1;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto
}

.resource-actions button {
  border: 0;
  background: #16a34a;
  color: #fff;
  cursor: pointer
}

.resource-actions .create {
  background: #2563eb
}

.resource-actions .plain {
  background: #e2e8f0;
  color: #0f172a
}

.resource-summary {
  margin-bottom: 14px
}

.resource-error {
  padding: 10px;
  background: #fef2f2;
  color: #b91c1c
}

.resource-table-wrap {
  width: 100%;
  overflow: visible
}

table {
  width: 100%;
  border-collapse: collapse
}

th, td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, .2);
  text-align: left;
  font-size: 13px
}

.status {
  display: inline-flex;
  padding: 4px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700
}

.active {
  background: #dcfce7;
  color: #166534
}

.inactive {
  background: #fee2e2;
  color: #991b1b
}

.resource-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap
}

.resource-row-actions button {
  border: 0;
  background: transparent;
  color: #0f766e;
  cursor: pointer
}

.resource-row-actions .danger {
  color: #dc2626
}

.resource-empty {
  padding: 30px;
  text-align: center;
  color: #64748b
}
</style>
